package notva.content;

import mindustry.world.Block;
import notva.world.NotvaOre;

public class NotvaBlocks {
    public static Block oreIron, oreNickel;

    public static void load() {
        // Temporary: vanilla titanium and lead ore sprites.
        oreIron = new NotvaOre("ore-iron", NotvaItems.iron, "ore-titanium");
        oreNickel = new NotvaOre("ore-nickel", NotvaItems.nickel, "ore-lead");
    }
}
