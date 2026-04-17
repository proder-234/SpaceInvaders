package spaceinvaders.core;

import spaceinvaders.entities.*;
import spaceinvaders.util.HighScoreManager;
import spaceinvaders.util.SoundManager;

import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import javax.imageio.ImageIO;

/**
 * Thread-safe game state.
 *
 * Threading model:
 *  - CopyOnWriteArrayList  → Invaders, Explosions, PowerUps  (AWT reads freely; physics writes are infrequent)
 *  - synchronizedList      → Bullets, EnemyBullets, Shields  (high-write; iterated under synchronized block)
 *  - AtomicInteger/Long    → shooter position, score, lives, wave direction (lock-free)
 *  - volatile              → all boolean flags and simple value fields
 *  - rwLock (write lock)   → bulk operations: reset, wave spawn (prevents half-initialised state)
 *
 * AWT-EventQueue never holds a write lock; it uses read lock or volatile/atomic reads.
 */
public class GameState {

    /** Coarse write lock for multi-field bulk operations (reset, spawn wave). */
    public final ReadWriteLock rwLock = new ReentrantReadWriteLock();

    private final Object stateLock = new Object();
    public Object getLock() { return stateLock; }

    // ── Entity collections ────────────────────────────────────────────────────
    private final CopyOnWriteArrayList<Invader>   invaders     = new CopyOnWriteArrayList<>();
    private final List<Bullet>      bullets      = Collections.synchronizedList(new ArrayList<>());
    private final List<EnemyBullet> enemyBullets = Collections.synchronizedList(new ArrayList<>());
    private final List<Shield>      shields      = Collections.synchronizedList(new ArrayList<>());
    private final CopyOnWriteArrayList<Explosion> explosions   = new CopyOnWriteArrayList<>();
    private final CopyOnWriteArrayList<PowerUp>   powerUps     = new CopyOnWriteArrayList<>();

    // ── Atomic / volatile hot-path fields ────────────────────────────────────
    private final AtomicInteger shooterX         = new AtomicInteger(200);
    private volatile int        shooterWidth     = 60;
    private volatile int        shooterHeight    = 72;

    private volatile boolean moveLeft;
    private volatile boolean moveRight;
    private volatile boolean spaceHeld;
    private volatile boolean paused          = false;

    /**
     * Current UI screen. TITLE → DIFFICULTY (Clusters only) → PLAYING.
     * Replaces the original boolean; {@link #isInTitleScreen()} kept for compat.
     */
    private volatile Screen   screen         = Screen.TITLE;

    /**
     * Selected gameplay mode chosen on the title screen.
     * CLUSTERS = full wave-based experience; CLASSIC = original spawn pattern.
     */
    private volatile GameMode mode           = GameMode.CLUSTERS;

    /**
     * Optional callback invoked whenever the mode changes. Main wires this
     * to GameMenuBar so it can show/hide menus without GameState depending on Swing.
     */
    private volatile Runnable onModeChanged  = null;

    private static final String SHOOTER_CLASSIC_PATH  = "/spaceinvaders/resources/Images/ShooterImage.png";
    private static final String SHOOTER_CLUSTERS_PATH = "/spaceinvaders/resources/Images/Shooter3.jpg";
    private static final String INVADER_DEFAULT_PATH  = "/spaceinvaders/resources/Images/InvaderImage.png";

    private final AtomicInteger score            = new AtomicInteger(0);
    private final AtomicInteger lives            = new AtomicInteger(3);
    private final AtomicInteger wave             = new AtomicInteger(0);
    private final AtomicInteger invaderDirection = new AtomicInteger(1);

    private volatile int panelWidth  = 600;
    private volatile int panelHeight = 700;

    private volatile long    rapidFireEndTime         = 0;
    private volatile boolean powerUpDropsEnabled      = true;
    private volatile boolean powerUpRapidFireEnabled  = true;
    private volatile boolean powerUpExtraLifeEnabled  = true;
    private volatile boolean powerUpShieldRepairEnabled = true;

    private volatile boolean    screenShakeEnabled = true;
    private final   AtomicLong  screenShakeEndTime = new AtomicLong(0);

    private volatile long waveAnnouncementStartTime = 0;
    private volatile int  announcedWave             = 0;

