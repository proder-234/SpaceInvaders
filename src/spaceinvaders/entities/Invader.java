package spaceinvaders.entities;

import java.awt.Color;

public class Invader extends Entity {
    private final int size;
    private final InvaderType type;

    public enum InvaderType {
        GRUNT  (10, new Color(0, 200, 80)),
        SOLDIER(20, new Color(230, 180, 30)),
        ELITE  (30, new Color(220, 50, 220)),
        PHANTOM(40, new Color(70, 230, 255)),
        TITAN  (50, new Color(255, 90, 40));

        private final int points;
        private final Color color;

        InvaderType(int p, Color c) {
            this.points = p;
            this.color = c;
        }

        public int getPoints() { return points; }
        public Color getColor()  { return color; }
    }

    public Invader(int x, int y, int size, InvaderType type) {
        super(x, y);
        this.size = size;
        this.type = type;
    }

    public Invader(int x, int y, int size) {
        this(x, y, size, InvaderType.GRUNT);
    }

    public int getSize() { return size; }
    public InvaderType getType() { return type; }
}