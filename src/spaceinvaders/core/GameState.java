package spaceinvaders.core;

import spaceinvaders.core.GameState.GameMode;
import spaceinvaders.core.GameState.Screen;
import spaceinvaders.entities.*;
import spaceinvaders.util.HighScoreManager;

import java.awt.*;
import java.io.IOException;
import java.util.*;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import javax.imageio.ImageIO;

public class GameState {

    public final ReadWriteLock rwLock = new ReentrantReadWriteLock();
    private final Object stateLock = new Object();
    public Object getLock() { return stateLock; }

    private final CopyOnWriteArrayList<Invader> invaders = new CopyOnWriteArrayList<>();
    private final List<Bullet> bullets = Collections.synchronizedList(new ArrayList<>());
    private final List<EnemyBullet> enemyBullets = Collections.synchronizedList(new ArrayList<>());
    private final List<Shield> shields = Collections.synchronizedList(new ArrayList<>());
    private final CopyOnWriteArrayList<Explosion> explosions = new CopyOnWriteArrayList<>();
    private final CopyOnWriteArrayList<PowerUp> powerUps = new CopyOnWriteArrayList<>();

    private final AtomicInteger shooterX = new AtomicInteger(200);
    private volatile int shooterWidth = 60;
    private volatile int shooterHeight = 72;
    private volatile boolean moveLeft;
    private volatile boolean moveRight;
    private volatile boolean spaceHeld;
    private volatile boolean paused = false;
    private volatile Screen screen = Screen.TITLE;
    private volatile GameMode mode = GameMode.CLUSTERS;
    private volatile Runnable onModeChanged = null;

    private static final String SHOOTER_CLASSIC_PATH  = "/spaceinvaders/resources/Images/ShooterImage.png";
    private static final String SHOOTER_CLUSTERS_PATH = "/spaceinvaders/resources/Images/Shooter3.jpg";
    private static final String INVADER_DEFAULT_PATH  = "/spaceinvaders/resources/Images/InvaderImage.png";

    private final AtomicInteger score = new AtomicInteger(0);
    private final AtomicInteger lives = new AtomicInteger(3);
    private final AtomicInteger wave = new AtomicInteger(0);
    private final AtomicInteger invaderDirection = new AtomicInteger(1);

    private volatile int panelWidth = 600;
    private volatile int panelHeight = 700;
    private volatile long rapidFireEndTime = 0;
    private volatile boolean powerUpDropsEnabled = true;
    private volatile boolean powerUpRapidFireEnabled = true;
    private volatile boolean powerUpExtraLifeEnabled = true;
    private volatile boolean powerUpShieldRepairEnabled = true;
    private volatile boolean screenShakeEnabled = true;
    private final AtomicLong screenShakeEndTime = new AtomicLong(0);
    private volatile long waveAnnouncementStartTime = 0;
    private volatile int announcedWave = 0;
    private volatile boolean wavesEnabled = true;
    private volatile boolean enemyFireEnabled = true;
    private volatile boolean livesEnabled = true;
    private volatile Difficulty difficulty = Difficulty.NORMAL;
    private volatile BulletStyle bulletStyle = BulletStyle.TRIANGLE;
    private volatile boolean useInvaderImage = false;
    private volatile Image shooterImage;
    private volatile Image invaderImage;
    private volatile Image bulletImage;
    private volatile boolean scoreSubmitted = false;
    private final Random random = new Random();    
    private final HighScoreManager highScoreManager = new HighScoreManager();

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

        // Entity accessors
    public CopyOnWriteArrayList<Invader> getInvaders() { return invaders; }
    public List<Bullet> getBullets() { return bullets; }
    public List<EnemyBullet> getEnemyBullets() { return enemyBullets; }
    public List<Shield> getShields() { return shields; }
    public CopyOnWriteArrayList<Explosion> getExplosions() { return explosions; }
    public CopyOnWriteArrayList<PowerUp> getPowerUps() { return powerUps; }
    public Screen getScreen() { return screen; };

    // Shooter
    public int  getShooterX()              { return shooterX.get(); }
    public void setShooterX(int x)         { shooterX.set(x); }
    public int  getShooterWidth()          { return shooterWidth; }
    public int  getShooterHeight()         { return shooterHeight; }
    public boolean isMoveLeft()            { return moveLeft; }
    public void    setMoveLeft(boolean v)  { moveLeft = v; }
    public boolean isMoveRight()           { return moveRight; }
    public void setMoveRight(boolean v)    { moveRight = v; }
    public boolean isSpaceHeld()           { return spaceHeld; }
    public void    setSpaceHeld(boolean v) { spaceHeld = v; }

