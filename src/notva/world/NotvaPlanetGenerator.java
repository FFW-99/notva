package notva.world;

import arc.graphics.Color;
import arc.math.Mathf;
import arc.math.Rand;
import arc.math.geom.Vec3;
import arc.util.noise.Simplex;
import mindustry.content.Blocks;
import mindustry.content.Weathers;
import mindustry.game.Rules;
import mindustry.game.Schematics;
import mindustry.game.Waves;
import mindustry.maps.generators.PlanetGenerator;
import mindustry.type.Sector;
import mindustry.type.Weather.WeatherEntry;
import mindustry.world.TileGen;
import notva.content.NotvaBlocks;

import static mindustry.Vars.state;

public class NotvaPlanetGenerator extends PlanetGenerator {
    static final Color deepColor = Color.valueOf("17406f");
    static final Color shallowColor = Color.valueOf("2f7dc0");
    static final Color rockColor = Color.valueOf("8d8a80");
    static final Color iceColor = Color.valueOf("e8f4fb");

    // Sectors with id below this get real rocky islands; later ones only a small landing platform.
    static final int earlySectors = 24;
    // How close to a pole (0 = equator, 1 = pole) the ice starts.
    static final float polarStart = 0.6f;
    // Map size in tiles (width and height).
    static final int mapSize = 800;
    // Half-size of the metal landing pad under the core in sectors without an island (9x9 tiles).
    static final int padRadius = 4;
    // Distance from the core to the enemy ship spawn, in tiles.
    static final int spawnOffset = 240;
    // Floor under seabed ore: deep water, the deep-water laser drill can stand on it.
    static final mindustry.world.Block seabedFloor = Blocks.deepwater;

    {
        baseSeed = 7;
    }

    @Override
    public float getHeight(Vec3 position) {
        return 0f;
    }

    float polar(Vec3 p) {
        return Math.abs(p.y) / Math.max(p.len(), 0.0001f);
    }

    float iceAmount(Vec3 p) {
        float wobble = (Simplex.noise3d(seed + 5, 3, 0.5, 6, p.x, p.y, p.z) - 0.5f) * 0.5f;
        return Mathf.clamp((polar(p) - polarStart) / 0.15f + wobble);
    }

    boolean isFrozen(Sector sector) {
        return polar(sector.tile.v) > 0.68f;
    }

    @Override
    public void getColor(Vec3 position, Color out) {
        float n = Simplex.noise3d(seed, 5, 0.6, 2.2, position.x, position.y, position.z);
        out.set(deepColor).lerp(shallowColor, Mathf.clamp((n - 0.35f) * 2.2f));
        if (n > 0.68f) out.lerp(rockColor, Mathf.clamp((n - 0.68f) * 6f));
        out.lerp(iceColor, iceAmount(position));
        out.a = 1f;
    }

    /** Every Notva sector map is 800x800 tiles (the maximum). */
    @Override
    public int getSectorSize(Sector sector) {
        return mapSize;
    }

    @Override
    public float getSizeScl() {
        return 2000;
    }

    @Override
    public void addWeather(Sector sector, Rules rules) {
        rules.weather.clear();
        WeatherEntry entry = new WeatherEntry(isFrozen(sector) ? Weathers.snow : Weathers.rain);
        entry.always = true;
        rules.weather.add(entry);
    }

    @Override
    public void genTile(Vec3 position, TileGen tile) {
        tile.floor = Blocks.deepwater;
    }

