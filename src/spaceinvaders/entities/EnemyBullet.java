package spaceinvaders.entities;

public class EnemyBullet extends Entity {
    private final int speed;
    public EnemyBullet(int x, int y, int speed) { super(x, y); this.speed = speed; }
    public int getSpeed() { return speed; }
}