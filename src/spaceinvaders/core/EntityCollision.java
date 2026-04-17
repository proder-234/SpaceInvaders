package spaceinvaders.core;

import spaceinvaders.core.systems.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * EntityCollision-Thread — ~60 Hz.
 *
 * SRP: high-frequency collisions only (bullets vs invaders, enemy bullets vs
 * shooter, invader vs shooter). Structural collisions (shields, power-ups,
 * score) run on {@link StructureCollision} at 30 Hz.
 */
public class EntityCollision extends Thread {

    private static final long TICK_MS = 16; // ~60 Hz

    private final GameState state;
    private final List<CollisionHandler> handlers;
    private volatile boolean running = true;

    public EntityCollision(GameState state) {
        super("EntityCollision-Thread");
        this.state = state;
        setDaemon(true);
        setPriority(Thread.NORM_PRIORITY);

        List<CollisionHandler> defaults = new ArrayList<>(3);
        defaults.add(state.getPlayerBulletSystem());        // player bullet vs invader
        defaults.add(state.getEnemyBulletSystem());         // enemy bullet vs shooter
        defaults.add(state.getInvaderBulletSystem());       // invader vs shooter
        this.handlers = Collections.unmodifiableList(defaults);
    }

    @Override
    public void run() {
        long lastTick = System.currentTimeMillis();
        while (running) {
            long now = System.currentTimeMillis();
            long elapsed = now - lastTick;
            if (elapsed >= TICK_MS) {
                if (state.isAlive() && !state.isPaused() && !state.isInTitleScreen()) {
                    state.rwLock.readLock().lock();
                    try {
                        for (int i = 0, n = handlers.size(); i < n; i++) {
                            handlers.get(i).check(state);
                        }
                    } finally {
                        state.rwLock.readLock().unlock();
                    }
                }
                lastTick = now;
            } else {
                try { Thread.sleep(TICK_MS - elapsed); }
                catch (InterruptedException e) { break; }
            }
        }
    }

    public void stopThread() { running = false; }
}
