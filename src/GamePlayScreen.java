import bagel.*;
import bagel.Input;
import java.util.Properties;
import java.util.ArrayList;

/**
 * Represents the main gameplay screen where the player controls Mario.
 * This class manages game objects, updates their states, and handles game logic.
 */
public class GamePlayScreen extends GameScreen {
    private final Properties GAME_PROPS;

    // Game objects
    private Mario mario;
    private ArrayList<Barrel> barrels;   // Array of barrels in the game
    private ArrayList<Ladder> ladders;   // Array of ladders in the game
    private Hammer hammer;      // The hammer object that Mario can collect
    private Donkey donkey;      // Donkey Kong, the objective of the game
    private ArrayList<Platform> platforms; // Array of platforms in the game
    private ArrayList<Blaster> blasters; // Array of blasters
    private ArrayList<NormalMonkey> normalMonkeys; // Array of normal monkeys
    private ArrayList<IntelligentMonkey> intelligentMonkeys; // Array of intelligent monkeys
    // Frame tracking
    private int currFrame = 0;

    // Tracking the current level
    public int currentLevel = 1;

    // Game parameters
    private final int MAX_FRAMES;  // Maximum number of frames before game ends

    // Display text variables
    private final Font STATUS_FONT;
    private final int SCORE_X;
    private final int SCORE_Y;
    private static final String SCORE_MESSAGE = "SCORE ";
    private static final String TIME_MESSAGE = "Time Left ";

    private static final int TIME_DISPLAY_DIFF_Y = 30;
    private Score score;
    private boolean isGameOver = false; // Game over flag
    public static int startingLevel = 1;

    /**
     * Returns the player's current score.
     *
     * @return The player's score.
     */
    public int getScore() {
        return score.getScore();
    }

    /**
     *
     * @param level The level set by the user
     */
    public static void setStartingLevel(int level) {
        startingLevel = level;
    }

    /**
     * Calculates the remaining time left in seconds.
     *
     * @return The number of seconds remaining before the game ends.
     */
    public int getSecondsLeft() {
        return (MAX_FRAMES - currFrame) / 60;
    }

    /**
     *
     * @return The current level on which we are playing
     */
    public int getCurrentLevel() {
        return currentLevel;
    }

    /**
     *
     * @return Score object for carrying score from level 1 to level 2
     */
    public Score getScoreObject() {
        return this.score;
    }


    /**
     * Constructs the gameplay screen, loading resources and initializing game objects.
     *
     * @param gameProps  Properties file containing game settings.
     * @param level The level on which we are playing
     */
    public GamePlayScreen(Properties gameProps, int level, Score existingScore) {
        this.GAME_PROPS = gameProps;

        this.currentLevel = level;

        this.score = existingScore != null ? existingScore : new Score();

        // Load game parameters
        this.MAX_FRAMES = Integer.parseInt(gameProps.getProperty("gamePlay.maxFrames"));
        this.STATUS_FONT = new Font(
                gameProps.getProperty("font"),
                Integer.parseInt(gameProps.getProperty("gamePlay.score.fontSize"))
        );
        this.SCORE_X = Integer.parseInt(gameProps.getProperty("gamePlay.score.x"));
        this.SCORE_Y = Integer.parseInt(gameProps.getProperty("gamePlay.score.y"));
        loadBackgroundImage(gameProps);

        // Initialize game objects
        initializeGameObjects();
    }


