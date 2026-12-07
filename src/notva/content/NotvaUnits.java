package notva.content;

import mindustry.type.UnitType;
import notva.world.LaserDrone;

public class NotvaUnits {
    public static UnitType laserDrone;

    public static void load() {
        laserDrone = new LaserDrone("laser-drone");
    
    }
}
