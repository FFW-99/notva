package notva.content;

import mindustry.type.Category;
import mindustry.type.ItemStack;
import mindustry.world.Block;
import notva.world.BridgePlatform;
import mindustry.world.meta.BuildVisibility;
import notva.world.DeepDrill;
import notva.world.NotvaCore;
import notva.world.NotvaOre;

public class NotvaBlocks {
    public static Block core1, core2, core3, oreIron, oreNickel, oreManganese, oreCobalt, oreCopper, oreSalt, deepDrill, bridge;

    public static void load() {
        // Cores: tier 1-3, each has its own laser drone as the core unit. Sprites are borrowed from the vanilla cores for now.
        core1 = new NotvaCore("core", "core-shard") {{
            requirements(Category.effect, BuildVisibility.coreZoneOnly, ItemStack.with(NotvaItems.iron, 1000));
            alwaysUnlocked = true;
            isFirstTier = true;
            unitType = NotvaUnits.laserDrone;
            health = 1100;
            itemCapacity = 4000;
            size = 3;
            buildCostMultiplier = 2f;
            unitCapModifier = 8;
        }};

        core2 = new NotvaCore("core-2", "core-foundation") {{
            requirements(Category.effect, ItemStack.with(NotvaItems.iron, 3000, NotvaItems.nickel, 2000));
            unitType = NotvaUnits.laserDrone2;
            health = 3500;
            itemCapacity = 9000;
            size = 4;
            thrusterLength = 34 / 4f;
            unitCapModifier = 16;
        }};

        core3 = new NotvaCore("core-3", "core-nucleus") {{
            requirements(Category.effect, ItemStack.with(NotvaItems.iron, 6000, NotvaItems.nickel, 4000, NotvaItems.monel, 2000));
            unitType = NotvaUnits.laserDrone3;
            health = 6000;
            itemCapacity = 13000;
            size = 5;
            thrusterLength = 40 / 4f;
            unitCapModifier = 24;
            researchCostMultiplier = 0.11f;
        }};

        // Ore: temporary vanilla titanium and lead ore sprites.
        oreIron = new NotvaOre("ore-iron", NotvaItems.iron, "ore-titanium");
        oreNickel = new NotvaOre("ore-nickel", NotvaItems.nickel, "ore-lead");
        oreManganese = new NotvaOre("ore-manganese", NotvaItems.manganese, "ore-scrap");
        oreCobalt = new NotvaOre("ore-cobalt", NotvaItems.cobalt, "ore-thorium");
        oreCopper = new NotvaOre("ore-copper", NotvaItems.copper, "ore-copper");
        oreSalt = new NotvaOre("ore-salt", NotvaItems.salt, "ore-beryllium");

        // Deep-water drill: costs 10 iron, mines with a laser, can be placed on any tile.
        deepDrill = new DeepDrill("deep-drill") {{
            requirements(Category.production, ItemStack.with(NotvaItems.iron, 10));
            size = 2;
            tier = 3;
            drillTime = 280f;
        }};

        // Bridge: a platform that can be placed on any tile.
        bridge = new BridgePlatform("bridge") {{
            requirements(Category.distribution, ItemStack.with(NotvaItems.iron, 5));
        }};
    }
}
