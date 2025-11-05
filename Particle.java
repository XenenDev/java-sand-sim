package src;

import java.awt.*;

public class Particle {

    public int color;
    public final boolean canFall;
    public boolean isFalling;
    public ParticleType type;
    public float velX, velY;

    public Particle(Color color, boolean canFall) {
        this.color = color.getRGB();
        this.canFall = canFall;
        this.isFalling = canFall;
        type = null;
    }

    public Particle(ParticleType type) { //type acts as a blueprint / way to compare if 2 particles are the same type
        this.color = type.getColor();
        this.canFall = type.canFall();
        this.isFalling = type.canFall();
        this.type = type;
    }

    public boolean isType(ParticleType type) {
        return this.type == type;
    }

}