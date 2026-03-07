import java.util.ArrayList;
import bagel.*;
import bagel.util.Rectangle;

/**
 * Represents Normal Monkey in the game, affected by gravity and platform collisions.
 * The Normal Monkey object moves downward due to gravity and lands on platforms when applicable.
 */
public class NormalMonkey extends Enemy {
    private final Image MONKEY_RIGHT_IMAGE = new Image("res/normal_monkey_right.png");
    private final Image MONKEY_LEFT_IMAGE = new Image("res/normal_monkey_left.png");

    private static final double MOVE_SPEED = 0.5;

    // For tracking the movement pattern
    private int[] routeDistances;
    private int currentRouteIndex = 0;
    private double distanceTraveled = 0;
    private boolean movingRight;
    private double startingX;
    private Platform currentPlatform;
    public boolean monkIsDestroyed = false;

    /**
     * Constructs a new Normal Monkey at the specified starting position with a starting direction and route.
     *
     * @param startX The initial x-coordinate of Donkey.
     * @param startY The initial y-coordinate of Donkey.
     * @param direction The initial direction in which Normal Monkey is facing.
     */
    public NormalMonkey(double startX, double startY, String direction, String route) {
        super("res/normal_monkey_right.png", startX, startY);
        this.startingX = startX;
        this.movingRight = direction.equals("right");

        // Parse the route string into distances
        String[] distanceStrings = route.split(",");
        routeDistances = new int[distanceStrings.length];
        for (int i = 0; i < distanceStrings.length; i++) {
            routeDistances[i] = Integer.parseInt(distanceStrings[i]);
        }
    }

    /**
     * Updates Normal Monkey's position by applying gravity, checking for platform collisions, and moving horizontally
     * according to it's route and designated platform.
     *
     * @param platforms An array of platforms Donkey can land on.
     */
    @Override
    public void update(ArrayList<Platform> platforms) {
        if (!monkIsDestroyed) {
            // Apply gravity first
            velocityY += Physics.DONKEY_GRAVITY;
            if (velocityY > Physics.DONKEY_TERMINAL_VELOCITY) {
                velocityY = Physics.DONKEY_TERMINAL_VELOCITY;
            }
            y += velocityY;

            // Check for platform collision
            checkPlatformCollision(platforms);

            // Only move horizontally when on a platform
            if (isOnPlatform()) {
                moveHorizontally();
            }

            // Draw the monkey
            draw();
        }
    }

    /**
     * Handles Normal Monkey's collision with platform.
     * If Donkey lands on a platform, the velocity is reset to zero.
     *
     * @param platforms An array of platforms on which Normal Monkey's may land.
     */
    private void checkPlatformCollision(ArrayList<Platform> platforms) {
        currentPlatform = null;
        for (Platform platform : platforms) {
            if (getBoundingBox().intersects(platform.getBoundingBox())) {
                // Check if we're falling onto the platform (coming from above)
                if (velocityY > 0) {
                    y = platform.getY() - platform.getHeight() / 2 - height / 2;
                    velocityY = 0;
                    currentPlatform = platform;
                    break;
                }
            }
        }
    }

    /**
     * Checks if Normal Monkey has landed on platform.
     *
     * @return {@code true} if Normal Monkey is on platform, {@code false} otherwise.
     */
    private boolean isOnPlatform() {
        return currentPlatform != null;
    }

    /**
     * Check if the new position would cause the monkey to fall off the platform
     *
     * @return {@code true} if Normal Monkey's is about to fall off, {@code false} otherwise.
     */
    private boolean wouldFallOffPlatform(double newX, Platform platform) {
        // Obtain left- and right-most edge of monkey and platform
        double monkeyLeftEdge = newX - width / 2;
        double monkeyRightEdge = newX + width / 2;
        double platformLeftEdge = platform.getX() - platform.getWidth() / 2;
        double platformRightEdge = platform.getX() + platform.getWidth() / 2;

        return monkeyLeftEdge < platformLeftEdge || monkeyRightEdge > platformRightEdge;
    }

    /**
     * Updates Normal Monkey's position horizontally in relation to his route and position on platform..
     */
    private void moveHorizontally() {
        if (currentPlatform == null) return;

        int currentDistance = routeDistances[currentRouteIndex];
        double newX = x;

        // Calculate potential new position
        if (movingRight) {
            newX = x + MOVE_SPEED;
        } else {
            newX = x - MOVE_SPEED;
        }

        // Check screen boundaries
        if (newX - width/2 < 0 || newX + width/2 > Window.getWidth()) {
            // Reverse direction and move to next route step
            movingRight = !movingRight;
            currentRouteIndex = (currentRouteIndex + 1) % routeDistances.length;
            distanceTraveled = 0;
            return;
        }

        // Check if would fall off platform
        if (wouldFallOffPlatform(newX, currentPlatform)) {
            // Reverse direction and move to next route step
            movingRight = !movingRight;
            currentRouteIndex = (currentRouteIndex + 1) % routeDistances.length;
            distanceTraveled = 0;
            return;
        }

        // Check if completed current route segment
        distanceTraveled += MOVE_SPEED;
        if (distanceTraveled >= currentDistance) {
            // Move to next route segment
            movingRight = !movingRight;
            currentRouteIndex = (currentRouteIndex + 1) % routeDistances.length;
            distanceTraveled = 0;
        }

        // Update position and image based on direction
        x = newX;
        image = movingRight ? MONKEY_RIGHT_IMAGE : MONKEY_LEFT_IMAGE;
    }

    /**
     * Draws Normal Monkey on the screen.
     */
    @Override
    public void draw() {
        if (!monkIsDestroyed) {
            image.draw(x, y);
        }
    }

    /**
     * Marks the barrel as destroyed, preventing it from being drawn or updated.
     */
    public void destroy() {
        monkIsDestroyed = true;
        System.out.println("Barrel destroyed!");
    }

    /**
     * Checks if the barrel has been destroyed.
     *
     * @return {@code true} if the barrel is destroyed, {@code false} otherwise.
     */
    public boolean isDestroyed() {
        return monkIsDestroyed;
    }

    /**
     * Overrides the getBoundingBox method to return an off-screen bounding box if destroyed.
     */
    @Override
    public Rectangle getBoundingBox() {
        if (monkIsDestroyed) {
            return new Rectangle(-1000, -1000, 0, 0); // Off-screen if destroyed
        }
        return super.getBoundingBox();
    }

}

