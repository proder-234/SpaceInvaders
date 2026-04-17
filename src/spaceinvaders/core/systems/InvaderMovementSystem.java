package spaceinvaders.core.systems;

import spaceinvaders.core.GameState;
import spaceinvaders.entities.Invader;

import java.util.ArrayList;
import java.util.List;

/**
 * InvaderMovementSystem — dual-mode movement.
 *
 * WAVES ON  (default / Clusters): grid marches horizontally, drops on edge.
 * WAVES OFF (Classic): each invader falls straight down independently.
 */
public final class InvaderMovementSystem implements ActorSystem {

    private static final int DROP_STEP     = 20;
    private static final int VERTICAL_FALL = 2;

    @Override
    public void update(GameState state) {
        List<Invader> current = state.getInvaders();
        if (current.isEmpty()) return;
        if (state.isWavesEnabled()) updateFleetMarch(state, current);
        else                        updateVerticalFall(state, current);
    }

    private void updateFleetMarch(GameState state, List<Invader> current) {
        final int dir    = state.getInvaderDirection();
        final int hSpeed = (int) Math.max(1,
                (1 + state.getWave() / 2.0) * state.getDifficulty().getInvaderSpeedMult());
        final int panelW = state.getPanelWidth();
        final int panelH = state.getPanelHeight();

        boolean shouldReverse = false;
        for (Invader inv : current) {
            int nextX = inv.getX() + hSpeed * dir;
            if (nextX <= 0 || nextX + inv.getSize() >= panelW) { shouldReverse = true; break; }
        }

        List<Invader> toRemove = null;
        if (shouldReverse) {
            state.flipInvaderDirection();
            for (Invader inv : current) {
                inv.setY(inv.getY() + DROP_STEP);
                if (inv.getY() + inv.getSize() > panelH) {
                    if (toRemove == null) toRemove = new ArrayList<>(2);
                    toRemove.add(inv); state.loseLife();
                }
            }
        } else {
            int dx = hSpeed * dir;
            for (Invader inv : current) {
                inv.setX(inv.getX() + dx);
                if (inv.getY() + inv.getSize() > panelH) {
                    if (toRemove == null) toRemove = new ArrayList<>(2);
                    toRemove.add(inv); state.loseLife();
                }
            }
        }
        if (toRemove != null) state.getInvaders().removeAll(toRemove);
    }

    private void updateVerticalFall(GameState state, List<Invader> current) {
        final int vSpeed = (int) Math.max(1,
                VERTICAL_FALL * state.getDifficulty().getInvaderSpeedMult());
        final int panelH = state.getPanelHeight();

        List<Invader> toRemove = null;
        for (Invader inv : current) {
            inv.setY(inv.getY() + vSpeed);
            if (inv.getY() + inv.getSize() > panelH) {
                if (toRemove == null) toRemove = new ArrayList<>(2);
                toRemove.add(inv); state.loseLife();
            }
        }
        if (toRemove != null) state.getInvaders().removeAll(toRemove);
    }
}
