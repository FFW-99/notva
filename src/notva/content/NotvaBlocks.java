package notva.content;

import mindustry.type.Category;
import mindustry.type.ItemStack;
import mindustry.world.Block;
import notva.world.BridgePlatform;
import notva.world.DeepDrill;
import notva.world.NotvaOre;

public class NotvaBlocks {
    public static Block oreIron, oreNickel, oreManganese, oreCobalt, oreCopper, oreSalt, deepDrill, bridge;

    public static void load() {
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
