package notva.world;

import arc.Core;
import arc.graphics.Color;
import mindustry.type.Item;

/** An item that borrows the icon of an existing Serpulo item until we draw our own. */
public class DonorItem extends Item {
    private final String donor;

    public DonorItem(String name, Color color, String donor) {
        super(name, color);
        this.donor = donor;
    }

    @Override
    public void loadIcon() {
        super.loadIcon();
        // Own sprite (sprites/<name>.png) wins over the borrowed one.
        if (!Core.atlas.has(name)) fullIcon = uiIcon = Core.atlas.find(donor);
    }
}
