package graphgame;

/**
 * Entry point launcher class for the Function Wizard application.
 * <p>
 * Used to launch the JavaFX runtime cleanly without module-path issues when packaged as a JAR.
 * </p>
 */
public class Launcher {

    /**
     * Default constructor.
     */
    public Launcher() {
    }

    /**
     * Main entry point that delegates execution to {@link MainApp#main(String[])}.
     *
     * @param args command-line arguments passed to the application
     */
    public static void main(String[] args) { //to launch the game
        MainApp.main(args);
    }
}