package spaceinvaders.core;

import java.awt.event.KeyEvent;

/**
 * ListenerActions handles all keyboard input events on AWT-EventQueue-0.
 *
 * Keyboard flow:
 *   Title screen:
 *     C        → pick Classic, start immediately
 *     Enter    → pick Clusters, go to difficulty screen
 *   Difficulty screen (Clusters only):
 *     Left/Right → cycle difficulty
 *     Enter      → start
 *     Esc / B    → back to title
 *   About screen:
 *     Esc / B    → back to difficulty
 *   Playing:
 *     Left/Right → move shooter; Space → fire; P / Esc → pause
 *   Paused / Game Over:
 *     R → restart; Q → quit to title
 */
public class ListenerActions {

    private static boolean isLetter(KeyEvent e, int vkLetter) {
        if (e.getKeyCode() == vkLetter) return true;
        char c = e.getKeyChar();
        if (c == KeyEvent.CHAR_UNDEFINED) return false;
        char expected = (char) ('a' + (vkLetter - KeyEvent.VK_A));
        return Character.toLowerCase(c) == expected;
    }

    public void keyPressed(KeyEvent e, GameState state) {
        int key = e.getKeyCode();

        // 1. Title screen — mode picker
        if (state.isInTitleScreen()) {
            if (isLetter(e, KeyEvent.VK_C)) {
                state.setMode(GameState.GameMode.CLASSIC);
                state.startGame();
            } else if (key == KeyEvent.VK_ENTER) {
                state.setMode(GameState.GameMode.CLUSTERS);
                state.gotoDifficultyScreen();
            }
            return;
        }

        // 2. Difficulty screen
        if (state.isInDifficultyScreen()) {
            if (key == KeyEvent.VK_LEFT)       state.cycleDifficultyDown();
            else if (key == KeyEvent.VK_RIGHT) state.cycleDifficultyUp();
            else if (key == KeyEvent.VK_ENTER) state.startGame();
            else if (isLetter(e, KeyEvent.VK_H)) state.gotoAboutScreen();
            else if (key == KeyEvent.VK_ESCAPE || isLetter(e, KeyEvent.VK_B)) state.reset();
            return;
        }

        // 2b. About / How-to-Play screen
        if (state.isInAboutScreen()) {
            if (key == KeyEvent.VK_ESCAPE || isLetter(e, KeyEvent.VK_B))
                state.gotoDifficultyScreen();
            return;
        }

        // 3. Pause toggle
        if (key == KeyEvent.VK_P || key == KeyEvent.VK_ESCAPE) {
            if (state.isAlive()) state.togglePause();
            return;
        }

        // 4. Paused / dead shortcuts
        if (!state.isAlive() || state.isPaused()) {
            if (isLetter(e, KeyEvent.VK_R)) { state.restartGame(); return; }
            if (isLetter(e, KeyEvent.VK_Q)) { state.reset(); return; }
            if (state.isPaused()) return;
        }

        // 5. Gameplay movement
        if (state.isAlive() && !state.isPaused()) {
            if (key == KeyEvent.VK_LEFT)  state.setMoveLeft(true);
            if (key == KeyEvent.VK_RIGHT) state.setMoveRight(true);
            if (key == KeyEvent.VK_SPACE) state.setSpaceHeld(true);
        }
    }

    public void keyReleased(KeyEvent e, GameState state) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_LEFT)  state.setMoveLeft(false);
        if (key == KeyEvent.VK_RIGHT) state.setMoveRight(false);
        if (key == KeyEvent.VK_SPACE) state.setSpaceHeld(false);
    }
}