    /**
     * Initializes game objects such as Mario, Donkey Kong, barrels, ladders, platforms, and the hammer.
     */
    private void initializeGameObjects() {
        // 1) Create Mario
        String mario_start = GAME_PROPS.getProperty("mario.level" + currentLevel);
        String[] mario_parts = mario_start.split(",");
        double marioStartX = Double.parseDouble(mario_parts[0].trim());
        double marioStartY = Double.parseDouble(mario_parts[1].trim());
        this.mario = new Mario(marioStartX, marioStartY);

        // 2) Create Donkey Kong
        String donkey_start = GAME_PROPS.getProperty("donkey.level" + currentLevel);
        String[] donkey_parts = donkey_start.split(",");
        double donkeyStartX = Double.parseDouble(donkey_parts[0].trim());
        double donkeyStartY = Double.parseDouble(donkey_parts[1].trim());
        this.donkey = new Donkey(donkeyStartX, donkeyStartY);

        // 3) Create the Barrels array
        this.barrels = new ArrayList<>();

        int barrelCount = Integer.parseInt(GAME_PROPS.getProperty("barrel.level" + currentLevel + ".count"));
        for (int i = 1; i <= barrelCount; i++) {
            String barrelData = GAME_PROPS.getProperty("barrel.level" + currentLevel + "." + i);
            if (barrelData != null) {
                String[] coords = barrelData.split(",");
                if (coords.length < 2) {
                    System.out.println("Warning: Incomplete data for barrel." + i);
                    continue; // Skip invalid entries
                }
                double barrelX = Double.parseDouble(coords[0]);
                double barrelY = Double.parseDouble(coords[1]);

                // Create barrel and add to ArrayList
                barrels.add(new Barrel(barrelX, barrelY));
            }
        }

        // 4) Create the Ladders array
        this.ladders = new ArrayList<>();
        int ladderCount = Integer.parseInt(GAME_PROPS.getProperty("ladder.level" + currentLevel + ".count"));
        for (int i = 1; i <= ladderCount; i++) {
            String ladderData = GAME_PROPS.getProperty("ladder.level" + currentLevel + "." + i);
            if (ladderData != null) {
                String[] coords = ladderData.split(",");
                if (coords.length < 2) {
                    System.out.println("Warning: Incomplete data for ladder." + i);
                    continue; // Skip invalid entries
                }
                double ladderX = Double.parseDouble(coords[0]);
                double ladderY = Double.parseDouble(coords[1]);

                ladders.add(new Ladder(ladderX, ladderY));
            }
        }

        // 5) Create the Platforms array
        this.platforms = new ArrayList<>();
        String platformData = GAME_PROPS.getProperty("platforms.level" + currentLevel);
        if (platformData != null && !platformData.isEmpty()) {
            String[] platformEntries = platformData.split(";");
            for (String entry : platformEntries) {
                String[] coords = entry.trim().split(",");
                if (coords.length < 2) {
                    System.out.println("Warning: Invalid platform entry -> " + entry);
                    continue; // Skip invalid entries
                }
                double x = Double.parseDouble(coords[0]);
                double y = Double.parseDouble(coords[1]);

                platforms.add(new Platform(x, y));
            }
        }

        // 6) Create Hammer
        String hammer_start = GAME_PROPS.getProperty("hammer.level" + currentLevel + ".1");
        String[] hammer_parts = hammer_start.split(",");
        double hammerStartX = Double.parseDouble(hammer_parts[0].trim());
        double hammerStartY = Double.parseDouble(hammer_parts[1].trim());
        this.hammer = new Hammer(hammerStartX, hammerStartY);

        if (currentLevel == 2) {

            // 7) Create Blaster
            this.blasters = new ArrayList<>();
            int blasterCount = Integer.parseInt(GAME_PROPS.getProperty("blaster.level2.count"));
            for (int i = 1; i <= blasterCount; i++) {
                String blasterData = GAME_PROPS.getProperty("blaster.level2." + i);
                String[] parts = blasterData.split(",");
                double x = Double.parseDouble(parts[0].trim());
                double y = Double.parseDouble(parts[1].trim());
                blasters.add(new Blaster(x, y));
            }

            // 8) Create Normal Monkeys
            this.normalMonkeys = new ArrayList<>();
            int monkeyCount = Integer.parseInt(GAME_PROPS.getProperty("normalMonkey.level2.count"));

            for (int i = 1; i <= monkeyCount; i++) {
                String monkeyData = GAME_PROPS.getProperty("normalMonkey.level2." + i);
                String[] parts = monkeyData.split(";");

                String[] position = parts[0].split(",");
                double x = Double.parseDouble(position[0].trim());
                double y = Double.parseDouble(position[1].trim());

                String direction = parts[1].trim();

                String route = parts[2];

                normalMonkeys.add(new NormalMonkey(x, y, direction, route));
            }

            // 9) Create Intelligent Monkeys
            this.intelligentMonkeys = new ArrayList<>();
            int intelliMonkeyCount = Integer.parseInt(GAME_PROPS.getProperty("intelligentMonkey.level2.count"));

            for (int i = 1; i <= intelliMonkeyCount; i++) {
                String monkeyData = GAME_PROPS.getProperty("intelligentMonkey.level2." + i);
                String[] parts = monkeyData.split(";");

                String[] position = parts[0].split(",");
                double x = Double.parseDouble(position[0].trim());
                double y = Double.parseDouble(position[1].trim());

                String direction = parts[1].trim();

                String route = parts[2];

                intelligentMonkeys.add(new IntelligentMonkey(x, y, direction, route));
            }
        }
    }

