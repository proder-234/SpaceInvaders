package spaceinvaders.entities;

public class Shield extends Entity {
    private static final int MAX_HEALTH = 5;
    private final int width, height;
    private int health;

    public Shield(int x, int y, int width, int height) {
        super(x, y);
        this.width = width; this.height = height; this.health = MAX_HEALTH;
    }

    public int  getWidth()       { return width; }
    public int  getHeight()      { return height; }
    public int  getHealth()      { return health; }
    public int  getMaxHealth()   { return MAX_HEALTH; }
    public void hit()            { health--; }
    public void repair()         { this.health = MAX_HEALTH; }
    public boolean isDestroyed() { return health <= 0; }
}