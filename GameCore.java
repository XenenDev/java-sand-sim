package src;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;

public class GameCore implements Runnable {
    private static final int WIDTH = 120*4, HEIGHT = 120*3;
    private static final float SCALE = 2f;

    ParticlesManager particlesManager;

    public GameCore() {
        //begin thread
        new Thread(this).start();
    }

    @SuppressWarnings("InfiniteLoopStatement")
    public void run() {
        //create image to be drawn on canvas / window
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        int[] pixels = ((DataBufferInt) image.getRaster().getDataBuffer()).getData();

        Window window = new Window("X-Sand-Sim", (int) (WIDTH*SCALE), (int) (HEIGHT*SCALE), new Input());
        particlesManager = new ParticlesManager(WIDTH, HEIGHT);

        //update function call timing code, for frame rate independence.
        long last = System.nanoTime();
        long now;
        double delta = 0;

        double UPDATES_PER_SECOND = 1_000_000_000D / 60F; // DENOMINATOR IS UPDATES PER SECOND

        //game update loop
        while (true) {
            //timing code for update
            now = System.nanoTime();
            delta += (now - last) / UPDATES_PER_SECOND;
            last = now;

            //update here
            while (delta >= 1) {
                update(delta);
                delta--;
            }

            //render here
            render(pixels);
            window.showImage(image, (int) (WIDTH*SCALE), (int) (HEIGHT*SCALE)); //draw pixels[] to window
            //show UI above
            window.renderCursor(Input.getX(), Input.getY(), (int) (ParticlesManager.placementRadius*SCALE), ParticlesManager.selectedParticle.getColor());
            //flip display buffer
            window.show();
        }
    }

    private void update(double delta) {
        //update particles through particlesManager
        particlesManager.update(delta);

        //handle placement / removal of particles
        ParticleType type = ParticlesManager.selectedParticle;
        //find the position / center of cursor, taking scale into account.
        int x = (int) (Input.getX()/SCALE);
        int y = (int) (Input.getY()/SCALE);
        //Left click to place particles
        if (Input.isButtonDown(1)) {
            particlesManager.setParticlesWithinRadius(x, y, type, type == ParticleType.SAND ? 0.1 : 1);
        }
        //Right click to clear particles
        if (Input.isButtonDown(3)) {
            type = ParticleType.EMPTY;
            particlesManager.setParticlesWithinRadius(x, y, type, 1);
        }
    }

    private void render(int[] pixels) {
        //essentially copy over the positions and color of the 2D particles array to the 2D image buffer.
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                pixels[y * WIDTH + x] = particlesManager.getParticle(x, y).color;
            }
        }
    }

    public static void main(String[] args) {
        new GameCore();
    }
}