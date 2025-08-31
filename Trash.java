package oceongame;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class Trash extends GameObject {
    public enum TrashType { NORMAL, CAN, GAS }

    public TrashType type;
    public boolean hit = false;
    public boolean collected = false;

    private Image image;
    private final int width = 50;
    private final int height = 50;

    private int baseY;              
    private double floatOffset = 0;    
    private double floatDirection = 0.3; 
    public Trash(int x, int y, TrashType type) {
        this.x = x;
        this.y = y;
        this.baseY = y;
        this.type = type;

        String path = switch (type) {
            case NORMAL -> "/oceongame/resources/trashi.png";
            case CAN -> "/oceongame/resources/can.png";
            case GAS -> "/oceongame/resources/gas1.png";
        };

        URL imageUrl = getClass().getResource(path);
        if (imageUrl != null) {
            this.image = new ImageIcon(imageUrl).getImage();
        } else {
            System.err.println("❌ Trash image not found for type: " + type);
        }
    }

    public void update() {
        if (!hit && !collected) {
            floatOffset += floatDirection;

            if (floatOffset > 2 || floatOffset < -2) {
                floatDirection *= -1;
            }

            y = baseY + (int) floatOffset;
        }
    }

    public void draw(Graphics g) {
        if (!hit || GamePanel.isBeingCarried(this)) {
            g.drawImage(image, x, y, width, height, null);
        }
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }
}