    // ── Feature toggles ───────────────────────────────────────────────────────
    /**
     * When true (default), invaders spawn as a grid each wave and march left/right.
     * When false, individual invaders fall straight down (Classic mode behaviour).
     */
    private volatile boolean wavesEnabled    = true;
    /** When false, EnemyFireSystem short-circuits — invaders never shoot. */
    private volatile boolean enemyFireEnabled = true;
    /**
     * When false, {@link #loseLife()} is a no-op — player is effectively
     * invincible. Useful for Classic / casual mode.
     */
    private volatile boolean livesEnabled    = true;

    private volatile Difficulty  difficulty    = Difficulty.NORMAL;
    private volatile BulletStyle bulletStyle   = BulletStyle.TRIANGLE;
    private volatile boolean     useInvaderImage = false;

    private volatile Image shooterImage;
    private volatile Image invaderImage;
    private volatile Image bulletImage;

    private volatile boolean scoreSubmitted = false;

    private final Random          random           = new Random();
    private final HighScoreManager highScoreManager = new HighScoreManager();
    private final SoundManager     soundManager     = new SoundManager();

    /**
     * Shared system instances. Each is registered with multiple game-loop threads.
     */
    private final spaceinvaders.core.systems.PlayerBullet playerBulletSystem =
            new spaceinvaders.core.systems.PlayerBullet(
                    new spaceinvaders.core.systems.PowerUp());  // drop policy only

    private final spaceinvaders.core.systems.InvaderBullet invaderBulletSystem =
            new spaceinvaders.core.systems.InvaderBullet();

    private final spaceinvaders.core.systems.EnemyBullet enemyBulletSystem =
            new spaceinvaders.core.systems.EnemyBullet();

    private final spaceinvaders.core.systems.PowerUp powerUpSystem =
            new spaceinvaders.core.systems.PowerUp();

    public spaceinvaders.core.systems.PlayerBullet  getPlayerBulletSystem()  { return playerBulletSystem; }
    public spaceinvaders.core.systems.InvaderBullet getInvaderBulletSystem() { return invaderBulletSystem; }
    public spaceinvaders.core.systems.EnemyBullet   getEnemyBulletSystem()   { return enemyBulletSystem; }
    public spaceinvaders.core.systems.PowerUp        getPowerUpSystem()       { return powerUpSystem; }

    // ── Entity accessors ──────────────────────────────────────────────────────
    public CopyOnWriteArrayList<Invader>   getInvaders()     { return invaders; }
    public List<Bullet>                    getBullets()      { return bullets; }
    public List<EnemyBullet>               getEnemyBullets() { return enemyBullets; }
    public List<Shield>                    getShields()      { return shields; }
    public CopyOnWriteArrayList<Explosion> getExplosions()   { return explosions; }
    public CopyOnWriteArrayList<PowerUp>   getPowerUps()     { return powerUps; }

    // ── Shooter ───────────────────────────────────────────────────────────────
    public int  getShooterX()             { return shooterX.get(); }
    public void setShooterX(int x)        { shooterX.set(x); }
    public int  getShooterWidth()         { return shooterWidth; }
    public int  getShooterHeight()        { return shooterHeight; }
    public boolean isMoveLeft()           { return moveLeft; }
    public void    setMoveLeft(boolean v) { moveLeft = v; }
    public boolean isMoveRight()          { return moveRight; }
    public void setMoveRight(boolean v)   { moveRight = v; }
    public boolean isSpaceHeld()          { return spaceHeld; }
    public void    setSpaceHeld(boolean v){ spaceHeld = v; }

    // ── Score / lives / wave ──────────────────────────────────────────────────
    public int  getScore()                { return score.get(); }
    public void addScore(int pts)         { score.addAndGet(pts); }
    public void resetScore()              { score.set(0); }

    public int  getLives()                { return lives.get(); }
    /** Decrements lives unless Unlimited Lives feature is active (Classic mode). */
    public void loseLife()                { if (livesEnabled) lives.decrementAndGet(); }
    public void addLife()                 { lives.incrementAndGet(); }
    public boolean isAlive()             { return lives.get() > 0; }

    public int  getWave()                 { return wave.get(); }
    public void setWave(int w)            { wave.set(w); }
    public void incrementWave()          { wave.incrementAndGet(); }

    public int  getInvaderDirection()     { return invaderDirection.get(); }
    public void setInvaderDirection(int d){ invaderDirection.set(d); }
    public void flipInvaderDirection()   { invaderDirection.updateAndGet(d -> -d); }

    // ── Panel dimensions ──────────────────────────────────────────────────────
    public int  getPanelWidth()           { return panelWidth; }
    public void setPanelWidth(int w)      { panelWidth = w; }
    public int  getPanelHeight()          { return panelHeight; }
    public void setPanelHeight(int h)     { panelHeight = h; }

