package notva.world;

import arc.Core;
import arc.struct.Seq;
import mindustry.content.Blocks;
import mindustry.game.Team;
import mindustry.gen.Unit;
import mindustry.graphics.MultiPacker;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.blocks.environment.Floor;

/**
 * Bridge: can be built only over water. When it is finished the water under it
 * turns into a metal floor and the bridge block disappears, so anything can be built on top.
 */
public class BridgePlatform extends Block {
    static final String donor = "metal-floor";

    public BridgePlatform(String name) {
        super(name);
        size = 3;
        solid = false;
        floating = true;
        placeableLiquid = true;
        update = false;
        rebuildable = false;
    }

    @Override
    public void load() {
        super.load();
        if (!Core.atlas.has(name)) region = Core.atlas.find(donor);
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

    /** Placement is allowed only if at least one tile under the bridge is water. */
    @Override
    public boolean canPlaceOn(Tile tile, Team team, int rotation) {
        Seq<Tile> tiles = new Seq<>();
        tile.getLinkedTilesAs(this, tiles);
        for (Tile t : tiles) {
            if (t.floor().isLiquid) return true;
        }
        return false;
    }

    @Override
    public void placeEnded(Tile tile, Unit builder, int rotation, Object config) {
        Seq<Tile> tiles = new Seq<>();
        tile.getLinkedTilesAs(this, tiles);

        // Remove the bridge block itself first, the floor stays.
        tile.setAir();

        Floor metal = (Floor) Blocks.metalFloor;
        for (Tile t : tiles) {
            if (t.floor().isLiquid) {
                t.setFloor(metal);
                t.setOverlay(Blocks.air);
            }
        }
    }
}
