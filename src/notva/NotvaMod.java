package notva;

import arc.Events;
import arc.util.Log;
import mindustry.content.TechTree.TechNode;
import mindustry.game.EventType.ClientLoadEvent;
import mindustry.mod.Mod;
import mindustry.ui.dialogs.PlanetDialog;
import notva.content.NotvaBlocks;
import notva.content.NotvaItems;
import notva.content.NotvaPlanets;
import notva.content.NotvaTechTree;
import notva.content.NotvaUnits;

public class NotvaMod extends Mod {
    /** While the mod is in development everything is open: all sectors selectable, all research unlocked. Set to false for release. */
    public static final boolean DEV_OPEN = true;

    public NotvaMod() {
        Log.info("Notva mod loaded.");
    }

    @Override
    public void init() {
        NotvaGuard.init();

        if (DEV_OPEN) {
            Events.on(ClientLoadEvent.class, e -> {
                PlanetDialog.debugSelect = true;
                PlanetDialog.debugShowNumbers = true; // sector numbers on the globe: the start sector is number 10
                unlockAll(NotvaPlanets.notva.techTree);
            });
        }
    }

    static void unlockAll(TechNode node) {
        if (node == null) return;
        if (node.content != null) node.content.unlock();
        node.children.each(NotvaMod::unlockAll);
    }

    @Override
    public void loadContent() {
        NotvaItems.load();
        NotvaBlocks.load();
        NotvaUnits.load();
        NotvaPlanets.load();
        NotvaTechTree.load();
    }
}
