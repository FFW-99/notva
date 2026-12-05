package notva.content;

import arc.graphics.Color;
import mindustry.content.Planets;
import mindustry.graphics.g3d.HexMesh;
import mindustry.maps.planet.SerpuloPlanetGenerator;
import mindustry.type.Planet;

public class NotvaPlanets {
    public static Planet notva;

    public static void load() {
        notva = new Planet("notva", Planets.sun, 1f, 3) {{
            // Temporary generator; our own water generator comes later.
            generator = new SerpuloPlanetGenerator();
            meshLoader = () -> new HexMesh(this, 6);

            atmosphereColor = Color.valueOf("3a6ea5");
            iconColor = Color.valueOf("4f8fd6");
            atmosphereRadIn = 0.02f;
            atmosphereRadOut = 0.3f;
            hasAtmosphere = true;

            accessible = true;
            alwaysUnlocked = true;
            startSector = 1;
        }};
    }
}
