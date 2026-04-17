package spaceinvaders.core.systems;

import spaceinvaders.core.GameState;
import spaceinvaders.entities.Invader;
import spaceinvaders.entities.Shield;

import java.awt.Rectangle;
import java.util.*;

/**
 * EnemyBullet — unified owner of every behaviour involving enemy bullets.
 *
 * Concerns consolidated here (all previously touching {@code state.getEnemyBullets()}):
 *
 *   1. Firing — randomly spawns bullets from the invader fleet each tick.
 *      Entry point: {@link #update(GameState)}        — ActorUpdate-Thread (~50 Hz).
 *
 *   2. Movement — moves each bullet downward and prunes off-screen ones.
 *      Entry point: {@link #update(GameState)}        — ActorUpdate-Thread (~50 Hz).
 *
 *   3. Bullet vs Shooter — detects hits on the player, costs a life.
 *      Entry point: {@link #check(GameState)}         — EntityCollision-Thread (~60 Hz).
 *
 *   4. Bullet vs Shield — damages and optionally destroys shields.
 *      Entry point: {@link #shieldHandler()}          — StructureCollision-Thread (~30 Hz),
 *      exposed as a standalone {@link CollisionHandler} adapter.
 *
 * OCP: new enemy-bullet rules (e.g. bullet vs power-up, homing shots) are added
 * by introducing new methods + adapter accessors here, or as separate
 * {@link CollisionHandler} / {@link ActorSystem} implementations — neither approach
 * requires modifying the thread classes.
 *
 * Threading notes:
 *   Three threads call into this object via distinct entry points. Each entry
 *   point owns its own {@link RectPool} and snapshot list, making those fields
 *   thread-confined with no extra synchronization needed beyond the existing
 *   {@code synchronized(eb)} blocks on the shared list.
 */
public final class EnemyBullet implements ActorSystem, CollisionHandler {

    // ── Firing tunables ───────────────────────────────────────────────────────
    private static final int BASE_ENEMY_FIRE_CHANCE  = 1;
    private static final int BASE_ENEMY_BULLET_SPEED = 3;

    // ── Per-thread scratch — each field touched by exactly one thread ─────────
    // ActorUpdate-Thread: none needed (direct list mutation under synchronized)

    // EntityCollision-Thread (vs shooter)
    private final RectPool shooterPool = new RectPool();
    private final ArrayList<spaceinvaders.entities.EnemyBullet> shooterSnap = new ArrayList<>(16);

    // StructureCollision-Thread (vs shield)
    private final RectPool shieldPool  = new RectPool();
    private final ArrayList<spaceinvaders.entities.EnemyBullet> shieldSnap  = new ArrayList<>(16);

    // =========================================================================
    // 1 + 2 — ActorSystem: fire then move
    //         Called from ActorUpdate-Thread (~50 Hz)
    // =========================================================================

    @Override
    public void update(GameState state) {
        fire(state);
        move(state);
    }

    /**
     * Randomly fires bullets from the living invader fleet. Fire chance and
     * bullet speed both scale with the score-based difficulty level and the
     * selected difficulty multiplier. Short-circuits entirely when enemy fire
     * is disabled (Classic mode or Features-menu toggle).
     */
    private void fire(GameState state) {
        if (!state.isEnemyFireEnabled()) return;

        List<Invader> invaders = state.getInvaders();
        if (invaders.isEmpty()) return;

        int diff = difficultyLevel(state);
        int fireChance  = (int) ((BASE_ENEMY_FIRE_CHANCE  + (diff - 1)) * state.getDifficulty().getEnemyFireMult());
        int bulletSpeed = (int) Math.max(2,
                (BASE_ENEMY_BULLET_SPEED + (diff - 1)) * state.getDifficulty().getEnemySpeedMult());

        // Allocate the add-batch lazily — common case is zero shots per tick.
        List<spaceinvaders.entities.EnemyBullet> toAdd = null;
        for (Invader inv : invaders) {
            if (state.getRandom().nextInt(1000) < fireChance) {
                if (toAdd == null) toAdd = new ArrayList<>(2);
                toAdd.add(new spaceinvaders.entities.EnemyBullet(
                        inv.getX() + inv.getSize() / 2,
                        inv.getY() + inv.getSize(),
                        bulletSpeed));
            }
        }
        if (toAdd != null) {
            List<spaceinvaders.entities.EnemyBullet> eb = state.getEnemyBullets();
            synchronized (eb) { eb.addAll(toAdd); }
        }
    }

