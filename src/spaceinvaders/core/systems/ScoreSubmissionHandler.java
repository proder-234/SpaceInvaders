package spaceinvaders.core.systems;

import spaceinvaders.core.GameState;

public final class ScoreSubmissionHandler implements CollisionHandler {
    @Override
    public void check(GameState state) {
        if (!state.isAlive() && !state.isScoreSubmitted()) {
            state.submitFinalScore();
        }
    }
}