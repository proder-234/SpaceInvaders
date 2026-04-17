package spaceinvaders.core;

import spaceinvaders.core.systems.*;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

/**
 * ActorUpdate-Thread — adaptive tick rate, target ≤ 100% CPU at all times.
 *
 * Optimizations:
 *   1. ADAPTIVE TICK RATE — backs off to 10 Hz when idle (paused/dead/title).
 *   2. CACHED STATE FLAGS PER TICK — reads volatile flags once per tick.
 *   3. SYSTEMS CACHED AS ARRAY — faster hot-loop than List.
 *   4. OVERRUN PROTECTION — no busy catch-up on slow ticks.
 *   5. THREAD PRIORITY LOWERED — NORM_PRIORITY - 1.
 *   6. DUAL SPAWN SYSTEM — WaveSpawnSystem (waves on) or VerticalSpawnSystem
 *      (waves off / Classic mode), chosen per-tick via wavesEnabled flag.
 */
public class ActorUpdate extends Thread {

    private static final long ACTIVE_INTERVAL_MS = 20;  // 50 Hz
    private static final long IDLE_INTERVAL_MS   = 100; // 10 Hz

    private final GameState         state;
    private final ActorSystem[]     systems;
    private final WaveSpawnSystem   waveSpawn;
    private final VerticalSpawnSystem verticalSpawn;

    private volatile boolean running = true;

    public ActorUpdate(GameState state) {
        super("ActorUpdate-Thread");
        this.state = state;
        setDaemon(true);
        setPriority(Thread.NORM_PRIORITY - 1);

        PlayerBullet  playerBullets = state.getPlayerBulletSystem();
        InvaderBullet invaderBullet = state.getInvaderBulletSystem();
        EnemyBullet   enemyBullet  = state.getEnemyBulletSystem();
        PowerUp       powerUps     = state.getPowerUpSystem();

        this.systems = new ActorSystem[] {
            new ShooterMovementSystem(),
            invaderBullet,  // fleet movement (march or vertical fall)
            playerBullets,  // fire + move
            enemyBullet,    // fire + move
            powerUps        // falling
        };
        this.waveSpawn     = new WaveSpawnSystem();
        this.verticalSpawn = new VerticalSpawnSystem();
    }

    @Override
    public void run() {
        long lastUpdate = System.currentTimeMillis();

        while (running) {
            final boolean inTitle = state.isInTitleScreen();
            final boolean alive   = state.isAlive();
            final boolean paused  = state.isPaused();
            final boolean active  = !inTitle && alive && !paused;

            final long interval = active ? ACTIVE_INTERVAL_MS : IDLE_INTERVAL_MS;
            final long now      = System.currentTimeMillis();
            final long elapsed  = now - lastUpdate;

            if (elapsed < interval) {
                LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(interval - elapsed));
                if (Thread.interrupted()) break;
                continue;
            }

            if (active) tick();

            if (elapsed > interval * 2) lastUpdate = now;
            else                        lastUpdate += interval;
        }
    }

    private void tick() {
        final ActorSystem[] s = systems;
        for (int i = 0, n = s.length; i < n; i++) {
            s[i].update(state);
        }
        // Spawn system selection driven by the wavesEnabled flag:
        //   WAVES ON  → grid fleet, spawn only when fleet is empty.
        //   WAVES OFF → Classic mode, random single-invader vertical spawns every tick.
        if (state.isWavesEnabled()) {
            if (state.getInvaders().isEmpty()) {
                waveSpawn.update(state);
            }
        } else {
            verticalSpawn.update(state);
        }
    }

    public void stopThread() { running = false; }
}
