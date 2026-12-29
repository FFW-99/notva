package notva.content;

import mindustry.type.UnitType;
import notva.world.LaserDrone;

public class NotvaUnits {
    /** Core units: tier 1 (shard), tier 2 (foundation), tier 3 (nucleus). */
    public static UnitType laserDrone, laserDrone2, laserDrone3;

    public static void load() {
        laserDrone = new LaserDrone("laser-drone", 1);
        laserDrone2 = new LaserDrone("laser-drone-2", 2);
        laserDrone3 = new LaserDrone("laser-drone-3", 3);
    }
}
