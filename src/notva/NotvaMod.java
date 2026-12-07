package notva;

import arc.util.Log;
import mindustry.mod.Mod;
import notva.content.NotvaBlocks;
import notva.content.NotvaItems;
import notva.content.NotvaPlanets;
import notva.content.NotvaTechTree;

public class NotvaMod extends Mod {

    public NotvaMod() {
        Log.info("Notva mod loaded.");
    }

    @Override
    public void loadContent() {
        NotvaItems.load();
        NotvaBlocks.load();
        NotvaPlanets.load();
        NotvaTechTree.load();
    }
}
