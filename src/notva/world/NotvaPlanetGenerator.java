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
import mindustry.game.Team;
import arc.struct.Seq;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.world.Tile;
import mindustry.world.blocks.storage.CoreBlock;
import notva.NotvaGuard;
import notva.NotvaMod;
import notva.content.NotvaPlanets;
import mindustry.game.Waves;
import mindustry.maps.generators.PlanetGenerator;
import mindustry.type.Sector;
import mindustry.type.Weather.WeatherEntry;
import mindustry.world.TileGen;
import notva.content.NotvaBlocks;

import static mindustry.Vars.content;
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

    /** Only the named sectors can be entered (add the numbers of new named sectors here). Numbered sectors are closed. */
    public static final int[] namedSectors = {10};

    static int testId = -1;

    /** The test sector is the lowest-numbered neighbour of the start sector (open it from the start sector). */
    public static int testSectorId() {
        if (testId < 0) {
            Sector start = NotvaPlanets.notva.sectors.get(NotvaMod.START_SECTOR);
            int best = Integer.MAX_VALUE;
            for (Sector s : start.near()) best = Math.min(best, s.id);
            testId = best;
        }
        return testId;
    }

    public static boolean isTest(Sector sector) {
        return sector.id == testSectorId();
    }

    public static boolean isNamed(Sector sector) {
        if (isTest(sector)) return true;
        for (int id : namedSectors) if (id == sector.id) return true;
        return false;
    }

    @Override
    public boolean allowLanding(Sector sector) {
        // In development the test sector can be entered at once, without capturing anything.
        if (NotvaMod.DEV_OPEN && isTest(sector)) return true;
        return isNamed(sector) && super.allowLanding(sector);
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
    static final int[][] startIsland = {{0, 0, 22}, {16, 8, 13}, {-17, -9, 12}, {5, -20, 10}, {-8, 17, 11}, {26, -6, 7}};
    static final int[][] smallIslands = {{62, 30, 12}, {-70, -38, 11}, {34, -70, 13}};
    // Seabed ore patches: {dx, dy, radius, type}. Types: 0 nickel, 1 iron, 2 manganese, 3 cobalt, 4 copper, 5 salt.
    static final int[][] seabedOre = {
        // close to the start island (a bridge or conveyor of 40 tiles reaches the core)
        {-44, 22, 5, 1}, {46, -24, 5, 0}, {30, 44, 5, 1}, {-36, -40, 5, 0},
        // middle distance
        {-80, 10, 7, 4}, {75, -55, 7, 2}, {-110, -20, 7, 3}, {60, 70, 7, 5},
        // farther away
        {90, -10, 7, 0}, {-95, 50, 8, 0}, {-60, -80, 7, 1}, {110, -60, 7, 1}, {-30, 100, 7, 1}, {10, -105, 8, 0},
        {-130, -100, 8, 2}, {130, 95, 8, 3}, {130, -120, 8, 4}, {-100, 120, 8, 5}
    };
    // Coal patches on land: {dx, dy, width, height}.
    static final int[][] coalPatches = {{14, 6, 3, 3}, {-16, -10, 3, 3}, {-6, 3, 2, 2}, {62, 30, 2, 2}, {-70, -38, 2, 2}, {34, -70, 2, 2}};

    // Fixed noise (same on every map) that makes the shapes uneven instead of round.
    static float wobble(int x, int y, double scale, int salt) {
        return Simplex.noise3d(1234 + salt, 3, 0.5, scale, x, y, 0f) - 0.5f;
    }

    static mindustry.world.Block seabedOreBlock(int type) {
        switch (type) {
            case 1: return NotvaBlocks.oreIron;
            case 2: return NotvaBlocks.oreManganese;
            case 3: return NotvaBlocks.oreCobalt;
            case 4: return NotvaBlocks.oreCopper;
            case 5: return NotvaBlocks.oreSalt;
            default: return NotvaBlocks.oreNickel;
        }
    }

    static float islandHeight(int[][] circles, int x, int y, int cx, int cy) {
        float h = -1f;
        float w = wobble(x, y, 1.0 / 9.0, 1);
        for (int[] c : circles) {
            float d = Mathf.dst(x, y, cx + c[0], cy + c[1]) + w * c[2] * 1.3f;
            h = Math.max(h, (c[2] - d) / c[2]);
        }
        return h;
    }

    /** Everything the planet has, ready to try. When new content is added to the mod, add it here too. */
    void buildTestBase(int cx, int cy) {
        Team team = state.rules.defaultTeam;

        // The big tier 3 core (tier 3 core unit) is full of every item.
        Tile coreTile = tiles.getn(cx, cy);
        if (coreTile.build instanceof CoreBlock.CoreBuild core) {
            for (Item item : content.items()) core.items.set(item, core.storageCapacity);
        }

        // A deep-water drill on the middle of every seabed ore patch.
        for (int[] c : seabedOre) {
            Tile t = tiles.get(cx + c[0], cy + c[1]);
            if (t != null) t.setBlock(NotvaBlocks.deepDrill, team);
        }

        // All core units are spawned when the world has loaded.
        NotvaGuard.pendingTestUnits = true;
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
                    if (Mathf.dst(x, y, cx + c[0], cy + c[1]) + wobble(x, y, 1.0 / 5.0, 2) * c[2] * 1.2f <= c[2]) {
                        floor = seabedFloor;
                        ore = seabedOreBlock(c[3]);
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

        // Our own core instead of the vanilla shard (the launch items are carried over).
        boolean test = isTest(sector);
        Tile coreAt = tiles.getn(cx, cy);
        Seq<ItemStack> launchItems = new Seq<>();
        if (coreAt.build != null && coreAt.build.items != null) {
            for (Item item : content.items()) if (coreAt.build.items.get(item) > 0) launchItems.add(new ItemStack(item, coreAt.build.items.get(item)));
        }
        coreAt.setBlock(test ? NotvaBlocks.core3 : NotvaBlocks.core1, state.rules.defaultTeam);
        if (coreAt.build != null) for (ItemStack st : launchItems) coreAt.build.items.add(st.item, st.amount);

        // Test sector: everything is ready (big core with all items, a drill on every ore patch, all core units).
        if (test) buildTestBase(cx, cy);

        state.rules.waves = !test;
        state.rules.infiniteResources = test;
        state.rules.env = sector.planet.defaultEnv;
        state.rules.waveSpacing = 60f * 60f * 2f;
        // Naval waves only: the enemy attacks with ships.
        state.rules.spawns = Waves.generate(0.35f, new Rand(sector.id), false, false, true);
    }
}
