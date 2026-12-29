package notva.content;

import mindustry.content.Blocks;
import mindustry.type.ItemStack;

import static mindustry.content.TechTree.*;

public class NotvaTechTree {

    public static void load() {
        NotvaPlanets.notva.techTree = nodeRoot("notva", NotvaBlocks.core1, () -> {
            node(NotvaBlocks.core2, ItemStack.with(NotvaItems.iron, 3000, NotvaItems.nickel, 2000), () -> {
                node(NotvaBlocks.core3, ItemStack.with(NotvaItems.iron, 6000, NotvaItems.nickel, 4000, NotvaItems.monel, 2000), () -> {
                });
            });

            // Resources
            node(NotvaItems.iron, () -> {
                node(NotvaItems.nickel, () -> {
                    node(NotvaItems.monel);
                    node(NotvaItems.invar);
                    node(NotvaItems.cobalt);
                });
                node(NotvaItems.manganese);
                node(NotvaItems.copper);
                node(NotvaItems.salt);
            });

            // Our own blocks: the deep-water laser drill and the 3x3 bridge.
            node(NotvaBlocks.deepDrill, ItemStack.with(NotvaItems.iron, 10), () -> {
            });
            node(NotvaBlocks.bridge, ItemStack.with(NotvaItems.iron, 5), () -> {
            });

            // Vanilla blocks for now; research is paid with Notva iron.
            node(Blocks.conveyor, ItemStack.with(NotvaItems.iron, 10), () -> {
                node(Blocks.junction, ItemStack.with(NotvaItems.iron, 10), () -> {
                    node(Blocks.itemBridge, ItemStack.with(NotvaItems.iron, 20), () -> {
                    });
                });
            });

            node(Blocks.graphitePress, ItemStack.with(NotvaItems.iron, 20), () -> {
            });

            node(Blocks.powerNode, ItemStack.with(NotvaItems.iron, 20), () -> {
                node(Blocks.combustionGenerator, ItemStack.with(NotvaItems.iron, 30), () -> {
                });
            });

            // Laser/electric turrets
            node(Blocks.arc, ItemStack.with(NotvaItems.iron, 40), () -> {
                node(Blocks.lancer, ItemStack.with(NotvaItems.iron, 80, NotvaItems.nickel, 40), () -> {
                });
            });
        });
    }
            }
