package spaceinvaders.core.systems;

import spaceinvaders.core.GameState;
import spaceinvaders.entities.Shield;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

/**
 * Invader — unified owner of every behaviour involving the invader fleet.
 *
 * Concerns consolidated here (all previously touching {@code state.getInvaders()}):
 *
 *   1. Fleet movement — dual-mode: grid march (Clusters) or straight-down fall (Classic).
 *      Entry point: {@link #update(GameState)}  — ActorUpdate-Thread (~50 Hz).
 *
 *   2. Invader vs Shooter collision — removes invaders that touch the shooter.
 *      Entry point: {@link #check(GameState)}   — EntityCollision-Thread (~60 Hz).
 *
 *   3. Invader vs Shield collision — instantly destroys any shield an invader overlaps.
 *      Entry point: {@link #shieldHandler()}    — StructureCollision-Thread (~30 Hz),
 *      exposed as a standalone {@link CollisionHandler} adapter so the thread can
 *      register it independently of the vs-shooter pass.
 *
 * OCP: the three entry points are registered with three separate schedulers from
 * outside this class (ActorUpdate, EntityCollision, StructureCollision). Adding a
 * new invader-related rule means either adding a new method here with its own adapter,
 * or creating a brand-new {@link CollisionHandler} / {@link ActorSystem} — neither
 * path requires modifying the thread classes themselves.
 *
 * Note: {@code spaceinvaders.entities.Invader} (the data entity) is referenced
 * fully-qualified throughout to avoid a name clash with this system class.
 *
 * Threading notes:
 *   Each entry point is called from exactly one thread, so the per-entry-point
 *   {@link RectPool} scratch fields are effectively thread-confined and need no
 *   additional synchronization beyond the existing Invaderonized} blocks
 *   on the shared shields list.
 */
public final class Invader implements ActorSystem, CollisionHandler {

    // ── Movement tunables ─────────────────────────────────────────────────────
    /** Pixels the fleet drops vertically each time it hits a wall (Clusters). */
    private static final int DROP_STEP     = 20;
    /** Base vertical fall speed per tick in Classic mode (waves off). */
    private static final int VERTICAL_FALL = 2;

    // ── Per-thread scratch — thread-confined, no extra locking needed ─────────
    private final RectPool shooterPool = new RectPool(); // EntityCollision-Thread
    private final RectPool shieldPool  = new RectPool(); // StructureCollision-Thread

    // =========================================================================
    // 1 — ActorSystem: fleet movement
    //     Called from ActorUpdate-Thread (~50 Hz)
    // =========================================================================

    @Override
    public void update(GameState state) {
        List<spaceinvaders.entities.Invader> current = state.getInvaders();
        if (current.isEmpty()) return;
        if (state.isWavesEnabled()) updateFleetMarch(state, current);
        else                        updateVerticalFall(state, current);
    }

    /**
     * Clusters / waves-on: the entire fleet marches horizontally in lock-step.
     * When any invader touches a side wall, the whole fleet flips direction and
     * drops by {@link #DROP_STEP} pixels. Invaders that cross the bottom of the
     * panel cost the player a life and are removed.
     */
    private void updateFleetMarch(GameState state, List<spaceinvaders.entities.Invader> current) {
        final int dir    = state.getInvaderDirection();
        final int hSpeed = (int) Math.max(1,
                (1 + state.getWave() / 2.0) * state.getDifficulty().getInvaderSpeedMult());
        final int panelW = state.getPanelWidth();
        final int panelH = state.getPanelHeight();

        // Pass 1: edge detection — cheap, short-circuits on first hit.
        boolean shouldReverse = false;
        for (spaceinvaders.entities.Invader inv : current) {
            int nextX = inv.getX() + hSpeed * dir;
            if (nextX <= 0 || nextX + inv.getSize() >= panelW) {
                shouldReverse = true;
                break;
            }
        }

        // Pass 2: move + bottom-prune in a single traversal.
        List<spaceinvaders.entities.Invader> toRemove = null;
        if (shouldReverse) {
            state.flipInvaderDirection();
            for (spaceinvaders.entities.Invader inv : current) {
                inv.setY(inv.getY() + DROP_STEP);
                if (inv.getY() + inv.getSize() > panelH) {
                    if (toRemove == null) toRemove = new ArrayList<>(2);
                    toRemove.add(inv);
                    state.loseLife();
                }
            }
        } else {
            int dx = hSpeed * dir;
            for (spaceinvaders.entities.Invader inv : current) {
                inv.setX(inv.getX() + dx);
                if (inv.getY() + inv.getSize() > panelH) {
                    if (toRemove == null) toRemove = new ArrayList<>(2);
                    toRemove.add(inv);
                    state.loseLife();
                }
            }
        }
        if (toRemove != null) state.getInvaders().removeAll(toRemove);
    }