    // ── Game-flow flags ───────────────────────────────────────────────────────
    public boolean isPaused()             { return paused; }
    public void    togglePause()          { paused = !paused; }

    // ── Screen state ──────────────────────────────────────────────────────────
    public boolean isInTitleScreen()      { return screen == Screen.TITLE; }
    public boolean isInDifficultyScreen() { return screen == Screen.DIFFICULTY; }
    public boolean isPlaying()            { return screen == Screen.PLAYING; }
    public boolean isInAboutScreen()      { return screen == Screen.ABOUT; }
    public void    gotoAboutScreen()      { screen = Screen.ABOUT; }
    public Screen  getScreen()            { return screen; }
    public void    setScreen(Screen s)    { screen = s; }

    public void startGame()               { screen = Screen.PLAYING; }
    public void gotoTitleScreen()         { screen = Screen.TITLE; }
    public void gotoDifficultyScreen()    { screen = Screen.DIFFICULTY; }

    // ── Mode (Classic vs Clusters) ────────────────────────────────────────────
    public GameMode getMode()             { return mode; }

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

    public void setOnModeChanged(Runnable r) { onModeChanged = r; }

    // ── Rapid fire ────────────────────────────────────────────────────────────
    public boolean isRapidFireActive()              { return System.currentTimeMillis() < rapidFireEndTime; }
    public void    activateRapidFire(long durationMs) { rapidFireEndTime = System.currentTimeMillis() + durationMs; }

    // ── Power-ups ─────────────────────────────────────────────────────────────
    public boolean isPowerUpDropsEnabled()                 { return powerUpDropsEnabled; }
    public void    setPowerUpDropsEnabled(boolean enabled) {
        powerUpDropsEnabled = enabled;
        if (!enabled) { powerUps.clear(); shields.clear(); }
    }

    public boolean isPowerUpTypeEnabled(PowerUp.PowerUpType type) {
        if (type == null) return false;
        switch (type) {
            case RAPID_FIRE:    return powerUpRapidFireEnabled;
            case EXTRA_LIFE:    return powerUpExtraLifeEnabled;
            case SHIELD_REPAIR: return powerUpShieldRepairEnabled;
            default:            return true;
        }
    }

    public void setPowerUpTypeEnabled(PowerUp.PowerUpType type, boolean enabled) {
        if (type == null) return;
        switch (type) {
            case RAPID_FIRE:    powerUpRapidFireEnabled    = enabled; break;
            case EXTRA_LIFE:    powerUpExtraLifeEnabled    = enabled; break;
            case SHIELD_REPAIR: powerUpShieldRepairEnabled = enabled; break;
        }
    }

    // ── Screen shake ──────────────────────────────────────────────────────────
    public boolean isScreenShakeEnabled()               { return screenShakeEnabled; }
    public void    setScreenShakeEnabled(boolean e)     { screenShakeEnabled = e; }
    public void    triggerScreenShake(long durationMs)  { screenShakeEndTime.set(System.currentTimeMillis() + durationMs); }
    public boolean isScreenShaking()                    { return System.currentTimeMillis() < screenShakeEndTime.get(); }
    public long    getScreenShakeEndTime()              { return screenShakeEndTime.get(); }
    public void    stopScreenShake()                    { screenShakeEndTime.set(0); }

    // ── Wave announcement ─────────────────────────────────────────────────────
    public long getWaveAnnouncementStartTime() { return waveAnnouncementStartTime; }
    public int  getAnnouncedWave()             { return announcedWave; }
    public void triggerWaveAnnouncement(int w) { announcedWave = w; waveAnnouncementStartTime = System.currentTimeMillis(); }
    public void clearWaveAnnouncement()        { waveAnnouncementStartTime = 0; }

    // ── Feature toggles ───────────────────────────────────────────────────────
    public boolean isWavesEnabled()               { return wavesEnabled; }
    public void    setWavesEnabled(boolean e)     { wavesEnabled = e; }

    public boolean isEnemyFireEnabled()           { return enemyFireEnabled; }
    public void    setEnemyFireEnabled(boolean e) {
        enemyFireEnabled = e;
        if (!e) {
            List<EnemyBullet> eb = enemyBullets;
            synchronized (eb) { eb.clear(); }
        }
    }

    public boolean isLivesEnabled()               { return livesEnabled; }
    public void    setLivesEnabled(boolean e)     { livesEnabled = e; }

