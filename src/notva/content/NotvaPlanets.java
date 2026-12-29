package notva.content;

import arc.graphics.Color;
import arc.graphics.Gl;
import arc.graphics.g3d.Camera3D;
import arc.graphics.g3d.VertexBatch3D;
import arc.math.Mathf;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.content.Planets;
import mindustry.game.Team;
import mindustry.graphics.g3d.HexMesh;
import mindustry.graphics.g3d.HexSkyMesh;
import mindustry.graphics.g3d.MultiMesh;
import mindustry.graphics.g3d.PlanetParams;
import mindustry.type.ItemStack;
import mindustry.type.Planet;
import mindustry.type.Sector;
import notva.NotvaMod;
import mindustry.world.meta.Env;
import notva.world.NotvaPlanetGenerator;

import static mindustry.Vars.ui;

public class NotvaPlanets {
    public static Planet notva;

    public static void load() {
        // Grid size 2 = 92 sectors (69 numbered + 23 story), same size as Erekir.
        notva = new Planet("notva", Planets.sun, 1f, 2) {
            // In development the test sector counts as a start sector while you look at it, so you can land on it directly.
            @Override
            public Sector getStartSector() {
                if (NotvaMod.DEV_OPEN && ui != null && ui.planet != null && ui.planet.isShown()) {
                    Sector s = ui.planet.selected != null ? ui.planet.selected : ui.planet.hovered;
                    if (s != null && s.planet == this && NotvaPlanetGenerator.isTest(s)) return s;
                }
                return super.getStartSector();
            }

            // Sectors that can be entered glow white like unlocked sectors on other planets; all others stay dark.
            @Override
            public void renderSectors(VertexBatch3D batch, Camera3D cam, PlanetParams params) {
                super.renderSectors(batch, cam, params);
                if (params.uiAlpha <= 0.02f) return;

                float pulse = Mathf.absin(Time.time, 10f, 1f);
                Color color = Tmp.c2.set(Team.derelict.color).lerp(Color.white, pulse).mul(0.8f).a(params.uiAlpha);
                for (Sector sec : sectors) {
                    if (sec.hasBase()) continue; // sectors with a base are already highlighted by the game
                    boolean open = sec.id == startSector || generator.allowLanding(sec);
                    if (open) drawSelection(batch, sec, color, 0.026f, -0.001f);
                }
                batch.flush(Gl.triangles);
            }

            {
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
                r.loadout = ItemStack.list(NotvaItems.iron, 200);
            };
        }
        };
    }
}
