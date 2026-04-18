package spaceinvaders.entities;
import java.awt.*;

public class Explosion {
    private static final int MAX_TICKS = 15;
    private final int x, y;
    private final Color color;
    private int tick;

    public Explosion(int x, int y, Color color) {
        this.x = x; this.y = y; this.color = color; this.tick = 0;
    }

    public void    advance()     { tick++; }
    public boolean isFinished()  { return tick >= MAX_TICKS; }
    public float   getProgress() { return (float) tick / MAX_TICKS; }
    public int     getX()        { return x; }
    public int     getY()        { return y; }
    public Color   getColor()    { return color; }
}