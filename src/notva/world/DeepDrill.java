package notva.world;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.struct.Seq;
import arc.util.Time;
import mindustry.graphics.Layer;
import mindustry.graphics.MultiPacker;
import mindustry.world.Tile;
import mindustry.world.blocks.production.Drill;

/**
 * Deep-water drill: can stand on deep water and mines with a laser beam.
 * Uses the mechanical drill sprites until we draw our own.
 */
public class DeepDrill extends Drill {
    static final Color laserColor = Color.valueOf("7fe3ff");
    static final String donor = "mechanical-drill";

    public DeepDrill(String name) {
        super(name);
        floating = true;
        placeableLiquid = true;
        buildType = DeepDrillBuild::new;
    }

    @Override
    public void load() {
        super.load();
        if (Core.atlas.has(name)) return; // own sprites exist
        region = Core.atlas.find(donor);
        rotatorRegion = Core.atlas.find(donor + "-rotator");
        topRegion = Core.atlas.find(donor + "-top");
        rimRegion = Core.atlas.find(donor + "-rim");
    }

    @Override
    public void loadIcon() {
        super.loadIcon();
        if (!Core.atlas.has(name)) fullIcon = uiIcon = Core.atlas.find(donor);
    }

    @Override
    public void createIcons(MultiPacker packer) {
        if (packer.has(name)) super.createIcons(packer);
    }

    public class DeepDrillBuild extends DrillBuild {
        final Seq<Tile> tmp = new Seq<>();

        @Override
        public void draw() {
            super.draw();

            if (dominantItem == null || efficiency <= 0f) return;

            Draw.z(Layer.blockOver);
            tmp.clear();
            tile.getLinkedTilesAs(block, tmp);
            for (Tile other : tmp) {
                if (other.drop() != dominantItem) continue;
                float pulse = 0.6f + Mathf.absin(Time.time, 6f, 0.4f);
                Draw.color(laserColor, pulse);
                Lines.stroke(1.2f);
                Lines.line(x, y, other.worldx(), other.worldy());
                Fill.circle(other.worldx(), other.worldy(), 1.4f * pulse);
            }
            Draw.reset();
        }
    }
}
