package notva.world;

import arc.Core;
import mindustry.Vars;
import mindustry.graphics.MultiPacker;
import mindustry.world.Block;
import mindustry.world.blocks.storage.CoreBlock;

/** Core of Notva. Borrows the sprites of a vanilla core until we draw our own. */
public class NotvaCore extends CoreBlock {
    final String donor;

    public NotvaCore(String name, String donor) {
        super(name);
        this.donor = donor;
    }

    Block donorBlock() {
        return Vars.content.block(donor);
    }

    @Override
    public void load() {
        super.load();
        if (Core.atlas.has(name)) return; // own sprites exist
        Block d = donorBlock();
        if (d == null) return;
        region = d.region;
        teamRegion = d.teamRegion;
        teamRegions = d.teamRegions;
        if (d instanceof CoreBlock c) {
            thruster1 = c.thruster1;
            thruster2 = c.thruster2;
        }
    }

    @Override
    public void loadIcon() {
        super.loadIcon();
        Block d = donorBlock();
        if (!Core.atlas.has(name) && d != null) {
            fullIcon = d.fullIcon;
            uiIcon = d.uiIcon;
        }
    }

    @Override
    public void createIcons(MultiPacker packer) {
        if (packer.has(name)) super.createIcons(packer);
    }
}
