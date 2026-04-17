package spaceinvaders.core;

import spaceinvaders.entities.*;
import spaceinvaders.util.HighScoreManager;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class GameState {

    public final ReadWriteLock rwLock = new ReentrantReadWriteLock();
    private final Object stateLock = new Object();
    public Object getLock() { return stateLock; }

    public enum Difficulty {
        EASY("Easy", 0.5, 0.7, 0.8, 3, 20),
        NORMAL("Normal", 1.0, 1.0, 1.0, 3, 15),
        HARD("Hard", 1.8, 1.4, 1.3, 2, 10);
        private final String label;
        private final double enemyFireMult, enemySpeedMult, invaderSpeedMult;
        private final int startingLives, powerUpChance;
        Difficulty(String label, double ef, double es, double is, int lives, int pup) {
            this.label = label; enemyFireMult = ef; enemySpeedMult = es;
            invaderSpeedMult = is; startingLives = lives; powerUpChance = pup;
        }
        public String getLabel() { return label; }
        public double getEnemyFireMult() { return enemyFireMult; }
        public double getEnemySpeedMult() { return enemySpeedMult; }
        public double getInvaderSpeedMult() { return invaderSpeedMult; }
        public int getStartingLives() { return startingLives; }
        public int getPowerUpChance() { return powerUpChance; }
    }

    public enum BulletStyle {
        TRIANGLE("Triangle"), LASER("Laser"), ORB("Orb"), IMAGE("Custom Image");
        private final String label;
        BulletStyle(String l) { label = l; }
        public String getLabel() { return label; }
    }

    public enum Screen { TITLE, DIFFICULTY, PLAYING, ABOUT }

    public enum GameMode {
        CLASSIC("Classic"), CLUSTERS("Clusters");
        private final String label;
        GameMode(String l) { label = l; }
        public String getLabel() { return label; }
    }

    public Screen getScreen() { return Screen.TITLE; }
}