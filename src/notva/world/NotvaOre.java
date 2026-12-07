package notva.world;

import arc.Core;
import mindustry.graphics.MultiPacker;
import mindustry.type.Item;
import mindustry.world.blocks.environment.OreBlock;

/** Ore that reuses sprites of an existing vanilla ore until we draw our own. */
public class NotvaOre extends OreBlock {
    private final String spriteName;

    public NotvaOre(String name, Item item, String spriteName) {
        super(name, item);
        this.spriteName = spriteName;
    }

    @Override
    public void load() {
        super.load();
        // Own sprites (ore-xxx1..3) win over the borrowed ones.
        if (Core.atlas.has(name + "1")) return;
        for (int i = 0; i < variantRegions.length; i++) {
            variantRegions[i] = Core.atlas.find(spriteName + (i + 1));
        }
        region = variantRegions[0];
    }

    @Override
    public void createIcons(MultiPacker packer) {
        if (packer.has(name + "1")) super.createIcons(packer);
    }
}
