package notva.content;

import arc.graphics.Color;
import mindustry.type.Item;
import notva.world.DonorItem;

public class NotvaItems {
    public static Item iron, nickel, monel, invar, manganese, cobalt, copper, salt;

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

        // Seabed resources (mined with the deep-water laser drill).
        manganese = new DonorItem("manganese", Color.valueOf("8d6e8f"), "scrap") {{
            hardness = 3;
            cost = 1.2f;
        }};

        cobalt = new DonorItem("cobalt", Color.valueOf("3f6fc4"), "surge-alloy") {{
            hardness = 3;
            cost = 1.5f;
        }};

        copper = new DonorItem("copper", Color.valueOf("c9784a"), "copper") {{
            hardness = 1;
            cost = 0.9f;
        }};

        salt = new DonorItem("salt", Color.valueOf("e9eef2"), "sand") {{
            hardness = 1;
            cost = 0.6f;
        }};
    }
}
