package src;

import java.awt.*;

public enum ParticleType {
    //preset types, with characteristic.
    SAND(Color.ORANGE, true),
    STONE(Color.GRAY, false),
    WATER(Color.BLUE, true),
    EMPTY(Color.BLACK, false);

    private final int color;
    private final boolean canFall;

    ParticleType(Color color, boolean canFall) {
        this.color = color.getRGB();
        this.canFall = canFall;
    }

    public int getColor() {
        return color;
    }

    public boolean canFall() {
        return canFall;
    }
}