    // Score / lives / wave
    public int  getScore()  { return score.get(); }
    public void addScore(int pts) { score.addAndGet(pts); }
    public void resetScore() { score.set(0); }
    public int  getLives()   { return lives.get(); }
    public void addLife()    { lives.incrementAndGet(); }
    public boolean isAlive() { return lives.get() > 0; }
    public int  getWave()    { return wave.get(); }
    public void setWave(int w) { wave.set(w); }
    public void incrementWave() { wave.incrementAndGet(); }
    public int  getInvaderDirection()     { return invaderDirection.get(); }
    public void setInvaderDirection(int d){ invaderDirection.set(d); }
    public void flipInvaderDirection()    { invaderDirection.updateAndGet(d -> -d); }

    // Panel
    public int  getPanelWidth()  { return panelWidth; }
    public void setPanelWidth(int w) { panelWidth = w; }
    public int  getPanelHeight() { return panelHeight; }
    public void setPanelHeight(int h) { panelHeight = h; }

    // Pause / screen
    public boolean isPaused()    { return paused; }
    public void togglePause()    { paused = !paused; }
    public boolean isInTitleScreen()      { return screen == Screen.TITLE; }
    public boolean isInDifficultyScreen() { return screen == Screen.DIFFICULTY; }
    public boolean isPlaying()            { return screen == Screen.PLAYING; }
    public boolean isInAboutScreen()      { return screen == Screen.ABOUT; }
    public void    setScreen(Screen s)    { screen = s; }
    public void startGame()          { screen = Screen.PLAYING; }
    public void gotoTitleScreen()    { screen = Screen.TITLE; }
    public void gotoDifficultyScreen() { screen = Screen.DIFFICULTY; }
    public void gotoAboutScreen()    { screen = Screen.ABOUT; }

    // Mode
    public GameMode getMode() { return mode; }

    // RNG / high score
    public Random          getRandom()         { return random; }
    public HighScoreManager getHighScoreManager() { return highScoreManager; }
    public int getHighScore() { return highScoreManager.getHighScore(); }

    public void loseLife() { 
            if (livesEnabled) lives.decrementAndGet(); 
    }    
    public void restartGame()   { reset(); startGame(); }

