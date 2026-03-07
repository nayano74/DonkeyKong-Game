import bagel.*;
import bagel.util.Rectangle;
import java.util.ArrayList;

/**
 * Represents a bullet shot by Mario.
 * Bullets travel horizontally in the direction Mario is facing.
 */
public class Bullet implements Throwable {
    private final Image BULLET_RIGHT = new Image("res/bullet_right.png");
    private final Image BULLET_LEFT = new Image("res/bullet_left.png");

    private static final double BULLET_SPEED = 3.8;
    private static final double MAX_DIST = 300;

    private double x;
    private final double y;
    private final boolean movingRight;
    private double distanceTravelled = 0;
    private boolean destroyed = false;

    /**
     * Constructs a new Bullet from Mario's position.
     *
     * @param startX       The x-coordinate to start from (Mario's center).
     * @param startY       The y-coordinate to start from (Mario's center).
     * @param facingRight  Direction Mario is facing when shot.
     */
    public Bullet(double startX, double startY, boolean facingRight) {
        this.x = startX;
        this.y = startY;
        this.movingRight = facingRight;
    }

    /**
     * Updates bullet position and handles collisions.
     *
     * @param platforms Platforms to check collision with.
     */
    public void update(ArrayList<Platform> platforms) {
        if (destroyed) return;

        // Move bullet horizontally
        double moveX = movingRight ? BULLET_SPEED : -BULLET_SPEED;
        x += moveX;
        distanceTravelled += Math.abs(moveX);

        // Destroy if bullet has travelled further than the maximum distance
        if (distanceTravelled > MAX_DIST || x < 0 || x > Window.getWidth()) {
            destroyed = true;
            return;
        }

        // If bullet touches platform or reaches the screen boundary, it is considered spent and will disappear.
        for (Platform platform : platforms) {
            if (getBoundingBox().intersects(platform.getBoundingBox())) {
                destroyed = true;
                return;
            }
        }

        // Draw the bullet factoring in direction
        draw();
    }

    /**
     * Draws the bullet.
     */
    public void draw() {
        if (!destroyed) {
            if (movingRight) {
                BULLET_RIGHT.draw(x, y);
            } else {
                BULLET_LEFT.draw(x, y);
            }
        }
    }

    /**
     * Gets the bounding box for the bullet.
     *
     * @return Rectangle representing bullet bounds.
     */
    public Rectangle getBoundingBox() {
        Image currentImage = movingRight ? BULLET_RIGHT : BULLET_LEFT;
        return new Rectangle(
                x - currentImage.getWidth() / 2,
                y - currentImage.getHeight() / 2,
                currentImage.getWidth(),
                currentImage.getHeight()
        );
    }

    /**
     * Checks whether the bullet is destroyed.
     *
     * @return true if destroyed, false otherwise.
     */
    public boolean isDestroyed() {
        return destroyed;
    }

    /**
     * Marks the bullet as destroyed.
     */
    public void destroy() {
        destroyed = true;
    }
}


