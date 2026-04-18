package spaceinvaders.core.systems;

import java.awt.Rectangle;

public final class RectPool {
    private final Rectangle a = new Rectangle();
    private final Rectangle b = new Rectangle();

    public Rectangle a(int x, int y, int w, int h) { a.setBounds(x, y, w, h); return a; }
    public Rectangle b(int x, int y, int w, int h) { b.setBounds(x, y, w, h); return b; }
}