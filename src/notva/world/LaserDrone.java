package notva.world;

import arc.Core;
import arc.graphics.Color;
import mindustry.content.Fx;
import mindustry.entities.bullet.LaserBulletType;
import mindustry.gen.Sounds;
import mindustry.gen.UnitEntity;
import mindustry.graphics.MultiPacker;
import mindustry.graphics.Pal;
import mindustry.type.UnitType;
import mindustry.type.Weapon;

/** Core unit of Notva: flies like alpha but shoots laser beams. Borrows the alpha sprites until we draw our own. */
public class LaserDrone extends UnitType {
    static final String donor = "alpha";

    public LaserDrone(String name) {
        super(name);
        constructor = UnitEntity::create;
        isEnemy = false;
        lowAltitude = true;
        flying = true;
        targetBuildingsMobile = false;
        mineSpeed = 6.5f;
        mineTier = 1;
        buildSpeed = 0.5f;
        drag = 0.05f;
        speed = 3f;
        rotateSpeed = 15f;
        accel = 0.1f;
        fogRadius = 0f;
        itemCapacity = 30;
        health = 170f;
        engineOffset = 6f;
        hitSize = 8f;
        alwaysUnlocked = true;

        weapons.add(new Weapon("small-basic-weapon") {{
            reload = 38f;
            x = 2.75f;
            y = 1f;
            top = false;
            shootSound = Sounds.shootAlpha;

            bullet = new LaserBulletType(18f) {{
                length = 110f;
                width = 9f;
                colors = new Color[]{Color.valueOf("7fe3ff").a(0.4f), Color.valueOf("7fe3ff"), Color.white};
                buildingDamageMultiplier = 0.25f;
                hitEffect = Fx.hitLaserBlast;
                shootEffect = Fx.shootSmallColor;
                lightColor = Pal.lancerLaser;
                healPercent = 0f;
            }};
        }});
    }

    @Override
    public void load() {
        super.load();
        if (Core.atlas.has(name)) return; // own sprites exist
        region = previewRegion = Core.atlas.find(donor);
        cellRegion = Core.atlas.find(donor + "-cell");
        outlineRegion = Core.atlas.find(donor + "-outline", region);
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
}
