import bagel.*;
import bagel.util.Rectangle;
import java.util.ArrayList;

/**
 * Abstract class representing enemy characters in the game.
 * Used as a parent class for enemy objects like Donkey, IntelligentMonkey, and NormalMonkey.
 */
public abstract class Enemy {
    public Image image;
    public double x;  // x position is typically constant for basic enemies
    public double y;        // y position can change due to gravity
    public double velocityY = 0;
    public double width;
    public double height;

    /**
     * Constructs an enemy at the specified position.
     *
     * @param imagePath The file path to the enemy image resource.
     * @param startX The initial x-coordinate.
     * @param startY The initial y-coordinate.
     */
    public Enemy(String imagePath, double startX, double startY) {
        this.image = new Image(imagePath);
        this.x = startX;
        this.y = startY;
        this.width = image.getWidth();
        this.height = image.getHeight();
    }

    /**
     * Updates the enemy's position, applies gravity, and checks for platform collisions.
     * This method should be implemented by each specific enemy type.
     *
     * @param platforms An array of platforms for collision detection.
     */
    public abstract void update(ArrayList<Platform> platforms);

    /**
     * Draws the enemy on the screen.
     */
    public void draw() {
        image.draw(x, y);
    }

    /**
     * Checks if the enemy is colliding with a given platform.
     *
     * @param platform The platform to check for collision.
     * @return {@code true} if the enemy is touching the platform, {@code false} otherwise.
     */
    protected boolean isTouchingPlatform(Platform platform) {
        return getBoundingBox().intersects(platform.getBoundingBox());
    }

    /**
     * Returns the enemy's bounding box for collision detection.
     *
     * @return A {@link Rectangle} representing the enemy's bounding box.
     */
    public Rectangle getBoundingBox() {
        return new Rectangle(
                x - (width / 2),
                y - (height / 2),
                width,
                height
        );
    }

    /**
     * Gets the x-coordinate of the enemy.
     *
     * @return The current x-coordinate.
     */
    public double getX() {
        return x;
    }

    /**
     * Gets the y-coordinate of the enemy.
     *
     * @return The current y-coordinate.
     */
    public double getY() {
        return y;
    }

    /**
     * Gets the width of the enemy.
     *
     * @return The width.
     */
    public double getWidth() {
        return width;
    }

    /**
     * Gets the height of the enemy.
     *
     * @return The height.
     */
    public double getHeight() {
        return height;
    }
}
