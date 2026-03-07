import bagel.*;
import bagel.util.Rectangle;

/**
 * Abstract class representing static game objects that don't move horizontally.
 * Used as a parent class for game objects like Platforms, Ladders, and Barrels.
 */
public abstract class Static {
    protected final Image image;
    protected final double x;  // x position is constant for static objects
    protected double y;        // y position can change due to gravity for some static objects
    protected double width;
    protected double height;

    /**
     * Constructs a static game object at the specified position.
     *
     * @param imageRes The file path to the image resource.
     * @param startX The initial x-coordinate.
     * @param startY The initial y-coordinate.
     */
    public Static(String imageRes, double startX, double startY) {
        this.image = new Image(imageRes);
        this.x = startX;
        this.y = startY;
        this.width = image.getWidth();
        this.height = image.getHeight();
    }

    /**
     * Draws the static object on the screen.
     */
    public void draw() {
        image.draw(x, y);
    }

    /**
     * Returns the bounding box of the static object for collision detection.
     *
     * @return A {@link Rectangle} representing the object's bounding box.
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
     * Gets the x-coordinate of the static object.
     *
     * @return The current x-coordinate.
     */
    public double getX() {
        return x;
    }

    /**
     * Gets the y-coordinate of the static object.
     *
     * @return The current y-coordinate.
     */
    public double getY() {
        return y;
    }

    /**
     * Gets the width of the static object.
     *
     * @return The width.
     */
    public double getWidth() {
        return width;
    }

    /**
     * Gets the height of the static object.
     *
     * @return The height.
     */
    public double getHeight() {
        return height;
    }
}