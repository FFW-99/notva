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

    /** From this distance to the core (in tiles) and farther the warning and the countdown start. */
    public static final float maxTiles = 200f;

    static final ObjectFloatMap<Player> timers = new ObjectFloatMap<>();
    static float announceTimer;
    static UnitType[] vanillaUnits;
    static CoreBlock[] cores;

    public static void init() {
        cores = new CoreBlock[]{(CoreBlock) Blocks.coreShard, (CoreBlock) Blocks.coreFoundation, (CoreBlock) Blocks.coreNucleus};
        vanillaUnits = new UnitType[cores.length];
        for (int i = 0; i < cores.length; i++) vanillaUnits[i] = cores[i].unitType;

        Events.on(WorldLoadEvent.class, e -> {
            timers.clear();
            boolean notva = isNotva();
            for (int i = 0; i < cores.length; i++) {
                cores[i].unitType = notva ? NotvaUnits.laserDrone : vanillaUnits[i];
            }
        });

        Events.run(Trigger.update, NotvaGuard::update);
    }

    static boolean isNotva() {
        return state.isGame() && state.rules.sector != null && state.rules.sector.planet == NotvaPlanets.notva;
    }

    /** Allowed distance from the core, in tiles. */
    static float maxDistance() {
        return maxTiles;
    }

    static boolean tooFar(Player p) {
        Unit u = p.unit();
        if (u == null || u.dead() || p.dead()) return false;
        CoreBlock.CoreBuild core = p.closestCore();
        if (core == null) return false;
        return u.dst(core) > maxDistance() * tilesize;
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
