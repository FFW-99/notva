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
    // No islands closer to the map edge than this share of the map size.
    static final float edgeMargin = 0.25f;
    // Higher value = fewer islands away from the start island.
    static final float islandThreshold = 0.64f;
    // Higher value = fewer seabed ore patches.
    static final float shoalThreshold = 0.70f;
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

    /** In dev mode every sector can be selected and entered. */
    @Override
    public boolean allowLanding(Sector sector) {
        return notva.NotvaMod.DEV_OPEN || super.allowLanding(sector);
    }

    @Override
    public boolean allowAcceleratorLanding(Sector sector) {
        return notva.NotvaMod.DEV_OPEN || super.allowAcceleratorLanding(sector);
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

    @Override
    protected void generate() {
        int cx = width / 2, cy = height / 2;
        boolean early = sector.id < earlySectors;
        boolean frozen = isFrozen(sector);
        float landR = 30f;
        float zOff = sector.id * 13f;

        pass((x, y) -> {
            // Height above the sea: only early sectors have a rocky island, the rest is open water.
            float h = -1f;
            if (early) {
                float d = Mathf.dst(x, y, cx, cy);
                float wobble = (Simplex.noise3d(seed + 1, 3, 0.5, 1.0 / 14.0, x, y, zOff) - 0.5f) * 14f;
                h = (landR - (d + wobble)) / landR;
                // Extra islands only away from the map edges.
                int edge = Math.min(Math.min(x, y), Math.min(width - 1 - x, height - 1 - y));
                if (edge > Math.min(width, height) * edgeMargin) {
                    float v = Simplex.noise3d(seed + 2, 6, 0.55, 1.0 / 55.0, x, y, zOff);
                    h = Math.max(h, (v - islandThreshold) * 3f);
                }
            }

            if (h > 0.5f) floor = Blocks.stone;
            else if (h > 0.18f) floor = Blocks.sand;
            else if (h > 0f) floor = Blocks.sandWater;
            else if (h > -0.18f) floor = Blocks.water;
            else floor = Blocks.deepwater;

            // On the islands only sand (the beach floor) and coal are found.
            if (h > 0.18f && Simplex.noise3d(seed + 6, 3, 0.6, 1.0 / 9.0, x, y, zOff + 90f) > 0.64f) {
                ore = Blocks.oreCoal;
            }

            // Everything else lies on the seabed: nickel and iron on shoals in the open water.
            if (floor == Blocks.deepwater) {
                float s = Simplex.noise3d(seed + 7, 3, 0.55, 1.0 / 22.0, x, y, zOff);
                if (s > shoalThreshold) {
                    floor = seabedFloor;
                    boolean iron = Simplex.noise3d(seed + 8, 2, 0.5, 1.0 / 12.0, x, y, zOff) > 0.62f;
                    ore = iron ? NotvaBlocks.oreIron : NotvaBlocks.oreNickel;
                }
            }

            // Poles: frozen water and snowy islands.
            if (frozen) {
                if (floor == Blocks.deepwater || floor == Blocks.water || floor == Blocks.sandWater) floor = Blocks.ice;
                else if (floor == Blocks.sand) floor = Blocks.snow;
                else floor = Blocks.iceSnow;
            }

            // Guaranteed start supplies next to the core: 2 iron tiles and a 2x2 coal patch.
            if (early) {
                if ((x == cx + 5 || x == cx + 6) && y == cy + 3) ore = NotvaBlocks.oreIron;
                if (x >= cx - 6 && x <= cx - 5 && y >= cy + 3 && y <= cy + 4) ore = Blocks.oreCoal;
            }

            // Sectors without an island: the core stands on a metal pad.
            if (!early && Math.abs(x - cx) <= padRadius && Math.abs(y - cy) <= padRadius) {
                floor = Blocks.metalFloor;
                ore = Blocks.air;
            }

            // Enemy ship spawn on the right side of the map.
            if (x == width - 24 && y == cy) {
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
