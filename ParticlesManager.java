package src;

import java.awt.*;
import java.util.Random;

public class ParticlesManager {

    //Particle Selection, and Cursor Radius
    private static final ParticleType[] particleTypes = new ParticleType[]{ParticleType.STONE, ParticleType.SAND, ParticleType.WATER};
    private static int selectedParticleIndex = 0;
    public static ParticleType selectedParticle = particleTypes[selectedParticleIndex];
    public static int placementRadius = 10;

    //Particles 2D Array
    private final Particle[][] particles;
    private final boolean[][] updated; //keeps track of which cells have already been updated
    int width, height;

    public ParticlesManager(int width, int height) {
        this.width = width;
        this.height = height;

        //initialize the 2D array of particles
        particles = new Particle[height][width];
        updated = new boolean[height][width];

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                setParticle(x, y, ParticleType.EMPTY);
                updated[y][x] = false;
            }
        }
    }

    //function for placement / removal of particles with cursor
    public void setParticlesWithinRadius(int centerX, int centerY, ParticleType type, double density) {
        Random random = new Random();
        Color randomColor = new Color(random.nextInt(256), random.nextInt(256), random.nextInt(256));

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if ((centerX - x)*(centerX - x) + (centerY - y)*(centerY - y) < placementRadius*placementRadius) {
                    //random to spread out the sand
                    Particle p = new Particle(type);
                    if (p.isType(ParticleType.SAND) || p.isType(ParticleType.WATER)) p.color = randomColor.getRGB();
                    if (Math.random() > 1d - density) particles[y][x] = p;
                }
            }
        }
    }

    public void setParticle(int x, int y, ParticleType type) {
        if (0 <= x && x < width && 0 <= y && y < height) {
            particles[y][x] = new Particle(type);
        }
    }

    public void setParticle(int x, int y, Particle particle) {
        if (0 <= x && x < width && 0 <= y && y < height) {
            particles[y][x] = particle;
        }
    }

    public Particle getParticle(int x, int y) { //returns particle NOT ParticleType!
        if (0 <= x && x < width && 0 <= y && y < height) {
            return particles[y][x];
        } else {
            return new Particle(ParticleType.EMPTY);
        }
    }

    private void setUpdated(int x, int y, boolean state) {
        if (0 <= x && x < width && 0 <= y && y < height) {
            updated[y][x] = state;
        }
    }

    public void update(double delta) {
        handleInputs();

        //loop and update each pixel / particle
        for (int y = height - 1; y >= 0; y--) { // bottom to top
            for (int x = 0; x < width; x++) { // left to right
                if (updated[y][x]) continue; //skip update if cell has already been updated

                Particle p = getParticle(x, y);

                if (p.canFall) handleGravity(p, x, y, delta);

            }
        }

        //reset updated cells for next iteration / update
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                setUpdated(x, y, false);
            }
        }
    }

    private void handleGravity(Particle p, int x, int y, double delta) { //TODO: implement delta
        Particle under = getParticle(x, y + 1);
        boolean isFalling = under.isType(ParticleType.EMPTY);

        if (isFalling) {
            p.velY += 9.8f / 100f;
        }
        p.velX = 0;

        int newX = (int) Math.round((float) x + p.velX * delta);
        int newY = (int) Math.round((float) y + p.velY * delta);

//        //equation of line between old point of particle to new particle
//        // y = gradient * x + y_intercept
//        float gradient = (float) (newY - y) / (newX - x + 0.000001f); //epsilon as to not divide by 0
//        float y_intercept = y - gradient * x;
//        //Now check for particles in between, basically ray cast.
//
//        for (int x_step = x; x_step < newX; x_step++) {
//            float y_step = gradient * x_step + y_intercept;
//
//            if (!getParticle(x_step, (int) y_step).isType(ParticleType.EMPTY)) {
//                setParticle(x, y, ParticleType.EMPTY); //TODO account for direction
//                setParticle(x_step + 1, (int) (gradient * (x_step + 1) + y_intercept), p);
//                System.out.println("AH");
//                return;
//            }
//        }
//
//        setParticle(x, y, ParticleType.EMPTY);
//        setParticle(newX, newY, p);


        p.isFalling = true;

        if (under.isType(ParticleType.EMPTY)) {
            setParticle(x, y, ParticleType.EMPTY);
            setUpdated(x, y, true);

            setParticle(x, y + 1, p);
            setUpdated(x, y + 1, true);
        } else if (getParticle(x - 1, y + 1).isType(ParticleType.EMPTY)) {
            setParticle(x, y, ParticleType.EMPTY);
            setUpdated(x, y, true);

            setParticle(x - 1, y + 1, p);
            setUpdated(x - 1, y + 1, true);
        } else if (getParticle(x + 1, y + 1).isType(ParticleType.EMPTY)) {
            setParticle(x, y, ParticleType.EMPTY);
            setUpdated(x, y, true);

            setParticle(x + 1, y + 1, p);
            setUpdated(x + 1, y + 1, true);
        } else if (p.isType(ParticleType.WATER)){
            if (getParticle(x - 1, y).isType(ParticleType.EMPTY)) {
                setParticle(x, y, ParticleType.EMPTY);
                setUpdated(x, y, true);

                setParticle(x - 1, y, p);
                setUpdated(x - 1, y, true);
            } else if (getParticle(x + 1, y).isType(ParticleType.EMPTY)) {
                setParticle(x, y, ParticleType.EMPTY);
                setUpdated(x, y, true);

                setParticle(x + 1, y, p);
                setUpdated(x + 1, y, true);
            } else {
                p.isFalling = false;
            }
        } else if (under.isType(ParticleType.WATER)) {
            setParticle(x, y, ParticleType.WATER);
            setUpdated(x, y, true);

            setParticle(x, y + 1, p);
            setUpdated(x, y + 1, true);
        } else if (getParticle(x - 1, y + 1).isType(ParticleType.WATER)) {
            setParticle(x, y, ParticleType.WATER);
            setUpdated(x, y, true);

            setParticle(x - 1, y + 1, p);
            setUpdated(x - 1, y + 1, true);
        } else if (getParticle(x + 1, y + 1).isType(ParticleType.WATER)) {
            setParticle(x, y, ParticleType.WATER);
            setUpdated(x, y, true);

            setParticle(x + 1, y + 1, p);
            setUpdated(x + 1, y + 1, true);
        } else {
            p.isFalling = false;
        }

        //if (p.isFalling) p.color = Color.green.getRGB();
        //else p.color = p.type.getColor();
    }

    private void handleInputs() {
        //set placement radius of particles, based on scroll wheel input
        placementRadius += Input.getAccumulatedScrollAmount();
        //clamp value
        if (placementRadius < 1) placementRadius = 1;
        if (placementRadius > 100) placementRadius = 100;

        //change selectedParticleIndex by number of middle mouse button clicks (since last poll);
        selectedParticleIndex += Input.getAccumulatedMiddlePresses();
        if (selectedParticleIndex > particleTypes.length - 1) selectedParticleIndex %= particleTypes.length;
        selectedParticle = particleTypes[selectedParticleIndex];
    }

}