    /**
     * Updates game state each frame.
     *
     * @param input The current player input.
     * @return {@code true} if the game ends, {@code false} otherwise.
     */
    public boolean update(Input input) {
        currFrame++;

        // Draw background
        drawBackground();

        // 1) Draw and update platforms
        for (Platform platform : platforms) {
            if (platform != null) {
                platform.draw();
            }
        }

        // 2) Update ladders
        for (Ladder ladder : ladders) {
            if (ladder != null) {
                ladder.update(platforms);
            }
        }

        // 3) Update barrels
        for (Barrel barrel : barrels) {
            if (barrel == null) continue;
            mario.checkBarrelJumps(barrels, score);
            if (!barrel.isDestroyed() && mario.isTouchingBarrel(barrel)) {
                if (!mario.holdHammer()) {
                    isGameOver = true;
                } else {
                    barrel.destroy();
                    score.barrelsDestroyed();
                }
            }
            barrel.update(platforms);
        }

        // 4) Update normal monkeys
        if (normalMonkeys != null) {
            for (NormalMonkey monkey : normalMonkeys) {
                if (!monkey.isDestroyed() && mario.isTouchingNormMonkey(monkey)) {
                    if (!mario.holdHammer()) {
                        isGameOver = true;
                    } else {
                        monkey.destroy();
                        score.monkeysDestroyed();
                    }
                }
                monkey.update(platforms);
            }
        }

        // 5) Update intelligent monkeys, capable of shooting bananas
        if (intelligentMonkeys != null) {
            for (IntelligentMonkey monkey : intelligentMonkeys) {
                // Update the monkey (includes updating its bananas)
                monkey.update(platforms);

                // Check for collisions with monkey
                if (!monkey.isDestroyed() && mario.isTouchingIntelliMonkey(monkey)) {
                    if (!mario.holdHammer()) {
                        isGameOver = true;
                    } else {
                        monkey.destroy();
                        score.monkeysDestroyed();
                        // Also destroy all bananas from this monkey when the monkey is destroyed
                        for (Banana banana : monkey.getBananas()) {
                            banana.destroy();
                        }
                    }
                }

                // Check banana collisions - only check non-destroyed bananas
                for (Banana banana : monkey.getBananas()) {
                    if (!banana.isDestroyed() && mario.getBoundingBox().intersects(banana.getBoundingBox())) {
                        isGameOver = true;
                    }
                }
            }
        }


        // 6) Update blasters
        if (blasters != null) {
            for (Blaster blaster : blasters) {
                blaster.draw();
            }
        }

        //  7) Handle bullet collisions
        for (Bullet bullet : mario.getActiveBullets()) {
            if (bullet.isDestroyed()) continue;

            // a. Check collision with Donkey
            if (!donkey.isDead() && bullet.getBoundingBox().intersects(donkey.getBoundingBox())) {
                donkey.decreaseHealth();
                bullet.destroy();
                score.monkeysDestroyed();
                // Onto the next bullet
                continue;
            }

            // b. Check collision with normal monkeys
            for (NormalMonkey monkey : normalMonkeys) {
                if (!monkey.isDestroyed() && bullet.getBoundingBox().intersects(monkey.getBoundingBox())) {
                    monkey.destroy();
                    bullet.destroy();
                    score.monkeysDestroyed();
                    // Can stop checking here
                    break;
                }
            }

            // c. Check collision with intelligent monkeys
            for (IntelligentMonkey monkey : intelligentMonkeys) {
                if (!monkey.isDestroyed() && bullet.getBoundingBox().intersects(monkey.getBoundingBox())) {
                    monkey.destroy();
                    score.monkeysDestroyed();
                    bullet.destroy();

                    // When monkey is destroyed by a bullet, destroy all its bananas to prevent collision with Mario
                    for (Banana banana : monkey.getBananas()) {
                        banana.destroy();
                    }
                    break;
                }
            }



        }


        // 8) Check game time and donkey status
        if (checkingGameTime()) {
            isGameOver = true;
        }
        donkey.update(platforms);

        // 9) Draw hammer and donkey
        hammer.draw();
        donkey.draw();

        // 10) Update Mario
        mario.update(input, ladders, platforms, hammer, blasters);
        mario.updateBullets(platforms);

        // 12) Check if Mario reaches Donkey
        if (mario.hasReached(donkey) && !mario.holdHammer()) {
            isGameOver = true;
        }

        // 12) Display score and time left
        displayInfo();

        // 13) Return game state
        return isGameOver || isLevelCompleted();
    }

