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
        for (int i = 0; i < variantRegions.length; i++) {
            variantRegions[i] = Core.atlas.find(spriteName + (i + 1));
        }
        region = variantRegions[0];
    }

    @Override
    public void createIcons(MultiPacker packer) {
        // No own sprites yet.
    }
}
