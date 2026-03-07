import bagel.*;
import bagel.util.Rectangle;
import java.util.ArrayList;

/**
 * Represents a barrel in the game, affected by gravity and platform collisions.
 * The barrel can be destroyed, at which point it will no longer be drawn or interact with the environment.
 */
public class Barrel extends Static {
    private double velocityY = 0;
    public boolean isDestroyed = false;

    /**
     * Constructs a new Barrel at the specified starting position.
     *
     * @param startX The initial x-coordinate of the barrel.
     * @param startY The initial y-coordinate of the barrel.
     */
    public Barrel(double startX, double startY) {
        super("res/barrel.png", startX, startY);
    }

    /**
     * Updates the barrel's position, applies gravity, checks for platform collisions,
     * and renders the barrel if it is not destroyed.
     *
     * @param platforms An array of platforms for collision detection.
     */
    public void update(ArrayList<Platform> platforms) {
        if (!isDestroyed) {
            // 1) Apply gravity
            velocityY += Physics.BARREL_GRAVITY;
            if (velocityY > Physics.BARREL_TERMINAL_VELOCITY) {
                velocityY = Physics.BARREL_TERMINAL_VELOCITY;
            }
            y += velocityY;

            // 2) Check for platform collisions
            for (Platform platform : platforms) {
                if (this.getBoundingBox().intersects(platform.getBoundingBox())) {
                    // Position the barrel on top of the platform
                    y = platform.getY() - (platform.getHeight() / 2) - (this.getHeight() / 2);
                    velocityY = 0; // Stop falling
                    break;
                }
            }

            // 3) Draw the barrel
            draw();
        }
    }

    /**
     * Overrides the draw method to only draw if not destroyed.
     */
    @Override
    public void draw() {
        if (!isDestroyed) {
            super.draw();
        }
    }

    /**
     * Overrides the getBoundingBox method to return an off-screen bounding box if destroyed.
     */
    @Override
    public Rectangle getBoundingBox() {
        if (isDestroyed) {
            return new Rectangle(-1000, -1000, 0, 0); // Off-screen if destroyed
        }
        return super.getBoundingBox();
    }

    /**
     * Marks the barrel as destroyed, preventing it from being drawn or updated.
     */
    public void destroy() {
        isDestroyed = true;
        System.out.println("Barrel destroyed!");
    }

    /**
     * Checks if the barrel has been destroyed.
     *
     * @return {@code true} if the barrel is destroyed, {@code false} otherwise.
     */
    public boolean isDestroyed() {
        return isDestroyed;
    }

    /**
     * Retrieves the barrel's image.
     *
     * @return An {@link Image} representing the barrel.
     */
    public Image getBarrelImage() {
        return this.image;
    }
}