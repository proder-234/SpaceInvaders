package spaceinvaders.core;

import spaceinvaders.entities.Bullet;
import spaceinvaders.entities.Invader;

import java.awt.*;
import java.util.Iterator;

/**
 * GameCalculator runs on a separate thread and handles:
 * - Position updates for the shooter, invaders, and bullets
 * - Spawning of new invaders
 * - Collision detection between bullets and invaders
 * 
 * The UI rendering and event handling remain on the AWT-EventQueue-0 thread.
 */
public class GameCalculator extends Thread {
    private final SpaceInvadersUI game;
    private volatile boolean running = true;
    private static final long UPDATE_INTERVAL_MS = 20; // Same as original timer interval

    public GameCalculator(SpaceInvadersUI game) {
        this.game = game;
        setDaemon(true);
        setName("GameCalculator-Thread");
    }

    @Override
    public void run() {
        long lastUpdateTime = System.currentTimeMillis();
        
        while (running) {
            long currentTime = System.currentTimeMillis();
            long elapsed = currentTime - lastUpdateTime;
            
            if (elapsed >= UPDATE_INTERVAL_MS) {
                updateGameState();
                lastUpdateTime = currentTime;
            } else {
                // Sleep to avoid busy waiting
                try {
                    Thread.sleep(1);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    private void updateGameState() {
        updateShooterPosition();
        updateInvaderPositions();
        updateBulletPositions();
        checkCollisions();
        spawnNewInvaders();
    }

    private void updateShooterPosition() {
    synchronized (game) {
        int shooter_X_Coordinate = game.getShooter_X_Coordinate();
        int shooter_Width = game.getShooterWidth();
        
        // Get the current movement state from the GameState object
        GameState state = game.getGameState();
        
        // Move shooter left
        if (state.isMoveLeft() && shooter_X_Coordinate > 0) {
            game.setShooter_X_Coordinate(shooter_X_Coordinate - 5);
        }
        
        // Move shooter right (ensuring it stays within panel bounds)
        if (state.isMoveRight() && shooter_X_Coordinate < game.getWidth() - shooter_Width) {
            game.setShooter_X_Coordinate(shooter_X_Coordinate + 5);
        }
    }
}

    private void spawnNewInvaders() {
        synchronized (game) {
            if (game.random.nextInt(100) < 2) {
                int x = game.random.nextInt(game.getWidth());
                game.invaders.add(new Invader(x, 0, 40));
            }
        }
    }

    private void updateInvaderPositions() {
        synchronized (game) {
            Iterator<Invader> invaderIterator = game.invaders.iterator();
            while (invaderIterator.hasNext()) {
                Invader invader = invaderIterator.next();
                int y = invader.getY();
                invader.setY(y + 2);
                if (invader.getY() > game.getHeight()) {
                    invaderIterator.remove();
                }
            }
        }
    }

    private void updateBulletPositions() {
        synchronized (game) {
            Iterator<Bullet> bulletIterator = game.bullets.iterator();
            while (bulletIterator.hasNext()) {
                Bullet bullet = bulletIterator.next();
                int y = bullet.getY();
                bullet.setY(y - 5);
                if (bullet.getY() < 0) {
                    bulletIterator.remove();
                }
            }
        }
    }

    private void checkCollisions() {
        synchronized (game) {
            Iterator<Bullet> bulletIterator = game.bullets.iterator();
            while (bulletIterator.hasNext()) {
                Bullet bullet = bulletIterator.next();
                Iterator<Invader> invaderIterator = game.invaders.iterator();
                while (invaderIterator.hasNext()) {
                    Invader invader = invaderIterator.next();
                    if (new Rectangle(bullet.getX() - 5, bullet.getY(), 10, 10).intersects(
                            new Rectangle(invader.getX(), invader.getY(), invader.getSize(),
                                    invader.getSize()))) {
                        bulletIterator.remove();
                        invaderIterator.remove();
                        break;
                    }
                }
            }
        }
    }

    public void stopThread() {
        running = false;
    }
}
