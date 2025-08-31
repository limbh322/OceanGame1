package oceongame;

import java.awt.*;
import javax.swing.*;
import java.util.Random;

public class Fish extends GameObject {
    public boolean hit = false;
    protected int dx, dy;
    protected int speed = 2;
    protected int direction = 1;
    private boolean facingRight = true;
    private static final int WIDTH = 60;
    private static final int HEIGHT = 50;
    private static final Random rand = new Random();
    protected static ImageIcon icon = new ImageIcon(Fish.class.getResource("/oceongame/resources/fish.png"));

    public Fish(int x, int y) {
        this.x = x;
        this.y = y;

        this.dx = rand.nextInt(5) - 2;
        this.dy = rand.nextInt(5) - 2;
        if (dx == 0) dx = 1;
        if (dy == 0) dy = 1;
    }

    public Fish(int x, int y, Image image) {
        this.x = x;
        this.y = y;
        icon = new ImageIcon(image);

        this.dx = rand.nextInt(5) - 2;
        this.dy = rand.nextInt(5) - 2;
        if (dx == 0) dx = 1;
        if (dy == 0) dy = 1;
    }

    public void move() {
        if (hit) return;

        x += dx;
        y += dy;

        if (dx > 0) facingRight = true;
        else if (dx < 0) facingRight = false;

        if (x <= 0) {
            x = 1;
            dx = Math.abs(dx);
            facingRight = true;
        } else if (x + WIDTH >= 800) {
            x = 800 - WIDTH - 1;
            dx = -Math.abs(dx);
            facingRight = false;
        }

        if (y <= 150) {
            y = 151;
            dy = Math.abs(dy);
        } else if (y + HEIGHT >= 600) {
            y = 600 - HEIGHT - 1;
            dy = -Math.abs(dy);
        }

        if (rand.nextDouble() < 0.02) {
            dx = rand.nextInt(5) - 2;
            dy = rand.nextInt(5) - 2;
            if (dx == 0) dx = facingRight ? 1 : -1;
            if (dy == 0) dy = rand.nextBoolean() ? 1 : -1;
        }
    }

    public void draw(Graphics g) {
        if (!hit || GamePanel.isBeingCarried(this)) {
            Graphics2D g2d = (Graphics2D) g;
            Image img = icon.getImage();

            if (facingRight) {
                g2d.drawImage(img, x, y, WIDTH, HEIGHT, null);
            } else {
                g2d.drawImage(img, x + WIDTH, y, -WIDTH, HEIGHT, null);
            }
        }
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }
}