package notva.content;

import arc.graphics.Color;
import mindustry.type.Item;
import notva.world.DonorItem;

public class NotvaItems {
    public static Item iron, nickel, monel, invar;

    public static void load() {
        // Icons are borrowed from Serpulo items for now.
        iron = new DonorItem("iron", Color.valueOf("8a8f98"), "titanium") {{
            hardness = 1;
            cost = 0.8f;
        }};

        nickel = new DonorItem("nickel", Color.valueOf("b9c4cc"), "lead") {{
            hardness = 2;
            cost = 1f;
        }};

        monel = new DonorItem("monel", Color.valueOf("8fb0bf"), "metaglass") {{
            cost = 1.2f;
        }};

        invar = new DonorItem("invar", Color.valueOf("a9b4bd"), "graphite") {{
            cost = 1.4f;
        }};
    }
}
