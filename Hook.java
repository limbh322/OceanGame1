package oceongame;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.awt.geom.AffineTransform;

public class Hook {
    public int x, y;
    public static final int DEFAULT_LENGTH = 50;
    public int length = DEFAULT_LENGTH;
    public int angle = 90;
    public int speed = 5;

    public boolean extending = false;
    public boolean retracting = false;
    public boolean swinging = true;

    public Trash carryingTrash = null;
    public Fish carryingFish = null;
    public SpecialFish carryingSpecialFish = null;

    public boolean justFinishedRetracting = false;
    private boolean swingingRight = true;

    private Image hookImage;
    public int fishStruggleTick = 0;

    private GamePanel panel;  // reference to panel for score and object management

    public Hook(int x, int y, GamePanel panel) {
        this.x = x;
        this.y = y;
        this.panel = panel;

        URL imageUrl = getClass().getResource("/oceongame/resources/hook2.png");
        if (imageUrl != null) {
            hookImage = new ImageIcon(imageUrl).getImage();
        } else {
            System.err.println("❌ Hook image not found!");
        }
    }

    public void fire() {
        if (!extending && !retracting) {
            extending = true;
            swinging = false;
            justFinishedRetracting = false;
        }
    }

    public void update() {
        justFinishedRetracting = false;
        int maxLength = getMaxLengthForAngle();

        // 1️⃣ Extending phase
        if (extending) {
            length += speed;
            if (length >= maxLength) {
                length = maxLength;
                extending = false;
                retracting = true;
            }

            // Check collisions
            catchObjects();

        // 2️⃣ Retracting phase
        } else if (retracting) {
            int actualSpeed = speed;
            if (carryingTrash != null && carryingTrash.type == Trash.TrashType.GAS) actualSpeed = 3;
            else if (carryingSpecialFish != null) actualSpeed = 4;

            length -= actualSpeed;
            if (length <= DEFAULT_LENGTH) {
                length = DEFAULT_LENGTH;
                retracting = false;
                swinging = true;
                justFinishedRetracting = true;

                // Drop objects
                carryingTrash = null;
                carryingFish = null;
                carryingSpecialFish = null;
            }

        } else if (swinging) {
            if (length < DEFAULT_LENGTH) {
                length += 3;
                if (length > DEFAULT_LENGTH) length = DEFAULT_LENGTH;
            }

            if (swingingRight) {
                angle += 2;
                if (angle >= 155) {
                    angle = 155;
                    swingingRight = false;
                }
            } else {
                angle -= 2;
                if (angle <= 25) {
                    angle = 25;
                    swingingRight = true;
                }
            }
        }
    }

    private void catchObjects() {
    
        for (Trash t : panel.trashes) {
            if (!t.collected && isNear(t)) {
                carryingTrash = t;
                t.collected = true;
                panel.handleTrashCaught(t);  // update score / remove
                extending = false;
                retracting = true;
                break;
            }
        }

        for (Fish f : panel.fishes) {
            if (isNear(f)) {
                carryingFish = f;
                extending = false;
                retracting = true;
                break;
            }
        }

        if (panel.specialFish != null && panel.specialFish.isActive() && isNear(panel.specialFish)) {
            carryingSpecialFish = panel.specialFish;
            extending = false;
            retracting = true;
        }
    }

    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        AffineTransform oldTransform = g2d.getTransform();

        int endX = x + (int)(length * Math.cos(Math.toRadians(angle)));
        int endY = y + (int)(length * Math.sin(Math.toRadians(angle)));

        int lineEndX = x + (int)((length - 15) * Math.cos(Math.toRadians(angle)));
        int lineEndY = y + (int)((length - 15) * Math.sin(Math.toRadians(angle)));
        g2d.setColor(Color.BLACK);
        g2d.drawLine(x, y, lineEndX, lineEndY);

        if (carryingTrash != null) {
            int trashX = endX - carryingTrash.getWidth() / 2;
            int trashY = endY - carryingTrash.getHeight() / 2 + 15;
            carryingTrash.x = trashX;
            carryingTrash.y = trashY;
            carryingTrash.draw(g2d);
        }
        if (carryingFish != null) {
            fishStruggleTick++;
            int wiggle = (fishStruggleTick % 6 < 3) ? -4 : 4;
            int fishX = endX - carryingFish.getWidth() / 2 + wiggle;
            int fishY = endY - carryingFish.getHeight() / 2 + 15;
            carryingFish.x = fishX;
            carryingFish.y = fishY;
            carryingFish.draw(g2d);
        }
        if (carryingSpecialFish != null) {
            int fishX = endX - carryingSpecialFish.getWidth() / 2;
            int fishY = endY - carryingSpecialFish.getHeight() / 2 + 15;
            carryingSpecialFish.x = fishX;
            carryingSpecialFish.y = fishY;
            carryingSpecialFish.draw(g2d);
        }

        g2d.translate(endX, endY);
        g2d.rotate(Math.toRadians(angle - 90));
        if (hookImage != null) g2d.drawImage(hookImage, -20, -20, 40, 40, null);
        else {
            g2d.setColor(Color.RED);
            g2d.fillOval(-5, -5, 10, 10);
        }
        g2d.setTransform(oldTransform);
    }

    public Rectangle getBounds() {
        int endX = x + (int)(length * Math.cos(Math.toRadians(angle)));
        int endY = y + (int)(length * Math.sin(Math.toRadians(angle)));
        return new Rectangle(endX - 10, endY - 10, 20, 20);
    }

    public void reset() {
        length = DEFAULT_LENGTH;
        if (angle < 25) angle = 25;
        if (angle > 155) angle = 155;
        swinging = true;
        extending = false;
        retracting = false;
        carryingTrash = null;
        carryingFish = null;
        carryingSpecialFish = null;
        justFinishedRetracting = false;
        fishStruggleTick = 0;
    }

    public boolean isBusy() {
        return extending || retracting;
    }

    public boolean isNear(GameObject obj) {
        int hookX = x + (int)(length * Math.cos(Math.toRadians(angle)));
        int hookY = y + (int)(length * Math.sin(Math.toRadians(angle)));
        int objCenterX = obj.x + obj.getWidth() / 2;
        int objCenterY = obj.y + obj.getHeight() / 2;
        return Math.hypot(hookX - objCenterX, hookY - objCenterY) < 30;
    }

    private int getMaxLengthForAngle() {
        double rad = Math.toRadians(angle);
        double cos = Math.abs(Math.cos(rad));
        double sin = Math.abs(Math.sin(rad));
        cos = (cos < 0.01) ? 0.01 : cos;
        sin = (sin < 0.01) ? 0.01 : sin;
        int maxX = (Math.cos(rad) > 0) ? (800 - x) : x;
        int maxY = 600 - y;
        int lengthX = (int)(maxX / cos);
        int lengthY = (int)(maxY / sin);
        return Math.min(lengthX, lengthY) - 20;
    }
}
