package notva.content;

import arc.graphics.Color;
import mindustry.type.Item;

public class NotvaItems {
    public static Item iron, nickel, monel, invar;

    public static void load() {
        iron = new Item("iron", Color.valueOf("8a8f98")) {{
            hardness = 1;
            cost = 0.8f;
        }};

        nickel = new Item("nickel", Color.valueOf("b9c4cc")) {{
            hardness = 2;
            cost = 1f;
        }};

        monel = new Item("monel", Color.valueOf("8fb0bf")) {{
            cost = 1.2f;
        }};

        invar = new Item("invar", Color.valueOf("a9b4bd")) {{
            cost = 1.4f;
        }};
    }
}
