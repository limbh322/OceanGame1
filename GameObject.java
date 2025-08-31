package oceongame;

import java.awt.Rectangle;


public abstract class GameObject {
    public int x, y;

    public abstract int getWidth();
    public abstract int getHeight();
    
        public Rectangle getBounds() {
        return new Rectangle(x, y, getWidth(), getHeight());
    }

}
