package spaceinvaders.entities;

import java.awt.*;

public class PowerUp extends Entity {

    public enum PowerUpType {
        RAPID_FIRE(new Color(0, 220, 255), "⚡"),
        EXTRA_LIFE(new Color(0, 230, 80), "❤"),
        SHIELD_REPAIR(new Color(255, 160, 30), "🛡");

        private final Color color;
        private final String label;

        PowerUpType(Color color, String label) {
            this.color = color;
            this.label = label;
        }

        public Color getColor() { return color; }
        public String getLabel() { return label; }
    }

    private static final int SIZE = 30;
    private static final int FALL_SPEED = 2;

    private final PowerUpType type;

    public PowerUp(int x, int y, PowerUpType type) {
        super(x, y);
        this.type = type;
    }

    public PowerUpType getType() { return type; }
    public int getSize() { return SIZE; }
    public void fall() { y += FALL_SPEED; }
}