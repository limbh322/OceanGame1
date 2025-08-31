package oceongame;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class mine extends GameObject {
    private Image image;
    public boolean exploded = false;
    public boolean triggered = false;
    private long triggerTime;
    private final int width = 50;
    private final int height = 50;
    public static final int EXPLOSION_RADIUS = 100;
    public static final int DELAY_MS = 1000; 
    
    private int baseY;                  
    private double floatOffset = 0;     
    private double floatDirection = 0.3; 
    
    

    public mine(int x, int y) {
        this.x = x;
        this.y = y;
        this.baseY = y;

        
        
        URL imageUrl = getClass().getResource("/oceongame/resources/mine.png");
        if (imageUrl != null) {
            image = new ImageIcon(imageUrl).getImage();
        } else {
            System.err.println("❌ Mine image not found!");
        }
    }
    
        public void update() {
        if (!triggered && !exploded) {
            floatOffset += floatDirection;

            if (floatOffset > 2 || floatOffset < -2) {
                floatDirection *= -1; 
            }

            y = baseY + (int) floatOffset;
        }
    }

    public void draw(Graphics g) {
        if (!exploded) {
            g.drawImage(image, x, y, width, height, null);

            if (triggered) {
                long remaining = DELAY_MS - (System.currentTimeMillis() - triggerTime);
                if (remaining > 0) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setColor(new Color(255, 0, 0, 100));
                    g2d.fillOval(x + width / 2 - EXPLOSION_RADIUS, y + height / 2 - EXPLOSION_RADIUS,
                                 EXPLOSION_RADIUS * 2, EXPLOSION_RADIUS * 2);
                }
            }
        }
    }

    @Override
    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public boolean shouldExplode() {
        return triggered && !exploded && System.currentTimeMillis() - triggerTime >= DELAY_MS;
    }

    public void trigger() {
        if (!triggered) {
            triggered = true;
            triggerTime = System.currentTimeMillis();
        }
    }

    @Override public int getWidth() { return width; }
    @Override public int getHeight() { return height; }
}

