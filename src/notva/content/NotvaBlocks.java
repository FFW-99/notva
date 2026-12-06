package notva.content;

import mindustry.world.Block;
import notva.world.NotvaOre;

package notva.content;

import mindustry.type.Category;
import mindustry.type.ItemStack;
import mindustry.world.Block;
import notva.world.BridgePlatform;
import notva.world.DeepDrill;
import notva.world.NotvaOre;

public class NotvaBlocks {
    public static Block oreIron, oreNickel, deepDrill, bridge;

    public static void load() {
        // Ore: temporary vanilla titanium and lead ore sprites.
        oreIron = new NotvaOre("ore-iron", NotvaItems.iron, "ore-titanium");
        oreNickel = new NotvaOre("ore-nickel", NotvaItems.nickel, "ore-lead");

        // Deep-water drill: 2x2, costs 10 iron, mines with a laser, works on deep water.
        deepDrill = new DeepDrill("deep-drill") {{
            requirements(Category.production, ItemStack.with(NotvaItems.iron, 10));
            size = 2;
            tier = 3;
            drillTime = 280f;
        }};

        // Bridge: 3x3 platform, can be placed on any tile.
        bridge = new BridgePlatform("bridge") {{
            requirements(Category.distribution, ItemStack.with(NotvaItems.iron, 5));
        }};
    }
}public class NotvaBlocks {
    public static Block oreIron, oreNickel;

    public static void load() {
        // Temporary: vanilla titanium and lead ore sprites.
        oreIron = new NotvaOre("ore-iron", NotvaItems.iron, "ore-titanium");
        oreNickel = new NotvaOre("ore-nickel", NotvaItems.nickel, "ore-lead");
    }
}
