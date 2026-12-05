package notva.content;

import arc.graphics.Color;
import mindustry.content.Planets;
import mindustry.game.Team;
import mindustry.graphics.g3d.HexMesh;
import mindustry.graphics.g3d.HexSkyMesh;
import mindustry.graphics.g3d.MultiMesh;
import mindustry.type.Planet;
import mindustry.world.meta.Env;
import notva.world.NotvaPlanetGenerator;

public class NotvaPlanets {
    public static Planet notva;

    public static void load() {
        // Grid size 2 = 92 sectors (69 numbered + 23 story), same size as Erekir.
        notva = new Planet("notva", Planets.sun, 1f, 2) {{
            generator = new NotvaPlanetGenerator();
            meshLoader = () -> new HexMesh(this, 6);
            cloudMeshLoader = () -> new MultiMesh(
                new HexSkyMesh(this, 4, 0.5f, 0.15f, 5, Color.valueOf("dce9f5").a(0.6f), 2, 0.45f, 1f, 0.42f)
            );

            atmosphereColor = Color.valueOf("3a6ea5");
            iconColor = Color.valueOf("4f8fd6");
            atmosphereRadIn = 0.02f;
            atmosphereRadOut = 0.3f;
            hasAtmosphere = true;
            defaultEnv = Env.terrestrial | Env.oxygen;

            accessible = true;
            alwaysUnlocked = true;
            allowWaves = true;
            startSector = 10;

            ruleSetter = r -> {
                r.waveTeam = Team.crux;
                r.placeRangeCheck = false;
            };
        }};
    }
}
