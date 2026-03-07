import java.util.ArrayList;

/**
 * Represents Donkey Kong in the game, affected by gravity and platform collisions.
 * The Donkey object moves downward due to gravity and lands on platforms when applicable.
 */
public class Donkey extends Enemy {

    // Starting health
    private int health = 5;
    /**
     * Constructs a new Donkey at the specified starting position.
     *
     * @param startX The initial x-coordinate of Donkey.
     * @param startY The initial y-coordinate of Donkey.
     */
    public Donkey(double startX, double startY) {
        super("res/donkey_kong.png", startX, startY);
    }

    /**
     * Updates Donkey's position by applying gravity and checking for platform collisions.
     * If Donkey lands on a platform, the velocity is reset to zero.
     *
     * @param platforms An array of platforms Donkey can land on.
     */
    @Override
    public void update(ArrayList<Platform> platforms) {
        // Apply gravity
        velocityY += Physics.DONKEY_GRAVITY;
        y += velocityY;
        if (velocityY > Physics.DONKEY_TERMINAL_VELOCITY) {
            velocityY = Physics.DONKEY_TERMINAL_VELOCITY;
        }

        // Check for platform collisions
        for (Platform platform : platforms) {
            if (isTouchingPlatform(platform)) {
                // Position Donkey on top of the platform
                y = platform.getY() - (platform.getHeight() / 2) - (this.getHeight() / 2);
                velocityY = 0; // Stop downward movement
                break;
            }
        }

        // Draw Donkey
        draw();
    }

    /**
     * Decreases Donkey's health by 1, if it is above 0.
     * Does nothing if health is already 0.
     */
    public void decreaseHealth() {
        if (health > 0) {
            health--;
        }
    }

    /**
     * Checks whether Donkey has no remaining health.
     *
     * @return {@code true} if Donkey's health is 0 or below; {@code false} otherwise.
     */
    public boolean isDead() {
        return health <= 0;
    }

    /**
     * Retrieves the current health value of Donkey.
     *
     * @return The current health as an integer.
     */
    public int getHealth() {
        return health;
    }
}