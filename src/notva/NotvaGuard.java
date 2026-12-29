package notva;

import arc.Core;
import arc.Events;
import arc.graphics.Color;
import arc.struct.ObjectFloatMap;
import arc.util.Time;
import mindustry.content.Blocks;
import mindustry.content.Fx;
import mindustry.core.GameState;
import mindustry.game.EventType.*;
import mindustry.gen.Call;
import mindustry.gen.Groups;
import mindustry.gen.Player;
import mindustry.gen.Unit;
import mindustry.type.UnitType;
import mindustry.world.blocks.storage.CoreBlock;
import notva.content.NotvaPlanets;
import notva.content.NotvaUnits;

import static mindustry.Vars.*;

/** Notva sector rules: the core unit shoots lasers and you may not fly too far from the core. */
public class NotvaGuard {
    /** Seconds before annihilation. */
    public static final float graceSeconds = 15f;

    /** Search limit for the map edge, in tiles. */
    public static final float maxTiles = 400f;
    /** Share of the way from the core to the map edge after which the warning starts. */
    public static final float zoneShare = 0.5f;

    /** Set by the test sector generator: spawn all core units once after the world has loaded. */
    public static boolean pendingTestUnits;

    static final ObjectFloatMap<Player> timers = new ObjectFloatMap<>();
    static float announceTimer;
    static UnitType[] vanillaUnits, notvaUnits;
    static CoreBlock[] cores;

    public static void init() {
        cores = new CoreBlock[]{(CoreBlock) Blocks.coreShard, (CoreBlock) Blocks.coreFoundation, (CoreBlock) Blocks.coreNucleus};
        vanillaUnits = new UnitType[cores.length];
        notvaUnits = new UnitType[]{NotvaUnits.laserDrone, NotvaUnits.laserDrone2, NotvaUnits.laserDrone3};
        for (int i = 0; i < cores.length; i++) vanillaUnits[i] = cores[i].unitType;

        Events.on(WorldLoadEvent.class, e -> {
            timers.clear();
            boolean notva = isNotva();
            for (int i = 0; i < cores.length; i++) {
                cores[i].unitType = notva ? notvaUnits[i] : vanillaUnits[i];
            }

            if (pendingTestUnits) {
                pendingTestUnits = false;
                if (notva && !net.client()) spawnTestUnits();
            }
        });

        Events.run(Trigger.update, NotvaGuard::update);
    }

    /** Two of every core unit around the core of the test sector. */
    static void spawnTestUnits() {
        CoreBlock.CoreBuild core = state.rules.defaultTeam.core();
        if (core == null) return;
        for (int i = 0; i < notvaUnits.length; i++) {
            for (int k = 0; k < 2; k++) {
                notvaUnits[i].spawn(state.rules.defaultTeam, core.x + (i * 2 + k - 2.5f) * 20f, core.y - 60f);
            }
        }
    }

    static boolean isNotva() {
        return state.isGame() && state.rules.sector != null && state.rules.sector.planet == NotvaPlanets.notva;
    }

    /** Distance (in tiles) from the core to the dark map edge in the direction of the unit. */
    static float edgeDistance(float cx, float cy, float dx, float dy) {
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        if (len < 0.001f) return maxTiles * 2f;
        dx /= len;
        dy /= len;
        for (float d = 0f; d < maxTiles * 2f; d += 4f) {
            int tx = (int) (cx + dx * d), ty = (int) (cy + dy * d);
            if (!world.tiles.in(tx, ty) || world.getDarkness(tx, ty) > 0.5f) return d;
        }
        return maxTiles * 2f;
    }

    /** True if the player went farther than half of the way from the core to the dark map edge. */
    static boolean tooFar(Player p) {
        Unit u = p.unit();
        if (u == null || u.dead() || p.dead()) return false;
        CoreBlock.CoreBuild core = p.closestCore();
        if (core == null) return false;
        float cx = core.tile.x, cy = core.tile.y;
        float dx = u.x / tilesize - cx, dy = u.y / tilesize - cy;
        float dist = (float) Math.sqrt(dx * dx + dy * dy);
        return dist > edgeDistance(cx, cy, dx, dy) * zoneShare;
    }

    static void update() {
        if (!isNotva() || state.isPaused()) return;
        float dt = Time.delta / 60f;

        // The server (or singleplayer host) decides who gets annihilated.
        if (!net.client()) {
            for (Player p : Groups.player) {
                if (tooFar(p)) {
                    float t = timers.get(p, 0f) + dt;
                    if (t >= graceSeconds) {
                        Unit u = p.unit();
                        Call.effect(Fx.massiveExplosion, u.x, u.y, 0f, Color.white);
                        u.kill();
                        t = 0f;
                    }
                    timers.put(p, t);
                } else {
                    timers.remove(p, 0f);
                }
            }
        }

        // Every screen shows the warning to its own player.
        if (!headless && player != null) {
            if (tooFar(player)) {
                float left = graceSeconds;
                if (!net.client()) left = graceSeconds - timers.get(player, 0f);
                else {
                    // Clients count on their own just for the display.
                    float t = clientTimer + dt;
                    clientTimer = t;
                    left = graceSeconds - t;
                }
                announceTimer -= dt;
                if (announceTimer <= 0f) {
                    announceTimer = 1f;
                    ui.announce(Core.bundle.get("notva.warning.farFromBase") + "\n[scarlet]"
                        + Core.bundle.format("notva.warning.annihilation", Math.max(1, (int) Math.ceil(left))), 1.3f);
                }
            } else {
                clientTimer = 0f;
                announceTimer = 0f;
            }
        }
    }

    static float 
    clientTimer;
}
