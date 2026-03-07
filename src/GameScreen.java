import bagel.*;
import java.util.Properties;

/**
 Abstract class representing a game screen in the application.
 Screens Home, GamePlay, GameEnd extend this class to share common functionality.
 */
public abstract class GameScreen {
    protected Image backgroundImage;    // Background image for the screen

    /**
     Updates the screen state and renders it.
     @param input The current user input.
     @return boolean Return true if the screen should transition to the next screen.
     */
    public abstract boolean update(Input input);

    /**
     Loads the background image from the properties file.
     * @param gameProps Properties file containing image paths.
     */
    protected void loadBackgroundImage(Properties gameProps) {
        this.backgroundImage = new Image(gameProps.getProperty("backgroundImage"));
    }

    /**
     * Draws the background image at the top-left corner of the screen.
     */
    protected void drawBackground() {
        backgroundImage.drawFromTopLeft(0, 0);
    }
}
