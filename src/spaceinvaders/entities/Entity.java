package spaceinvaders.entities;

public abstract class Entity {
    protected int x, y;
    protected boolean alive = true;

    public Entity(int x, int y) { this.x = x; this.y = y; }

    public int  getX()               { return x; }
    public void setX(int x)          { this.x = x; }
    public int  getY()               { return y; }
    public void setY(int y)          { this.y = y; }
    public boolean isAlive()         { return alive; }
    public void    setAlive(boolean v) { this.alive = v; }

    public boolean collidesWith(Entity other,
                                 int thisW, int thisH,
                                 int otherW, int otherH) {
        return x < other.x + otherW && x + thisW > other.x
            && y < other.y + otherH && y + thisH > other.y;
    }
}