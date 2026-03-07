import bagel.*;
import bagel.util.Rectangle;

/**
 * Represents Blaster collectibles in the game.
 * The hammer can be collected by the player, at which point it disappears from the screen.
 */
public class Blaster implements Collectible {
    private final Image BLASTER_IMAGE;
    private final double X, Y, WIDTH, HEIGHT;
    private boolean isCollected = false;

    /**
     * Constructs a Hammer at the specified position.
     *
     * @param startX The initial x-coordinate of the hammer.
     * @param startY The initial y-coordinate of the hammer.
     */
    public Blaster(double startX, double startY) {
        this.BLASTER_IMAGE = new Image("res/blaster.png");
        this.X = startX;
        this.Y = startY;
        this.WIDTH = BLASTER_IMAGE.getWidth();
        this.HEIGHT = BLASTER_IMAGE.getHeight();
    }

    /**
     * Returns the bounding box of the hammer for collision detection.
     * If the hammer has been collected, it returns an off-screen bounding box.
     *
     * @return A {@link Rectangle} representing the hammer's bounding box.
     */
    public Rectangle getBoundingBox() {
        if (isCollected) return new Rectangle(-1000, -1000, 0, 0);
        return new Rectangle(X - WIDTH/2, Y - HEIGHT/2, WIDTH, HEIGHT);
    }

    /**
     * Draws the hammer on the screen if it has not been collected.
     */
    public void draw() {
        if (!isCollected) {
            BLASTER_IMAGE.draw(X, Y);
        }
    }

    /**
     * Marks the hammer as collected, removing it from the screen.
     */
    public void collect() {
        isCollected = true;
    }

    /**
     * Checks if the hammer has been collected.
     *
     * @return {@code true} if the hammer is collected, {@code false} otherwise.
     */
    public boolean isCollected() {
        return isCollected;
    }
}

