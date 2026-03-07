/**
 * Manages the scoring system for the Shadow Donkey Kong game.
 * Keeps record of points earned from jumping over barrels, destroying barrels,
 * and time remaining bonus points.
 */
public class Score {
    // Base score values for game actions
    private static final int BARREL_JUMP_POINTS = 30;
    private static final int BARREL_DESTROY_POINTS = 100;
    private static final int MONKEY_DESTROY_BONUS = 100;

    // Current player score
    private int score = 0;

    // Time bonus tracking
    private int timeRemainBonus = 3;

    /**
     * Constructs a new Score object with zero initial score.
     */
    public Score() {
        // Initialize with zero score
    }

    /**
     * Adds points for successfully jumping over a barrel.
     */
    public void jumpedBarrels() {
        score += BARREL_JUMP_POINTS;
    }

    /**
     * Adds points for destroying a barrel with the hammer.
     */
    public void barrelsDestroyed() {
        score += BARREL_DESTROY_POINTS;
    }

    /**
     * Adds bonus points for defeating Donkey Kong.
     * This would typically be called when the player completes a level.
     */
    public void monkeysDestroyed() {
        score += MONKEY_DESTROY_BONUS;
    }

    /**
     * Calculates and stores the time remaining bonus.
     *
     * @param secondsLeft The number of seconds remaining when the level is completed.
     */
    public void timeRemaining(int secondsLeft) {
        // For example, each second remaining could be worth 10 points
        this.timeRemainBonus = secondsLeft * 3;
    }

    /**
     * Calculates the total score including all bonuses.
     * @return The total score.
     */
    public int totalScore() {
        return score + timeRemainBonus;
    }

    /**
     * Resets the score back to zero.
     * Useful when starting a new game or level.
     */
    public void resetScore() {
        score = 0;
        timeRemainBonus = 0;
    }

    /**
     * Adds bonus points to the score.
     * @param points The amount of bonus points to add.
     */
    public void bonusPoints(int points) {
        score += points;
    }

    /**
     * Gets the current score without bonuses.
     * @return The current base score.
     */
    public int getScore() {
        return score;
    }

    /**
     * Gets the time remaining bonus.
     * @return The time bonus points.
     */
    public int getTimeBonus() {
        return timeRemainBonus;
    }

    public void setScore(int score) {
        this.score = score;
    }
}
