import bagel.*;
import bagel.util.Rectangle;
import java.util.ArrayList;

/**
 * Represents a Banana projectile thrown by IntelligentMonkey.
 */
public class Banana implements Throwable {
    private final Image BANANA_IMAGE = new Image("res/banana.png");
    private static final double BANANA_VELOCITY = 1.8;
    private static final double MAX_DISTANCE = 300.0;

    private double x;
    private final double y;
    private final boolean movingRight;
    private boolean destroyed = false;
    private double distanceTraveled = 0;

    /**
     * Constructs a new Banana projectile.
     *
     * @param startX The x-coordinate where the banana starts.
     * @param startY The y-coordinate where the banana starts.
     * @param facingRight Whether the banana should move right (true) or left (false).
     */
    public Banana(double startX, double startY, boolean facingRight) {
        this.x = startX;
        this.y = startY;
        this.movingRight = facingRight;
    }

    /**
     * Updates the banana's position and checks for collisions.
     *
     * @param platforms List of platforms in the game for collision detection.
     */
    public void update(ArrayList<Platform> platforms) {
        // If destroyed, do nothing
        if (destroyed)
            return;

        // Move horizontally based on direction
        double xMove = movingRight ? BANANA_VELOCITY : -BANANA_VELOCITY;
        x += xMove;

        // Track distance traveled
        distanceTraveled += Math.abs(xMove);

        // Destroy if traveled maximum distance
        if (distanceTraveled >= MAX_DISTANCE) {
            destroyed = true;
            return;
        }

        // Destroy if off the screen
        if (x < 0 || x > Window.getWidth() || y < 0 || y > Window.getHeight()) {
            destroyed = true;
            return;
        }

        // Draw the banana
        draw();
    }

    /**
     * Draws the banana on the screen if it's not destroyed.
     */
    public void draw() {
        if (!destroyed) {
            BANANA_IMAGE.draw(x, y);
        }
    }

    /**
     * Gets the bounding box of the banana for collision detection.
     *
     * @return A Rectangle representing the banana's bounds.
     */
    public Rectangle getBoundingBox() {
        return new Rectangle(x - BANANA_IMAGE.getWidth()/2, y - BANANA_IMAGE.getHeight()/2,
                BANANA_IMAGE.getWidth(), BANANA_IMAGE.getHeight());
    }

    /**
     * Checks if the banana has been destroyed.
     *
     * @return true if the banana is destroyed, false otherwise.
     */
    public boolean isDestroyed() {
        return destroyed;
    }

    /**
     * Marks the banana as destroyed.
     */
    public void destroy() {
        destroyed = true;
    }
}