    public void reset() {
        rwLock.writeLock().lock();
        try {
            invaders.clear();
            synchronized (bullets)      { bullets.clear(); }
            synchronized (enemyBullets) { enemyBullets.clear(); }
            synchronized (shields)      { shields.clear(); }
            explosions.clear();
            powerUps.clear();
            shooterX.set(200);
            moveLeft = false; moveRight = false; spaceHeld = false;
            score.set(0);
            lives.set(3);
            wave.set(0);
            invaderDirection.set(1);
            paused = false;
            screen = Screen.TITLE;
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    // Difficulty / style / toggles
    public Difficulty getDifficulty()              { return difficulty; }
    public void       setDifficulty(Difficulty d)  { difficulty = d; }
    public void cycleDifficultyUp()   { Difficulty[] v = Difficulty.values(); difficulty = v[(difficulty.ordinal()+1)%v.length]; }
    public void cycleDifficultyDown() { Difficulty[] v = Difficulty.values(); difficulty = v[(difficulty.ordinal()-1+v.length)%v.length]; }

    public BulletStyle getBulletStyle()              { return bulletStyle; }
    public void        setBulletStyle(BulletStyle s) { bulletStyle = s; }

    public boolean isWavesEnabled()               { return wavesEnabled; }
    public void    setWavesEnabled(boolean e)     { wavesEnabled = e; }
    public boolean isEnemyFireEnabled()           { return enemyFireEnabled; }
    public void    setEnemyFireEnabled(boolean e) { enemyFireEnabled = e; }
    public boolean isLivesEnabled()               { return livesEnabled; }
    public void    setLivesEnabled(boolean e)     { livesEnabled = e; }
    public boolean isPowerUpDropsEnabled()                 { return powerUpDropsEnabled; }
    public void    setPowerUpDropsEnabled(boolean enabled) { powerUpDropsEnabled = enabled; }
    public boolean isScoreSubmitted()             { return scoreSubmitted; }
    // Rapid fire
    public boolean isRapidFireActive()               { return System.currentTimeMillis() < rapidFireEndTime; }
    public void    activateRapidFire(long durationMs){ rapidFireEndTime = System.currentTimeMillis() + durationMs; }

    // Screen shake
    public boolean isScreenShakeEnabled()              { return screenShakeEnabled; }
    public void    setScreenShakeEnabled(boolean e)    { screenShakeEnabled = e; }
    public void    triggerScreenShake(long durationMs) { screenShakeEndTime.set(System.currentTimeMillis() + durationMs); }
    public boolean isScreenShaking()                   { return System.currentTimeMillis() < screenShakeEndTime.get(); }
    public long    getScreenShakeEndTime()             { return screenShakeEndTime.get(); }
    public void    stopScreenShake()                   { screenShakeEndTime.set(0); }

    // Wave announcement
    public long getWaveAnnouncementStartTime() { return waveAnnouncementStartTime; }
    public int  getAnnouncedWave()             { return announcedWave; }
    public void triggerWaveAnnouncement(int w) { announcedWave = w; waveAnnouncementStartTime = System.currentTimeMillis(); }
    public void clearWaveAnnouncement()        { waveAnnouncementStartTime = 0; }

    // Power-up type toggles
    public boolean isPowerUpTypeEnabled(spaceinvaders.entities.PowerUp.PowerUpType type) {
        if (type == null) return false;
        switch (type) {
            case RAPID_FIRE:    return powerUpRapidFireEnabled;
            case EXTRA_LIFE:    return powerUpExtraLifeEnabled;
            case SHIELD_REPAIR: return powerUpShieldRepairEnabled;
            default:            return true;
        }
    }
    public void setPowerUpTypeEnabled(spaceinvaders.entities.PowerUp.PowerUpType type, boolean enabled) {
        if (type == null) return;
        switch (type) {
            case RAPID_FIRE:    powerUpRapidFireEnabled    = enabled; break;
            case EXTRA_LIFE:    powerUpExtraLifeEnabled    = enabled; break;
            case SHIELD_REPAIR: powerUpShieldRepairEnabled = enabled; break;
        }
    }     // Score submission
    public void submitFinalScore() {
        if (mode == GameMode.CLASSIC) return;
        if (!scoreSubmitted) {
            scoreSubmitted = true;
            int finalScore = score.get();
            new Thread(() -> highScoreManager.submit(finalScore), "Score-Persistence-Thread").start();
        }
    }

    // ── Mode (Classic vs Clusters) ────────────────────────────────────────────
    /**
     * Sets the game mode and applies its dependent feature flags atomically.
     *
     * CLASSIC: waves off, lives off, enemy fire off, no power-up drops.
     * CLUSTERS: waves on, lives on, enemy fire on, power-up drops on.
     */
    public void setMode(GameMode m) {
        if (m == null || m == mode) return;
        mode = m;
        if (m == GameMode.CLASSIC) {
            wavesEnabled     = false;
            livesEnabled     = false;
            enemyFireEnabled = false;
            setPowerUpDropsEnabled(false);
            List<EnemyBullet> eb = enemyBullets;
            synchronized (eb) { eb.clear(); }
            applyVisualDefaultsForMode(GameMode.CLASSIC);
        } else {
            wavesEnabled     = true;
            livesEnabled     = true;
            enemyFireEnabled = true;
            setPowerUpDropsEnabled(true);
            applyVisualDefaultsForMode(GameMode.CLUSTERS);
        }
        Runnable cb = onModeChanged;
        if (cb != null) cb.run();
    }


    private void applyVisualDefaultsForMode(GameMode m) {
        if (m == GameMode.CLASSIC) {
            Image classicShooter = loadBundledImage(SHOOTER_CLASSIC_PATH);
            Image defaultInvader = loadBundledImage(INVADER_DEFAULT_PATH);
            if (classicShooter != null) shooterImage = classicShooter;
            if (defaultInvader != null) invaderImage = defaultInvader;
            useInvaderImage = true;
            return;
        }
        Image clusterShooter = loadBundledImage(SHOOTER_CLUSTERS_PATH);
        Image defaultInvader = loadBundledImage(INVADER_DEFAULT_PATH);
        if (clusterShooter != null) shooterImage = clusterShooter;
        if (defaultInvader != null) invaderImage = defaultInvader;
        useInvaderImage = false;
    }

    private Image loadBundledImage(String path) {
        try {
            java.net.URL url = GameState.class.getResource(path);
            if (url == null) return null;
            return ImageIO.read(url);
        } catch (IOException ignored) {
            return null;
        }
    }


    // ── Images ────────────────────────────────────────────────────────────────
    public Image   getShooterImage()               { return shooterImage; }
    public void    setShooterImage(Image img)      { shooterImage = img; }
    public Image   getInvaderImage()               { return invaderImage; }
    public void    setInvaderImage(Image img)      { invaderImage = img; }
    public Image   getBulletImage()                { return bulletImage; }
    public void    setBulletImage(Image img)       { bulletImage = img; }
    public boolean isUseInvaderImage()             { return useInvaderImage; }
    public void    setUseInvaderImage(boolean v)   { useInvaderImage = v; }

    public void setOnModeChanged(Runnable r) { onModeChanged = r; }

}
