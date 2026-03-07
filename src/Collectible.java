import bagel.util.Rectangle;

/**
 * Represents an item that can be collected.
 */
public interface Collectible {
    void collect();
    boolean isCollected();
    Rectangle getBoundingBox();
    void draw();
}
