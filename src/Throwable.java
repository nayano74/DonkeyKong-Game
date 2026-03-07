import bagel.util.Rectangle;
import java.util.ArrayList;

/**
 * Represents an item that can be collected.
 */
public interface Throwable {
    void update(ArrayList<Platform> platforms);
    void draw();
    Rectangle getBoundingBox();
    boolean isDestroyed();
    void destroy();
}
