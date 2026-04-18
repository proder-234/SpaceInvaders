package spaceinvaders.core.systems;

import spaceinvaders.core.GameState;
import spaceinvaders.entities.Bullet;
import spaceinvaders.entities.Explosion;
import spaceinvaders.entities.Shield;

import java.awt.Rectangle;
import java.util.*;

/**
 * PlayerBullet — unified owner of all player-bullet behaviour:
 *   1. Firing on SPACE-held       (ActorUpdate-Thread, update)
 *   2. Upward movement            (ActorUpdate-Thread, update)
 *   3. Bullet vs Invader          (EntityCollision-Thread, check / checkVsInvaders)
 *   4. Bullet vs Shield           (StructureCollision-Thread, shieldHandler)
 */
public final class PlayerBullet implements ActorSystem, CollisionHandler {

    private static final int  BULLET_SPEED     = 5;
    private static final long FIRE_COOLDOWN_MS = 150;

    private long lastFireTime = 0;

    private final PowerUp powerUps;

    // Per-thread scratch — thread-confined, no extra locking needed
    private final RectPool          invaderPool          = new RectPool();
    private final ArrayList<Bullet> invaderBulletScratch = new ArrayList<>(32);

    private final RectPool          shieldPool  = new RectPool();
    private final ArrayList<Bullet> shieldBSnap = new ArrayList<>(16);
    private final ArrayList<Shield> shieldSSnap = new ArrayList<>(8);

    public PlayerBullet(PowerUp powerUps) {
        this.powerUps = powerUps;
    }

    // ── 1 + 2 — ActorUpdate-Thread ────────────────────────────────────────────
    @Override
    public void update(GameState state) {
        fireIfNeeded(state);
        moveBullets(state);
    }

    private void fireIfNeeded(GameState state) {
        if (!state.isSpaceHeld()) return;
        long now = System.currentTimeMillis();
        long cooldown = state.isRapidFireActive() ? FIRE_COOLDOWN_MS / 2 : FIRE_COOLDOWN_MS;
        if (now - lastFireTime < cooldown) return;
        lastFireTime = now;
        Bullet b = new Bullet(
                state.getShooterX() + state.getShooterWidth() / 2,
                state.getPanelHeight() - state.getShooterHeight());
        List<Bullet> bullets = state.getBullets();
        synchronized (bullets) { bullets.add(b); }
    }

    private void moveBullets(GameState state) {
        List<Bullet> bullets = state.getBullets();
        synchronized (bullets) {
            if (bullets.isEmpty()) return;
            Iterator<Bullet> it = bullets.iterator();
            while (it.hasNext()) {
                Bullet b = it.next();
                int newY = b.getY() - BULLET_SPEED;
                if (newY < 0) it.remove();
                else b.setY(newY);
            }
        }
    }

    // ── 3 — EntityCollision-Thread ────────────────────────────────────────────
    @Override
    public void check(GameState state) { checkVsInvaders(state); }

    public void checkVsInvaders(GameState state) {
        List<Bullet>  bullets  = state.getBullets();
        List<spaceinvaders.entities.Invader> invaders = state.getInvaders();
        if (invaders.isEmpty()) return;

        synchronized (bullets) {
            if (bullets.isEmpty()) return;
            invaderBulletScratch.clear();
            invaderBulletScratch.addAll(bullets);
        }

        Set<Bullet>  bulletsToRemove  = null;
        Set<spaceinvaders.entities.Invader> invadersToRemove = null;

        for (int i = 0, n = invaderBulletScratch.size(); i < n; i++) {
            Bullet b = invaderBulletScratch.get(i);
            if (bulletsToRemove != null && bulletsToRemove.contains(b)) continue;

            Rectangle bRect = invaderPool.a(b.getX() - 5, b.getY(), 10, 10);

            for (spaceinvaders.entities.Invader inv : invaders) {
                if (invadersToRemove != null && invadersToRemove.contains(inv)) continue;
                int sz = inv.getSize();
                Rectangle iRect = invaderPool.b(inv.getX(), inv.getY(), sz, sz);
                if (bRect.intersects(iRect)) {
                    int cx = inv.getX() + sz / 2;
                    int cy = inv.getY() + sz / 2;
                    state.getExplosions().add(new Explosion(cx, cy, inv.getType().getColor()));
                    state.addScore(inv.getType().getPoints());
                    powerUps.maybeDrop(state, cx, cy);
                    if (bulletsToRemove  == null) bulletsToRemove  = newIdentitySet();
                    if (invadersToRemove == null) invadersToRemove = newIdentitySet();
                    bulletsToRemove.add(b);
                    invadersToRemove.add(inv);
                    break;
                }
            }
        }

        if (bulletsToRemove  != null) { synchronized (bullets) { bullets.removeAll(bulletsToRemove); } }
        if (invadersToRemove != null) { invaders.removeAll(invadersToRemove); }
    }

    // ── 4 — StructureCollision-Thread ─────────────────────────────────────────
    public void checkVsShields(GameState state) {
        List<Bullet> bullets = state.getBullets();
        List<Shield> shields = state.getShields();

        synchronized (bullets) {
            if (bullets.isEmpty()) return;
            shieldBSnap.clear(); shieldBSnap.addAll(bullets);
        }
        synchronized (shields) {
            if (shields.isEmpty()) return;
            shieldSSnap.clear(); shieldSSnap.addAll(shields);
        }

        ArrayList<Bullet> toRemove = null;
        for (int i = 0, n = shieldBSnap.size(); i < n; i++) {
            Bullet b = shieldBSnap.get(i);
            Rectangle br = shieldPool.a(b.getX() - 5, b.getY(), 10, 10);
            for (int j = 0, m = shieldSSnap.size(); j < m; j++) {
                Shield s = shieldSSnap.get(j);
                Rectangle sr = shieldPool.b(s.getX(), s.getY(), s.getWidth(), s.getHeight());
                if (br.intersects(sr)) {
                    if (toRemove == null) toRemove = new ArrayList<>(2);
                    toRemove.add(b);
                    break;
                }
            }
        }
        if (toRemove != null) { synchronized (bullets) { bullets.removeAll(toRemove); } }
    }

    public CollisionHandler shieldHandler() { return this::checkVsShields; }

    private static <T> Set<T> newIdentitySet() {
        return Collections.newSetFromMap(new IdentityHashMap<>(8));
    }
}
