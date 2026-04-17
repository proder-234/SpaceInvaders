package spaceinvaders.core;

/**
 * GameCalculator — thread lifecycle façade.
 *
 * Owns four dedicated threads:
 *   ActorUpdate-Thread          — position updates, firing, wave/vertical spawn  (50 Hz)
 *   EntityCollision-Thread      — bullets vs invaders / shooter                  (60 Hz)
 *   StructureCollision-Thread   — shields, power-ups, score submission            (30 Hz)
 *   UIEvent-Thread              — explosions, screen shake, banners               (33 Hz)
 *
 * SRP: this class only owns thread lifecycle (start / stop / liveness).
 * OCP: registering new systems happens inside each thread's constructor.
 */
public class GameCalculator {

    private final ActorUpdate        actorThread;
    private final EntityCollision    entityCollisionThread;
    private final StructureCollision structureCollisionThread;
    private final UIEvent            uiEventThread;

    public GameCalculator(GameState state) {
        actorThread              = new ActorUpdate(state);
        entityCollisionThread    = new EntityCollision(state);
        structureCollisionThread = new StructureCollision(state);
        uiEventThread            = new UIEvent(state);
    }

    public void start() {
        actorThread.start();
        entityCollisionThread.start();
        structureCollisionThread.start();
        uiEventThread.start();
    }

    public void stopThread() {
        actorThread.stopThread();
        entityCollisionThread.stopThread();
        structureCollisionThread.stopThread();
        uiEventThread.stopThread();
    }

    public boolean isAlive() {
        return actorThread.isAlive()
            || entityCollisionThread.isAlive()
            || structureCollisionThread.isAlive()
            || uiEventThread.isAlive();
    }
}