    /**
     * Displays the player's score & time left on the screen.
     */
    public void displayInfo() {
        STATUS_FONT.drawString(SCORE_MESSAGE + score.getScore(), SCORE_X, SCORE_Y);

        // Time left in seconds
        int secondsLeft = (MAX_FRAMES - currFrame) / 60;
        int TIME_X = SCORE_X;
        int TIME_Y = SCORE_Y + TIME_DISPLAY_DIFF_Y;
        STATUS_FONT.drawString(TIME_MESSAGE + secondsLeft, TIME_X, TIME_Y);

        // For level 2, display Donkey Kong health
        if (currentLevel == 2) {
            String[] healthCoords = GAME_PROPS.getProperty("gamePlay.donkeyhealth.coords").split(",");
            // App properties inverted the coordinates
            int HEALTH_X = Integer.parseInt(healthCoords[1]);
            int HEALTH_Y = Integer.parseInt(healthCoords[0]);
            STATUS_FONT.drawString("Health " + donkey.getHealth(), HEALTH_X, HEALTH_Y);

            // Display bullet count 30 pixels below the health display
            if (mario.holdBlaster()) {
                STATUS_FONT.drawString("Bullet " + mario.getBulletsRemaining(), HEALTH_X, HEALTH_Y + 30);
            } else {
                STATUS_FONT.drawString("Bullet 0", HEALTH_X, HEALTH_Y + 30);
            }
        }
    }

    /**
     * Checks whether the level is completed by determining if Mario has reached Donkey Kong
     * while holding a hammer. This serves as the game's winning condition.
     *
     * @return {@code true} if Mario reaches Donkey Kong while holding a hammer,
     *         indicating the level is completed; {@code false} otherwise.
     */
    public boolean isLevelCompleted() {
        return (mario.hasReached(donkey) && mario.holdHammer()) || donkey.isDead();
    }

    /**
     * Checks if the game has reached its time limit by comparing the current frame count
     * against the maximum allowed frames. If the limit is reached, the game may trigger
     * a timeout condition.
     *
     * @return {@code true} if the current frame count has reached or exceeded
     *         the maximum allowed frames, indicating the time limit has been reached;
     *         {@code false} otherwise.
     */
    public boolean checkingGameTime() {
        return currFrame >= MAX_FRAMES;
    }
}