    // Fixed layout (no randomness): every sector looks the same. Offsets are in tiles from the map center.
    // Island circles: {dx, dy, radius}. The first group is the start island, the rest are small fixed islands.
    static final int[][] startIsland = {{0, 0, 24}, {13, 7, 15}, {-14, -8, 14}, {4, -17, 11}, {-6, 14, 12}};
    static final int[][] smallIslands = {{95, 40, 14}, {-120, -70, 12}, {60, -140, 15}};
    // Seabed ore patches: {dx, dy, radius, 0 = nickel / 1 = iron}.
    static final int[][] seabedOre = {
        {70, -10, 8, 0}, {-90, 60, 9, 0}, {10, -100, 9, 0}, {160, 110, 10, 0}, {-150, -120, 10, 0},
        {-60, -70, 7, 1}, {120, -50, 8, 1}, {-30, 110, 8, 1}, {200, -20, 9, 1}, {-200, 60, 9, 1}
    };
    // Coal patches on land: {dx, dy, width, height}.
    static final int[][] coalPatches = {{12, 6, 3, 3}, {-14, -10, 3, 3}, {-6, 3, 2, 2}, {95, 40, 2, 2}, {-120, -70, 2, 2}, {60, -140, 2, 2}};

    static float islandHeight(int[][] circles, int x, int y, int cx, int cy) {
        float h = -1f;
        for (int[] c : circles) {
            float d = Mathf.dst(x, y, cx + c[0], cy + c[1]);
            h = Math.max(h, (c[2] - d) / c[2]);
        }
        return h;
    }

    @Override
    protected void generate() {
        int cx = width / 2, cy = height / 2;
        boolean early = sector.id < earlySectors;
        boolean frozen = isFrozen(sector);

        pass((x, y) -> {
            // Only early sectors have rocky islands, the rest is open water.
            float h = -1f;
            if (early) {
                h = Math.max(islandHeight(startIsland, x, y, cx, cy), islandHeight(smallIslands, x, y, cx, cy));
            }

            if (h > 0.5f) floor = Blocks.stone;
            else if (h > 0.18f) floor = Blocks.sand;
            else if (h > 0f) floor = Blocks.sandWater;
            else if (h > -0.18f) floor = Blocks.water;
            else floor = Blocks.deepwater;

            // On the islands only sand (the beach floor) and coal are found.
            if (h > 0.18f) {
                for (int[] c : coalPatches) {
                    if (x >= cx + c[0] && x < cx + c[0] + c[2] && y >= cy + c[1] && y < cy + c[1] + c[3]) ore = Blocks.oreCoal;
                }
            }

            // Everything else lies on the seabed: nickel and iron in fixed patches.
            if (floor == Blocks.deepwater) {
                for (int[] c : seabedOre) {
                    if (Mathf.dst(x, y, cx + c[0], cy + c[1]) <= c[2]) {
                        floor = seabedFloor;
                        ore = c[3] == 1 ? NotvaBlocks.oreIron : NotvaBlocks.oreNickel;
                    }
                }
            }

            // Poles: frozen water and snowy islands.
            if (frozen) {
                if (floor == Blocks.deepwater || floor == Blocks.water || floor == Blocks.sandWater) floor = Blocks.ice;
                else if (floor == Blocks.sand) floor = Blocks.snow;
                else floor = Blocks.iceSnow;
            }

            // Guaranteed start supplies next to the core: 2 iron tiles.
            if (early && (x == cx + 5 || x == cx + 6) && y == cy + 3) ore = NotvaBlocks.oreIron;

            // Sectors without an island: the core stands on a metal pad.
            if (!early && Math.abs(x - cx) <= padRadius && Math.abs(y - cy) <= padRadius) {
                floor = Blocks.metalFloor;
                ore = Blocks.air;
            }

            // Enemy ship spawn on the right side, inside the playable area.
            if (x == cx + spawnOffset && y == cy) {
                floor = frozen ? Blocks.ice : Blocks.deepwater;
                ore = Blocks.spawn;
            }
        });

        Schematics.placeLaunchLoadout(cx, cy);

        state.rules.waves = true;
        state.rules.env = sector.planet.defaultEnv;
        state.rules.waveSpacing = 60f * 60f * 2f;
        // Naval waves only: the enemy attacks with ships.
        state.rules.spawns = Waves.generate(0.35f, new Rand(sector.id), false, false, true);
    }
}
