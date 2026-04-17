package spaceinvaders.core;

import spaceinvaders.core.systems.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class StructureCollision extends Thread {

    private static final long TICK_MS = 33;

    private final GameState state;
    private final List<CollisionHandler> handlers;
    private volatile boolean running = true;

    public StructureCollision(GameState state) {
        super("StructureCollision-Thread");
        this.state = state;
        setDaemon(true);
        setPriority(Thread.NORM_PRIORITY - 1);

        List<CollisionHandler> defaults = new ArrayList<>(4);
        defaults.add(new InvaderVsShieldHandler());
        defaults.add(new EnemyBulletVsShieldHandler());
        defaults.add(new PowerUpPickupHandler());
        defaults.add(new ScoreSubmissionHandler());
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