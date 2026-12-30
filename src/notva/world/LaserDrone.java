package notva.world;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.util.Time;
import mindustry.Vars;
import mindustry.gen.Unit;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.core.Renderer;
import mindustry.content.Fx;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.LaserBulletType;
import mindustry.gen.Sounds;
import mindustry.gen.UnitEntity;
import mindustry.graphics.MultiPacker;
import mindustry.graphics.Pal;
import mindustry.type.UnitType;
import mindustry.type.Weapon;

/** Core unit of Notva (tier 1-3, like alpha/beta/gamma): flies and shoots laser beams. Borrows the vanilla sprites until we draw our own. */
public class LaserDrone extends UnitType {
    final String donor;

    public LaserDrone(String name, int tier) {
        super(name);
        donor = tier == 1 ? "alpha" : tier == 2 ? "beta" : "gamma";
        constructor = UnitEntity::create;
        isEnemy = false;
        lowAltitude = true;
        flying = true;
        targetBuildingsMobile = false;
        mineSpeed = 6.5f + (tier - 1) * 0.75f;
        mineTier = tier == 3 ? 2 : 1;
        buildSpeed = 0.5f * tier - (tier == 3 ? 0.5f : 0f);
        drag = 0.05f;
        speed = 3f + (tier - 1) * 0.28f;
        rotateSpeed = 15f + (tier - 1) * 2f;
        accel = 0.1f;
        fogRadius = 0f;
        itemCapacity = tier == 1 ? 30 : tier == 2 ? 50 : 70;
        health = tier == 1 ? 170f : tier == 2 ? 260f : 380f;
        // The bigger the sprite, the farther back and the larger the engine flame.
        engineOffset = tier == 3 ? 8.5f : 6f;
        engineSize = tier == 3 ? 2.2f : 2.5f;
        hitSize = tier == 3 ? 16f : 8f + (tier - 1) * 1.5f;
        alwaysUnlocked = true;

        // Tier 3: no gun sprites, the lasers come out of the tips of the horns. Tiers 1-2: small guns.
        weapons.add(new Weapon(tier == 3 ? "" : "small-basic-weapon") {{
            reload = tier == 1 ? 20f : tier == 2 ? 30f : 50f;
            x = tier == 3 ? 3.9f : 2.75f;
            y = tier == 3 ? 7f : 1f;
            top = false;
            // Tiers 1-2: Eclipse laser sound, higher and shorter. Tier 3: the Foreshadow sound, low and rough.
            shootSound = tier == 3 ? Sounds.shootForeshadow : tier == 1 ? Sounds.shootAlpha : Sounds.shootEclipse;
            soundPitchMin = tier == 1 ? 1f : tier == 2 ? 1.3f : 1.1f;
            soundPitchMax = tier == 1 ? 1.15f : tier == 2 ? 1.45f : 1.25f;

            bullet = tier == 1 ? energyBolt() : tier == 2 ? smallLaser(tier) : eclipseLaser();
        }});
    }

    /** Tier 1 shot: a clump of energy with a blue trail (not a beam). */
    static BasicBulletType energyBolt() {
        return new BasicBulletType(5f, 16f) {{
            width = 7f;
            height = 10f;
            lifetime = 32f;
            backColor = Color.valueOf("7fe3ff");
            frontColor = Color.white;
            trailColor = Color.valueOf("7fe3ff");
            trailLength = 9;
            trailWidth = 1.8f;
            buildingDamageMultiplier = 0.25f;
            shootEffect = Fx.shootSmallColor;
            hitEffect = Fx.hitLaserBlast;
            despawnEffect = Fx.hitLaserBlast;
        }};
    }

    static LaserBulletType smallLaser(int tier) {
        return new LaserBulletType(tier == 1 ? 18f : 28f) {{
            length = 110f + (tier - 1) * 25f;
            width = 9f + (tier - 1) * 2f;
            colors = new Color[]{Color.valueOf("7fe3ff").a(0.4f), Color.valueOf("7fe3ff"), Color.white};
            buildingDamageMultiplier = 0.25f;
            hitEffect = Fx.hitLaserBlast;
            shootEffect = Fx.shootSmallColor;
            lightColor = Pal.lancerLaser;
            healPercent = 0f;
        }};
    }

    /** The laser of the Serpulo Eclipse (same look and effect), only shorter. */
    static LaserBulletType eclipseLaser() {
        return new LaserBulletType() {{
            damage = 40f;
            sideAngle = 20f;
            sideWidth = 1.5f;
            sideLength = 45f;
            width = 14f;
            length = 150f;
            buildingDamageMultiplier = 0.25f;
            shootEffect = Fx.shockwave;
            colors = new Color[]{Color.valueOf("ec7458aa"), Color.valueOf("ff9c5a"), Color.white};
        }};
    }

    /** Thinner mining beam than vanilla (vanilla scale is 0.75). */
    static final float mineBeamScale = 0.5f;

    @Override
    public void drawMiningBeam(Unit unit, float px, float py) {
        if (!unit.mining()) return;
        float swingScl = 12f, swingMag = Vars.tilesize / 8f;
        float flashScl = 0.3f;

        float ex = unit.mineTile.worldx() + Mathf.sin(Time.time + 48, swingScl, swingMag);
        float ey = unit.mineTile.worldy() + Mathf.sin(Time.time + 48, swingScl + 2f, swingMag);

        Draw.z(Layer.flyingUnit + 0.1f);
        Draw.color(Color.lightGray, Color.white, 1f - flashScl + Mathf.absin(Time.time, 0.5f, flashScl));
        Draw.alpha(Renderer.unitLaserOpacity);
        Drawf.laser(mineLaserRegion, mineLaserEndRegion, px, py, ex, ey, mineBeamScale);

        if (unit.isLocal()) {
            Lines.stroke(1f, Pal.accent);
            Lines.poly(unit.mineTile.worldx(), unit.mineTile.worldy(), 4, Vars.tilesize / 2f * Mathf.sqrt2, Time.time);
        }
        Draw.color();
    }

    @Override
    public void load() {
        super.load();
        if (Core.atlas.has(name)) { // own sprites exist
            if (!Core.atlas.has(name + "-cell")) cellRegion = Core.atlas.find("clear");
            return;
        }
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
