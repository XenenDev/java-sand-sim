package src;

import java.awt.event.*;

public class Input implements MouseListener, MouseMotionListener, MouseWheelListener {

    private static int mouseX, mouseY;
    private static final boolean[] mouseButtonsDown = new boolean[]{false, false, false};
    private static int accumulatedScrollAmount;
    private static int accumulatedMiddlePresses;

    public static int getX() {
        return mouseX;
    }

    public static int getY() {
        return mouseY;
    }

    public static int getAccumulatedScrollAmount() {
        int temp = accumulatedScrollAmount;
        accumulatedScrollAmount = 0;
        return temp;
    }

    public static int getAccumulatedMiddlePresses() {
        int temp = accumulatedMiddlePresses;
        accumulatedMiddlePresses = 0;
        return temp;
    }

    public static boolean isButtonDown(int button) {
        return mouseButtonsDown[button - 1];
    }

    public void mouseWheelMoved(MouseWheelEvent e) {
        accumulatedScrollAmount += e.getWheelRotation() * -1;
    }

    public void mousePressed(MouseEvent e) {
        mouseButtonsDown[e.getButton() - 1] = true;
        if (e.getButton() == 2) accumulatedMiddlePresses += 1;
    }
    
    public void mouseReleased(MouseEvent e) {
        mouseButtonsDown[e.getButton() - 1] = false;
    }

    public void mouseDragged(MouseEvent e) {
        mouseX = e.getX();
        mouseY = e.getY();
    }

    public void mouseMoved(MouseEvent e) {
        mouseX = e.getX();
        mouseY = e.getY();
    }

    public void mouseEntered(MouseEvent e) {}
    
    public void mouseExited(MouseEvent e) {}

    public void mouseClicked(MouseEvent e) {}

}
