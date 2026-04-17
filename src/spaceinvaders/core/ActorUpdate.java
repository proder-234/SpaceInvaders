package spaceinvaders.core;

import spaceinvaders.core.systems.*;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

public class ActorUpdate extends Thread {

    private static final long ACTIVE_INTERVAL_MS = 20;
    private static final long IDLE_INTERVAL_MS   = 100;

    private final GameState       state;
    private final ActorSystem[]   systems;
    private final WaveSpawnSystem waveSpawn;
    private final VerticalSpawnSystem verticalSpawn;

    private volatile boolean running = true;

    public ActorUpdate(GameState state) {
        super("ActorUpdate-Thread");
        this.state = state;
        setDaemon(true);
        setPriority(Thread.NORM_PRIORITY - 1);

        this.systems = new ActorSystem[] {
            new ShooterMovementSystem(),
            new InvaderMovementSystem(),
            new EnemyBulletMovementSystem(),
            new EnemyFireSystem(),
            new PowerUpFallSystem()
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
        for (int i = 0, n = s.length; i < n; i++) s[i].update(state);
        if (state.isWavesEnabled()) {
            if (state.getInvaders().isEmpty()) waveSpawn.update(state);
        } else {
            verticalSpawn.update(state);
        }
    }

    public void stopThread() { running = false; }
}