    /**
     * Classic / waves-off: each invader falls straight down independently at a
     * fixed vertical speed scaled by difficulty. No horizontal motion, no fleet
     * direction, no edge detection — matches the original project's behaviour.
     */
    private void updateVerticalFall(GameState state, List<spaceinvaders.entities.Invader> current) {
        final int vSpeed = (int) Math.max(1,
                VERTICAL_FALL * state.getDifficulty().getInvaderSpeedMult());
        final int panelH = state.getPanelHeight();

        List<spaceinvaders.entities.Invader> toRemove = null;
        for (spaceinvaders.entities.Invader inv : current) {
            inv.setY(inv.getY() + vSpeed);
            if (inv.getY() + inv.getSize() > panelH) {
                if (toRemove == null) toRemove = new ArrayList<>(2);
                toRemove.add(inv);
                state.loseLife();
            }
        }
        if (toRemove != null) state.getInvaders().removeAll(toRemove);
    }

    // =========================================================================
    // 2 — CollisionHandler (default): invader vs shooter
    //     Called from EntityCollision-Thread (~60 Hz)
    // =========================================================================

    /**
     * Default {@link CollisionHandler} entry point — wires up the vs-shooter pass.
     * The vs-shield pass is exposed separately via {@link #shieldHandler()} so it
     * can be registered on a different thread at a different rate.
     */
    @Override
    public void check(GameState state) {
        checkVsShooter(state);
    }

    /** Removes any invader that physically overlaps the shooter's bounding box. */
    private void checkVsShooter(GameState state) {
        if (state.getInvaders().isEmpty()) return;

        Rectangle shooterRect = shooterPool.a(
                state.getShooterX(),
                state.getPanelHeight() - state.getShooterHeight(),
                state.getShooterWidth(),
                state.getShooterHeight());

        ArrayList<spaceinvaders.entities.Invader> toRemove = null;
        for (spaceinvaders.entities.Invader inv : state.getInvaders()) {
            int sz = inv.getSize();
            Rectangle ir = shooterPool.b(inv.getX(), inv.getY(), sz, sz);
            if (shooterRect.intersects(ir)) {
                if (toRemove == null) toRemove = new ArrayList<>(2);
                toRemove.add(inv);
            }
        }
        if (toRemove != null) state.getInvaders().removeAll(toRemove);
    }

    // =========================================================================
    // 3 — CollisionHandler (via adapter): invader vs shield
    //     Called from StructureCollision-Thread (~30 Hz) via shieldHandler()
    // =========================================================================

    /** Destroys any shield that an invader is overlapping. */
    private void checkVsShields(GameState state) {
        List<Shield> shields = state.getShields();
        List<spaceinvaders.entities.Invader> invaders = state.getInvaders();
        if (invaders.isEmpty()) return;

        ArrayList<Shield> toRemove = null;
        synchronized (shields) {
            if (shields.isEmpty()) return;
            for (int i = 0, n = shields.size(); i < n; i++) {
                Shield s = shields.get(i);
                Rectangle sr = shieldPool.a(s.getX(), s.getY(), s.getWidth(), s.getHeight());
                for (spaceinvaders.entities.Invader inv : invaders) {
                    int sz = inv.getSize();
                    Rectangle ir = shieldPool.b(inv.getX(), inv.getY(), sz, sz);
                    if (sr.intersects(ir)) {
                        if (toRemove == null) toRemove = new ArrayList<>(2);
                        toRemove.add(s);
                        break;
                    }
                }
            }
            if (toRemove != null) shields.removeAll(toRemove);
        }
    }

    /**
     * OCP adapter: exposes {@link #checkVsShields(GameState)} as a standalone
     * {@link CollisionHandler} so StructureCollision-Thread can register it
     * independently of the vs-shooter pass on EntityCollision-Thread.
     * Adding a new invader collision rule follows the same pattern — a new method
     * here plus a new adapter — without touching either thread class.
     */
    public CollisionHandler shieldHandler() {
        return this::checkVsShields;
    }
}
