package oceongame;

import java.awt.Image;
import java.awt.Rectangle;

public class SpecialFish extends Fish {
    private GamePanel panel;
    public boolean active = false;
    public int life = 3;
    public boolean slowed = false;
    private long slowStartTime;
    private final long slowDuration = 3000;

    private final int normalSpeed = 5;   // ✅ set a real "normal" speed
    private final int fastSpeed = 8;
    private final int slowSpeed = 3;

    public SpecialFish(int x, int y, Image image, GamePanel panel) {
        super(x, y, image);        
        this.panel = panel;
        this.speed = fastSpeed;   // start fast
    }

    public void activate() { this.active = true; }

   @Override
public void move() {
    if (!active) return;

    x += direction * speed;

    // If SpecialFish moves off screen → deactivate
    if (x < -icon.getIconWidth() || x > panel.getWidth()) {
        active = false;
    }

    // Handle slow recovery
    if (slowed && System.currentTimeMillis() - slowStartTime > slowDuration) {
        slowed = false;
        speed = normalSpeed;
    }
}



public void eatTrash(Trash t) {
    if (!t.collected) {
        t.collected = true;
        slowed = true;
        slowStartTime = System.currentTimeMillis();
        speed = slowSpeed;

        int penalty = switch (t.type) {
            case NORMAL -> 10;
            case CAN -> 20;
            case GAS -> 50;
        };
        panel.decreaseScore(penalty);

        // Respawn a new trash after one is eaten
        panel.spawnTrash();
    }
}

    public void gotCaught() {
        life--;
        if (life <= 0) active = false;
    }

    public boolean isActive() { return active; }

    @Override
    public Rectangle getBounds() {
        return new Rectangle(x, y, icon.getIconWidth(), icon.getIconHeight()); // ✅ use real size
    }
}
