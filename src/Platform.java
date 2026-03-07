/**
 * Represents a stationary platform in the game.
 * Platforms provide surfaces for Mario to walk on and interact with.
 */
public class Platform extends Static {

    /**
     * Constructs a platform at the specified position.
     *
     * @param startX The initial x-coordinate of the platform.
     * @param startY The initial y-coordinate of the platform.
     */
    public Platform(double startX, double startY) {
        super("res/platform.png", startX, startY);
    }

    // No need to override methods as the behavior from Static is sufficient
}
