package notva.content;

import mindustry.content.Blocks;

import static mindustry.content.TechTree.*;

public class NotvaTechTree {

    public static void load() {
        NotvaPlanets.notva.techTree = nodeRoot("notva", Blocks.coreShard, () -> {
            node(NotvaItems.iron, () -> {
                node(NotvaItems.nickel, () -> {
                    node(NotvaItems.monel);
                    node(NotvaItems.invar);
                });
            });
        });
    }
}