    // ── Images ────────────────────────────────────────────────────────────────
    public Image   getShooterImage()               { return shooterImage; }
    public void    setShooterImage(Image img)      { shooterImage = img; }
    public Image   getInvaderImage()               { return invaderImage; }
    public void    setInvaderImage(Image img)      { invaderImage = img; }
    public Image   getBulletImage()                { return bulletImage; }
    public void    setBulletImage(Image img)       { bulletImage = img; }
    public boolean isUseInvaderImage()             { return useInvaderImage; }
    public void    setUseInvaderImage(boolean v)   { useInvaderImage = v; }

    // ── Difficulty / bullet style ─────────────────────────────────────────────
    public Difficulty getDifficulty()                 { return difficulty; }
    public void       setDifficulty(Difficulty d)     { difficulty = d; }
    public void cycleDifficultyUp()   { Difficulty[] v = Difficulty.values(); difficulty = v[(difficulty.ordinal()+1)%v.length]; }
    public void cycleDifficultyDown() { Difficulty[] v = Difficulty.values(); difficulty = v[(difficulty.ordinal()-1+v.length)%v.length]; }

    public BulletStyle getBulletStyle()               { return bulletStyle; }
    public void        setBulletStyle(BulletStyle s)  { bulletStyle = s; }

    // ── High score / persistence ──────────────────────────────────────────────
    public HighScoreManager getHighScoreManager() { return highScoreManager; }
    public int     getHighScore()                 { return highScoreManager.getHighScore(); }
    public boolean isScoreSubmitted()             { return scoreSubmitted; }

    /** Fire-and-forget on dedicated Persistence thread. Skipped in Classic mode. */
    public void submitFinalScore() {
        if (mode == GameMode.CLASSIC) return;
        if (!scoreSubmitted) {
            scoreSubmitted = true;
            int finalScore = score.get();
            new Thread(() -> {
                System.out.println("[Score-Persistence-Thread] Saving score " + finalScore);
                highScoreManager.submit(finalScore);
            }, "Score-Persistence-Thread").start();
        }
    }

    // ── Sound / RNG ───────────────────────────────────────────────────────────
    public SoundManager getSoundManager() { return soundManager; }
    public Random       getRandom()       { return random; }

    // ── Reset / restart ───────────────────────────────────────────────────────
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
            lives.set(difficulty.getStartingLives());
            wave.set(0);
            invaderDirection.set(1);
            paused         = false;
            screen         = Screen.TITLE;
            rapidFireEndTime = 0;
            scoreSubmitted   = false;
            screenShakeEndTime.set(0);
            waveAnnouncementStartTime = 0;
            announcedWave = 0;
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    public void restartGame() { reset(); startGame(); }

    // ── Enums ─────────────────────────────────────────────────────────────────
    public enum Difficulty {
        EASY  ("Easy",   0.5, 0.7, 0.8, 3, 20),
        NORMAL("Normal", 1.0, 1.0, 1.0, 3, 15),
        HARD  ("Hard",   1.8, 1.4, 1.3, 2, 10);

        private final String label;
        private final double enemyFireMult, enemySpeedMult, invaderSpeedMult;
        private final int startingLives, powerUpChance;

        Difficulty(String label, double ef, double es, double is, int lives, int pup) {
            this.label = label; enemyFireMult = ef; enemySpeedMult = es;
            invaderSpeedMult = is; startingLives = lives; powerUpChance = pup;
        }
        public String getLabel()            { return label; }
        public double getEnemyFireMult()    { return enemyFireMult; }
        public double getEnemySpeedMult()   { return enemySpeedMult; }
        public double getInvaderSpeedMult() { return invaderSpeedMult; }
        public int    getStartingLives()    { return startingLives; }
        public int    getPowerUpChance()    { return powerUpChance; }
    }

    public enum BulletStyle {
        TRIANGLE("Triangle"), LASER("Laser"), ORB("Orb"), IMAGE("Custom Image");
        private final String label;
        BulletStyle(String l) { label = l; }
        public String getLabel() { return label; }
    }

    /** Which UI screen the game is currently showing. */
    public enum Screen { TITLE, DIFFICULTY, PLAYING, ABOUT }

    /**
     * Gameplay mode. CLASSIC = original vertical-falling invaders, no lives,
     * no high-score, reduced menu. CLUSTERS = full wave-based experience.
     */
    public enum GameMode {
        CLASSIC("Classic"),
        CLUSTERS("Clusters");
        private final String label;
        GameMode(String l) { label = l; }
        public String getLabel() { return label; }
    }
}
