package src;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferStrategy;

public class Window {

    private final Graphics graphics;
    private final BufferStrategy bs;

    public Window(String name, int width, int height, Input input) {
        JFrame frame = new JFrame(name);

        frame.setSize(new Dimension(width, height));
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.requestFocus();

        Canvas canvas = new Canvas();
        canvas.setPreferredSize(new Dimension(width, height));
        canvas.addMouseListener(input);
        canvas.addMouseMotionListener(input);
        canvas.addMouseWheelListener(input);

        frame.add(canvas);
        frame.setVisible(true);

        canvas.createBufferStrategy(2);
        bs = canvas.getBufferStrategy();
        graphics = bs.getDrawGraphics();
    }

    public void showImage(Image image, int width, int height) {
        graphics.drawImage(image, 0, 0, width, height, null);
    }

    public void renderCursor(int x, int y, int radius, int color) {
        graphics.setColor(new Color(color));
        graphics.drawOval(x-radius, y-radius, radius*2, radius*2);
    }

    public void show() {
        bs.show();
    }

}
