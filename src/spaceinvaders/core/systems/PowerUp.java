package spaceinvaders.core.systems;

import spaceinvaders.core.GameState;
import spaceinvaders.entities.Shield;

import java.awt.Rectangle;
import java.util.List;

/**
 * PowerUp — unified owner of every behaviour involving power-up items.
 *
 * Concerns consolidated here (all previously touching {@code state.getPowerUps()}):
 *
 *   1. Drop policy — decides whether a destroyed invader drops a power-up and
 *      which type, then adds it to the live list.
 *      Entry point: {@link #maybeDrop(GameState, int, int)} — called by
 *      {@link PlayerBullet#checkVsInvaders} on EntityCollision-Thread.
 *
 *   2. Falling movement — advances each power-up's Y position and prunes
 *      items that have left the screen.
 *      Entry point: {@link #update(GameState)} — ActorUpdate-Thread (~50 Hz).
 *
 *   3. Pickup detection — detects the shooter walking over a power-up and
 *      applies its effect (rapid fire, extra life, shield repair).
 *      Entry point: {@link #check(GameState)} — StructureCollision-Thread (~30 Hz).
 *
 * OCP: new power-up types are added in {@link spaceinvaders.entities.PowerUp.PowerUpType}
 * and handled inside {@link #applyEffect}; new pickup rules (e.g. area pickup, magnet
 * effect) can be added as new methods with a new adapter accessor — none of this
 * requires modifying the thread classes.
 *
 * Threading notes:
 *   {@link #maybeDrop} is called from EntityCollision-Thread; {@link #update} from
 *   ActorUpdate-Thread; {@link #check} from StructureCollision-Thread. The underlying
 *   power-up list is a {@code CopyOnWriteArrayList}, so reads are always safe and
 *   {@code removeIf} is atomic per-element without extra locking.
 *   The pickup RectPool is used only on StructureCollision-Thread — thread-confined,
 *   no synchronization needed.
 */
public final class PowerUp implements ActorSystem, CollisionHandler {

    private static final spaceinvaders.entities.PowerUp.PowerUpType[] ALL_TYPES =
            spaceinvaders.entities.PowerUp.PowerUpType.values();

    // StructureCollision-Thread scratch — thread-confined
    private final RectPool pickupPool = new RectPool();

    // =========================================================================
    // 1 — Drop policy
    //     Called from EntityCollision-Thread inside PlayerBullet.checkVsInvaders
    // =========================================================================

    /**
     * Possibly spawns a power-up at {@code (x, y)} after an invader is destroyed.
     * Returns {@code true} if a power-up was added. Short-circuits immediately when
     * drops are disabled so the hot collision path stays cheap.
     */
    public boolean maybeDrop(GameState state, int x, int y) {
        if (!state.isPowerUpDropsEnabled()) return false;
        if (state.getRandom().nextInt(100) >= state.getDifficulty().getPowerUpChance()) return false;

        // Count enabled types without allocating a list.
        int enabledCount = 0;
        for (spaceinvaders.entities.PowerUp.PowerUpType t : ALL_TYPES) {
            if (state.isPowerUpTypeEnabled(t)) enabledCount++;
        }
        if (enabledCount == 0) return false;

        // Pick the Nth enabled type.
        int pick = state.getRandom().nextInt(enabledCount);
        for (spaceinvaders.entities.PowerUp.PowerUpType t : ALL_TYPES) {
            if (!state.isPowerUpTypeEnabled(t)) continue;
            if (pick == 0) {
                state.getPowerUps().add(new spaceinvaders.entities.PowerUp(x, y, t));
                return true;
            }
            pick--;
        }
        return false;
    }

    // =========================================================================
    // 2 — ActorSystem: falling movement
    //     Called from ActorUpdate-Thread (~50 Hz)
    // =========================================================================

    /** Advances each power-up downward by its fall speed; removes off-screen ones. */
    @Override
    public void update(GameState state) {
        if (state.getPowerUps().isEmpty()) return;
        int panelH = state.getPanelHeight();
        state.getPowerUps().removeIf(p -> {
            p.fall();
            return p.getY() > panelH;
        });
    }

    // =========================================================================
    // 3 — CollisionHandler (default): pickup detection
    //     Called from StructureCollision-Thread (~30 Hz)
    // =========================================================================

    /** Detects the shooter overlapping a power-up and applies its effect. */
    @Override
    public void check(GameState state) {
        if (state.getPowerUps().isEmpty()) return;

        Rectangle shooterRect = pickupPool.a(
                state.getShooterX(),
                state.getPanelHeight() - state.getShooterHeight(),
                state.getShooterWidth(),
                state.getShooterHeight());

        state.getPowerUps().removeIf(pu -> {
            int sz = pu.getSize();
            Rectangle pr = pickupPool.b(pu.getX() - sz / 2, pu.getY() - sz / 2, sz, sz);
            if (shooterRect.intersects(pr)) {
                applyEffect(state, pu.getType());
                return true;
            }
            return false;
        });
    }

    /**
     * Applies the collected power-up's effect to the game state.
     *
     * OCP: to add a new power-up type, add the enum value in
     * {@link spaceinvaders.entities.PowerUp.PowerUpType} and a new case
     * here — no other class needs to change.
     */
    private void applyEffect(GameState state, spaceinvaders.entities.PowerUp.PowerUpType type) {
        switch (type) {
            case RAPID_FIRE:
                state.activateRapidFire(5000);
                break;
            case EXTRA_LIFE:
                state.addLife();
                break;
            case SHIELD_REPAIR:
                List<Shield> shields = state.getShields();
                synchronized (shields) {
                    for (Shield s : shields) s.repair();
                }
                break;
        }
    }
}
