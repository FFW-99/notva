package notva;

import arc.Core;
import arc.Events;
import arc.util.Log;
import mindustry.content.TechTree.TechNode;
import mindustry.game.EventType.ClientLoadEvent;
import mindustry.game.EventType.Trigger;
import mindustry.type.Sector;
import mindustry.mod.Mod;
import mindustry.ui.dialogs.PlanetDialog;
import notva.content.NotvaBlocks;
import notva.content.NotvaItems;
import notva.content.NotvaPlanets;
import notva.world.NotvaPlanetGenerator;
import notva.content.NotvaTechTree;
import notva.content.NotvaUnits;

import static mindustry.Vars.ui;

public class NotvaMod extends Mod {
    /** While the mod is in development everything is open: all sectors selectable, all research unlocked. Set to false for release. */
    public static final boolean DEV_OPEN = true;
    /** Number of the first sector, named "Start" / "Начало". */
    public static final int START_SECTOR = 10;

    public NotvaMod() {
        Log.info("Notva mod loaded.");
    }

    @Override
    public void init() {
        NotvaGuard.init();

        // The first sector always has a name and is always available.
        Events.on(ClientLoadEvent.class, e -> {
            Sector start = NotvaPlanets.notva.sectors.get(START_SECTOR);
            start.info.name = Core.bundle.get("notva.sector.start");
            NotvaPlanets.notva.sectors.get(NotvaPlanetGenerator.testSectorId()).info.name = Core.bundle.get("notva.sector.test");
        });

        if (DEV_OPEN) {
            Events.on(ClientLoadEvent.class, e -> {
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