    /** Moves every bullet downward by its speed; removes bullets that leave the panel. */
    private void move(GameState state) {
        List<spaceinvaders.entities.EnemyBullet> eb = state.getEnemyBullets();
        synchronized (eb) {
            if (eb.isEmpty()) return;
            int panelH = state.getPanelHeight();
            Iterator<spaceinvaders.entities.EnemyBullet> it = eb.iterator();
            while (it.hasNext()) {
                spaceinvaders.entities.EnemyBullet b = it.next();
                int newY = b.getY() + b.getSpeed();
                if (newY > panelH) it.remove();
                else               b.setY(newY);
            }
        }
    }

    private static int difficultyLevel(GameState state) {
        int s = state.getScore();
        if (s >= 500) return 5;
        if (s >= 300) return 4;
        if (s >= 150) return 3;
        if (s >= 50)  return 2;
        return 1;
    }

    // =========================================================================
    // 3 — CollisionHandler (default): bullet vs shooter
    //     Called from EntityCollision-Thread (~60 Hz)
    // =========================================================================

    /**
     * Default {@link CollisionHandler} wires up the vs-shooter pass.
     * The vs-shield pass is exposed via {@link #shieldHandler()}.
     */
    @Override
    public void check(GameState state) {
        checkVsShooter(state);
    }

    /** Detects bullets hitting the shooter; costs a life and triggers screen shake. */
    private void checkVsShooter(GameState state) {
        List<spaceinvaders.entities.EnemyBullet> eb = state.getEnemyBullets();
        synchronized (eb) {
            if (eb.isEmpty()) return;
            shooterSnap.clear();
            shooterSnap.addAll(eb);
        }

        Rectangle shooterRect = shooterPool.a(
                state.getShooterX(),
                state.getPanelHeight() - state.getShooterHeight(),
                state.getShooterWidth(),
                state.getShooterHeight());

        ArrayList<spaceinvaders.entities.EnemyBullet> toRemove = null;
        for (int i = 0, n = shooterSnap.size(); i < n; i++) {
            spaceinvaders.entities.EnemyBullet b = shooterSnap.get(i);
            Rectangle br = shooterPool.b(b.getX() - 3, b.getY(), 6, 10);
            if (shooterRect.intersects(br)) {
                state.loseLife();
                state.triggerScreenShake(300);
                if (toRemove == null) toRemove = new ArrayList<>(2);
                toRemove.add(b);
            }
        }
        if (toRemove != null) { synchronized (eb) { eb.removeAll(toRemove); } }
    }

    // =========================================================================
    // 4 — CollisionHandler (via adapter): bullet vs shield
    //     Called from StructureCollision-Thread (~30 Hz) via shieldHandler()
    // =========================================================================

    /** Detects bullets striking shields; damages them and removes destroyed ones. */
    private void checkVsShields(GameState state) {
        List<spaceinvaders.entities.EnemyBullet> eb = state.getEnemyBullets();
        List<Shield> shields = state.getShields();

        synchronized (eb) {
            if (eb.isEmpty()) return;
            shieldSnap.clear();
            shieldSnap.addAll(eb);
        }

        ArrayList<spaceinvaders.entities.EnemyBullet> bulletsToRemove = null;
        Set<Shield> shieldsToRemove = null;

        synchronized (shields) {
            if (shields.isEmpty()) return;
            for (int i = 0, n = shieldSnap.size(); i < n; i++) {
                spaceinvaders.entities.EnemyBullet b = shieldSnap.get(i);
                Rectangle br = shieldPool.a(b.getX() - 3, b.getY(), 6, 10);
                for (int j = 0, m = shields.size(); j < m; j++) {
                    Shield s = shields.get(j);
                    if (shieldsToRemove != null && shieldsToRemove.contains(s)) continue;
                    Rectangle sr = shieldPool.b(s.getX(), s.getY(), s.getWidth(), s.getHeight());
                    if (br.intersects(sr)) {
                        if (bulletsToRemove == null) bulletsToRemove = new ArrayList<>(2);
                        bulletsToRemove.add(b);
                        s.hit();
                        if (s.isDestroyed()) {
                            if (shieldsToRemove == null)
                                shieldsToRemove = Collections.newSetFromMap(new IdentityHashMap<>(4));
                            shieldsToRemove.add(s);
                        }
                        break;
                    }
                }
            }
            if (shieldsToRemove != null) shields.removeAll(shieldsToRemove);
        }
        if (bulletsToRemove != null) { synchronized (eb) { eb.removeAll(bulletsToRemove); } }
    }

    /**
     * OCP adapter: exposes {@link #checkVsShields(GameState)} as a standalone
     * {@link CollisionHandler} so StructureCollision-Thread can register it
     * independently of the vs-shooter pass on EntityCollision-Thread.
     */
    public CollisionHandler shieldHandler() {
        return this::checkVsShields;
    }
}
