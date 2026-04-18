package spaceinvaders.core;

import spaceinvaders.entities.Shield;

import java.util.Comparator;
import java.util.List;


public class UIEvent extends Thread {

    private static final int SHIELD_COUNT  = 4;
    private static final int SHIELD_WIDTH  = 60;
    private static final int SHIELD_HEIGHT = 20;

    private final GameState state;
    private volatile boolean running = true;
    private int lastShieldLayoutWidth = -1;

    public UIEvent(GameState state) {
        super("UIEvent-Thread");
        this.state = state;
        setDaemon(true);
        setPriority(Thread.MIN_PRIORITY + 1);
    }

    @Override
    public void run() {
        while (running) {
            advanceExplosions();
            handleScreenShake();
            handleWaveAnnouncement();
            relayoutShieldsIfNeeded();
            try { Thread.sleep(30); } catch (InterruptedException e) { break; }
        }
    }

    private void advanceExplosions() {
        state.getExplosions().removeIf(ex -> {
            ex.advance();
            return ex.isFinished();
        });
    }

    private void handleScreenShake() {
        if (state.isScreenShakeEnabled() && state.isScreenShaking()) {
            if (System.currentTimeMillis() > state.getScreenShakeEndTime()) {
                state.stopScreenShake();
            }
        }
    }

    private void handleWaveAnnouncement() {
        long start = state.getWaveAnnouncementStartTime();
        if (start > 0 && System.currentTimeMillis() - start > 2000) {
            state.clearWaveAnnouncement();
        }
    }

    private void relayoutShieldsIfNeeded() {
        int currentWidth = state.getPanelWidth();
        if (currentWidth == lastShieldLayoutWidth) return;

        List<Shield> shields = state.getShields();
        synchronized (shields) {
            if (!shields.isEmpty()) {
                int shieldY = state.getPanelHeight() - state.getShooterHeight() - 100;
                shields.sort(Comparator.comparingInt(Shield::getX));
                int[] order = {0, 3, 1, 2};
                for (int i = 0; i < shields.size(); i++) {
                    shields.get(i).setX(getShieldSlotX(order[i % SHIELD_COUNT], currentWidth));
                    shields.get(i).setY(shieldY);
                }
            }
        }
        lastShieldLayoutWidth = currentWidth;
    }

    private int getShieldSlotX(int slot, int panelWidth) {
        return (panelWidth / (SHIELD_COUNT + 1)) * (slot + 1) - SHIELD_WIDTH / 2;
    }

    public void stopThread() { running = false; }
}
