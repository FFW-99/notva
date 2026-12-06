package notva.world;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import mindustry.gen.Building;
import mindustry.graphics.MultiPacker;
import mindustry.world.Block;

import static mindustry.Vars.tilesize;

/** A 3x3 bridge platform that can be placed on any tile, including deep water. */
public class BridgePlatform extends Block {
    static final String donor = "metal-floor";
    TextureRegion floorRegion;

    public BridgePlatform(String name) {
        super(name);
        size = 3;
        solid = false;
        floating = true;
        placeableLiquid = true;
        update = false;
        buildType = BridgeBuild::new;
    }

    @Override
    public void load() {
        super.load();
        floorRegion = Core.atlas.find(donor);
        region = floorRegion;
    }

    @Override
    public void loadIcon() {
        super.loadIcon();
        fullIcon = uiIcon = Core.atlas.find(donor);
    }

    @Override
    public void createIcons(MultiPacker packer) {
        // No own sprites yet.
    }

    public class BridgeBuild extends Building {
        @Override
        public void draw() {
            for (int i = -1; i <= 1; i++) {
                for (int j = -1; j <= 1; j++) {
                    Draw.rect(floorRegion, x + i * tilesize, y + j * tilesize);
                }
            }
        }
    }
}
