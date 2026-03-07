import java.util.ArrayList;
import bagel.*;
import bagel.util.Rectangle;

/**
 * Represents Intelligent Monkey in the game, affected by gravity and platform collisions.
 * The Intelligent Monkey object moves downward due to gravity and lands on platforms when applicable.
 * It can also shoot bananas in the direction it is facing.
 */
public class IntelligentMonkey extends Enemy {
    private final Image MONKEY_RIGHT_IMAGE = new Image("res/intelli_monkey_right.png");
    private final Image MONKEY_LEFT_IMAGE = new Image("res/intelli_monkey_left.png");

    private static final double MOVE_SPEED = 0.5;
    private static final int SHOOT_INTERVAL = 300; // 5 seconds at 60 FPS (bagel property)

    // For tracking the movement pattern
    private int[] routeDistances;
    private int currentRouteIndex = 0;
    private double distanceTraveled = 0;
    private boolean movingRight;
    private double startingX;
    private Platform currentPlatform;
    private boolean isDestroyed = false;

    // Banana shooting
    private ArrayList<Banana> bananas = new ArrayList<>();
    private int shootCooldown = 0;

    public ArrayList<IntelligentMonkey> destroyedIntellMonkeys = new ArrayList<>();

    /**
     * Constructs a new Intelligent Monkey at the specified starting position with a starting direction and route.
     *
     * @param startX The initial x-coordinate of the monkey.
     * @param startY The initial y-coordinate of the monkey.
     * @param direction The initial direction in which the monkey is facing.
     * @param route The movement route defined as distances to travel.
     */
    public IntelligentMonkey(double startX, double startY, String direction, String route) {
        super("res/intelli_monkey_right.png", startX, startY);
        this.startingX = startX;
        this.movingRight = direction.equals("right");

        // Set initial image based on direction
        this.image = movingRight ? MONKEY_RIGHT_IMAGE : MONKEY_LEFT_IMAGE;

        // Parse the route string into distances
        String[] distanceStrings = route.split(",");
        routeDistances = new int[distanceStrings.length];
        for (int i = 0; i < distanceStrings.length; i++) {
            routeDistances[i] = Integer.parseInt(distanceStrings[i]);
        }
    }

    /**
     * Updates the Intelligent Monkey's position, shoots bananas at intervals,
     * and updates all existing bananas.
     *
     * @param platforms An array of platforms the monkey can land on.
     */
    @Override
    public void update(ArrayList<Platform> platforms) {
        if (isDestroyed) return;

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

            // Handle banana shooting (only when on platform)
            shootCooldown--;
            if (shootCooldown <= 0) {
                shootBanana();
                shootCooldown = SHOOT_INTERVAL;
            }
        }

        // Draw the monkey
        draw();

        // Update all bananas
        ArrayList<Banana> bananasToRemove = new ArrayList<>();
        for (Banana banana : bananas) {
            banana.update(platforms);
            if (banana.isDestroyed()) {
                bananasToRemove.add(banana);
            }
        }

        bananas.removeAll(bananasToRemove);
    }

    /**
     * Handles the monkey's collision with platforms.
     * If the monkey lands on a platform, the vertical velocity is reset to zero.
     *
     * @param platforms An array of platforms on which the monkey may land.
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
     * Checks if the monkey has landed on a platform.
     *
     * @return {@code true} if the monkey is on a platform, {@code false} otherwise.
     */
    private boolean isOnPlatform() {
        return currentPlatform != null;
    }

    /**
     * Check if the new position would cause the monkey to fall off the platform
     *
     * @param newX The potential new x-position
     * @param platform The platform the monkey is currently on
     * @return {@code true} if the monkey would fall off, {@code false} otherwise.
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
     * Updates the monkey's position horizontally according to its route and platform position.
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
        if (newX - width / 2 < 0 || newX + width / 2 > Window.getWidth()) {
            // Reverse direction and move to next route step
            movingRight = !movingRight;
            currentRouteIndex = (currentRouteIndex + 1) % routeDistances.length;
            distanceTraveled = 0;
            image = movingRight ? MONKEY_RIGHT_IMAGE : MONKEY_LEFT_IMAGE;
            return;
        }

        // Check if would fall off platform
        if (wouldFallOffPlatform(newX, currentPlatform)) {
            // Reverse direction and move to next route step
            movingRight = !movingRight;
            currentRouteIndex = (currentRouteIndex + 1) % routeDistances.length;
            distanceTraveled = 0;
            image = movingRight ? MONKEY_RIGHT_IMAGE : MONKEY_LEFT_IMAGE;
            return;
        }

        // Check if completed current route segment
        distanceTraveled += MOVE_SPEED;
        if (distanceTraveled >= currentDistance) {
            // Move to next route segment
            movingRight = !movingRight;
            currentRouteIndex = (currentRouteIndex + 1) % routeDistances.length;
            distanceTraveled = 0;
            image = movingRight ? MONKEY_RIGHT_IMAGE : MONKEY_LEFT_IMAGE;
        }

        // Update position
        x = newX;
    }

    /**
     * Creates a new banana projectile and adds it to the list of active bananas.
     * The banana is shot in the direction the monkey is facing.
     */
    public void shootBanana() {
        double bananaStartX = movingRight ? x + width/2 : x - width/2; // Start at monkey's side based on direction
        bananas.add(new Banana(bananaStartX, y, movingRight));
    }

    /**
     * Gets the list of active bananas shot by this monkey.
     *
     * @return The ArrayList of Banana objects.
     */
    public ArrayList<Banana> getBananas() {
        return bananas;
    }

    /**
     * Draws the monkey on the screen if it's not destroyed.
     */
    @Override
    public void draw() {
        if (!isDestroyed) {
            image.draw(x, y);
        }
    }

    /**
     * Marks the monkey as destroyed, preventing it from being drawn or updated.
     */
    public void destroy() {
        isDestroyed = true;
    }

    /**
     * Checks if the monkey has been destroyed.
     *
     * @return {@code true} if the monkey is destroyed, {@code false} otherwise.
     */
    public boolean isDestroyed() {
        return isDestroyed;
    }

    /**
     * Gets the bounding box for collision detection.
     * Returns an off-screen box if the monkey is destroyed.
     *
     * @return A Rectangle representing the monkey's bounds.
     */
    @Override
    public Rectangle getBoundingBox() {
        if (isDestroyed) {
            return new Rectangle(-1000, -1000, 0, 0); // Off-screen if destroyed
        }
        return super.getBoundingBox();
    }
}

