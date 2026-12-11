package graphgame;

import graphgame.game.LevelManager;
import graphgame.math.CoordinateMapper;
import graphgame.math.ExpressionParser;
import graphgame.math.MathFunction;
import graphgame.model.GridEntity;
import graphgame.model.Obstacle;
import graphgame.model.Portal;
import graphgame.model.Target;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Main JavaFX application class for the <b>Function Wizard</b> math puzzle game.
 * <p>
 * Manages the user interface (stage selector, formula input field, control buttons),
 * the 60-FPS {@link AnimationTimer} game loop, laser path simulation, collision handling,
 * screen shake effects, audio playback, and Cartesian canvas rendering.
 * </p>
 */
public class MainApp extends Application {
    /** Canvas width in pixels. */
    private static final double WIDTH = 900;  //canvas width in pixels
    /** Canvas height in pixels. */
    private static final double HEIGHT = 600; //canvas height in pixels
    /** Pixels per mathematical unit (45px = 1 unit, spanning -10 to +10 on X-axis). */
    private static final double SCALE = 45.0; // 45px = 1 unit (-10 to +10 on X axis)

    private final CoordinateMapper mapper = new CoordinateMapper(WIDTH, HEIGHT, SCALE); //converter used for all drawing
    private final LevelManager levelManager = new LevelManager();   //level holder
    private final List<double[]> laserTrail = new ArrayList<>();    //point (x, y) that laser passed through

    private MathFunction currentFunction;   //the formula player fire
    private double currentX = -10.0;        //laser's current x-axis position
    private double portalYOffset = 0.0;     //vertical shift added after warping through portal
    private boolean isFiring = false;       //is laser currently traveling
    private long lastNanoTime = 0;          //time stamp for the previous frame

    // Screen Shake & Audio Control
    private double shakeIntensity = 0.0;    //screen shaking intensity decay to 0 eventually
    private long lastHitSoundTime = 0;      //when the hit sound last played

    // UI Components
    private Label statusLabel;    //text message at the top
    private ComboBox<String> stageSelector; //stage choosing box
    private TextField formulaInput;         //box where player type formula
    private Button nextLevelBtn;            //next stage button

    // MediaPlayer Pool for clean hit sound effects
    private final List<MediaPlayer> hitPlayers = new ArrayList<>(); //pool os player so sound can overlap
    private int hitPlayerIndex = 0;   //which pooled player to use next

    /**
     * Default constructor invoked by the JavaFX runtime.
     */
    public MainApp() {
    }

    /**
     * Initializes the primary JavaFX stage, HUD controls, drawing canvas, and main animation loop.
     *
     * @param stage the primary window stage provided by JavaFX
     */
    @Override
    public void start(Stage stage) {    //main window
        loadSounds();   //load sound effect

        Canvas canvas = new Canvas(WIDTH, HEIGHT);          //create a drawing surface
        GraphicsContext gc = canvas.getGraphicsContext2D(); //get its drawing pen

        // Top HUD Bar
        stageSelector = new ComboBox<>();   //create stage selector box
        for (int i = 1; i <= levelManager.getMaxLevels(); i++) {    //add stage 1 to stage 10 to stage selector box
            stageSelector.getItems().add("Stage " + i);
        }
        stageSelector.getSelectionModel().select(0);    //select stage 1
        stageSelector.setStyle("-fx-font-weight: bold; -fx-background-color: #313244; -fx-text-fill: white;"); //styling
        stageSelector.setOnAction(e -> {           //when user pick stage
            int selected = stageSelector.getSelectionModel().getSelectedIndex() + 1; //index 0 to 9 add by 1
            levelManager.loadLevel(selected);   //set level and get object to entities
            resetCurrentLevel(); //clear laser and refresh hint text
        });

        statusLabel = new Label(levelManager.getLevelHint()); //top box with hint at that level
        statusLabel.setStyle("-fx-text-fill: #cdd6f4; -fx-font-size: 14px;");  //styling for above box

        HBox topBar = new HBox(20, stageSelector, statusLabel); //Horizontal rows with 20 pixels gap
        topBar.setPadding(new Insets(12));  //12 pixels apart from all side
        topBar.setAlignment(Pos.CENTER_LEFT);               //set position of top bar
        topBar.setStyle("-fx-background-color: #181825;");  //styling

        // Bottom Controls
        Label yEquals = new Label("f(x) = "); //bottom box f(x) =
        yEquals.setStyle("-fx-text-fill: #89dceb; -fx-font-size: 18px; -fx-font-weight: bold;"); //styling for f(x) =

        formulaInput = new TextField("0.5*x + 1");  //box for typing formula
        formulaInput.setPrefWidth(260);             //set width of the box
        formulaInput.setStyle("-fx-font-size: 15px; -fx-background-color: #313244; -fx-text-fill: white;"); //styling for the fox

        Button fireBtn = new Button("FIRE LASER");  //fire button at the bottom
        fireBtn.setStyle("-fx-background-color: #a6e3a1; -fx-text-fill: #11111b; -fx-font-weight: bold; -fx-font-size: 14px;"); //set styling for the button

        Button resetBtn = new Button("Reset");      //reset button
        resetBtn.setStyle("-fx-background-color: #f38ba8; -fx-text-fill: #11111b; -fx-font-weight: bold; -fx-font-size: 14px;");  //set styling for reset button

        nextLevelBtn = new Button("Next Stage >>"); //next button
        nextLevelBtn.setDisable(true);                   //set to disable until the level is cleared
        nextLevelBtn.setStyle("-fx-background-color: #89b4fa; -fx-text-fill: #11111b; -fx-font-weight: bold; -fx-font-size: 14px;");  //set styling

        fireBtn.setOnAction(e -> fireLaser());          //if fire button is click then fireLaser()
        formulaInput.setOnAction(e -> fireLaser());     //when press enter to the formula box then fireLaser()
        resetBtn.setOnAction(e -> resetCurrentLevel()); //If reset button is clicked then call resetCurrentlevel()

        nextLevelBtn.setOnAction(e -> {          //If next level button is clicked
            int next = levelManager.getCurrentLevel() + 1;  //next = current level + 1
            if (next <= levelManager.getMaxLevels()) {      //If next <= max level possible then stage selector change to next level -> LoadLevel
                stageSelector.getSelectionModel().select(next - 1);
            }
        });

        HBox controlBar = new HBox(12, yEquals, formulaInput, fireBtn, resetBtn, nextLevelBtn); //create Horizontal box below which contain all these button with 12 pixels gap
        controlBar.setPadding(new Insets(12));  //this box is apart from all side 12 pixels
        controlBar.setAlignment(Pos.CENTER);                    //set this box to center
        controlBar.setStyle("-fx-background-color: #181825;");  //styling for this horizontal box

        VBox root = new VBox(topBar, new BorderPane(canvas), controlBar);   //create a vertical box with topbar, canvas in the middle and control bar at the bottom

        AnimationTimer gameLoop = new AnimationTimer() {    //make code run 60 frame per sec
            @Override
            public void handle(long now) { //at now do code below
                if (lastNanoTime == 0) {   //If last stamp frame is 0 change to now
                    lastNanoTime = now;
                    return;
                }
                double deltaTime = (now - lastNanoTime) / 1000000000.0; //delta time in second unit how long is 1 frame
                lastNanoTime = now; //make last stamp to now

                update(deltaTime);  //update with how long the time have passed
                render(gc);         //draw canvas
            }
        };
        gameLoop.start(); //start game loop

        stage.setTitle("Function Wizard"); //name of the game on the top right
        stage.setScene(new Scene(root));   //put everything in stage
        stage.setResizable(false);  //fix window size can not full screen  or resize
        stage.show();               //show all the element above
    }

    /**
     * Loads the hit sound effect from resources into a pool of {@link MediaPlayer} instances
     * to allow overlapping audio playback on rapid target hits.
     */
    private void loadSounds() { //Load sound effect from resource
        try {
            URL hitUrl = getClass().getResource("/hit.wav");    //Find this url from resource
            if (hitUrl != null) {   //If found the url
                Media hitMedia = new Media(hitUrl.toExternalForm());  //create Media from the url
                for (int i = 0; i < 3; i++) {   //create 3 player so quick hit can overlap
                    MediaPlayer player = new MediaPlayer(hitMedia);   //crate player from Media can be play set rewind etc...
                    player.setVolume(0.8);      //set sound volume to 80 percent
                    hitPlayers.add(player);     //add it to hit player
                }
            } else {
                System.out.println("Warning: hit.wav not found in resources!"); //If the url can not be found
            }
        } catch (Exception e) { //Anything that went wrong print error
            e.printStackTrace();
        }
    }

    /**
     * Plays the next available pooled hit sound effect with a 100ms cooldown debounce.
     */
    private void playHitSound() {   //play hit sound
        if (hitPlayers.isEmpty()) return;   //If there is sound effect do nothing

        long now = System.currentTimeMillis();      //current time in millisecond
        if (now - lastHitSoundTime < 100) return;   //Too soon after the last one do nothing
        lastHitSoundTime = now;                     //set last hit sound to now

        MediaPlayer player = hitPlayers.get(hitPlayerIndex);        //pick MediaPlayer
        hitPlayerIndex = (hitPlayerIndex + 1) % hitPlayers.size();  //Cycle 0,1,2,0,1,2,...

        player.stop();  //stop if it is still playing
        player.seek(Duration.ZERO); //rewind to the start
        player.play();              //play the sound effect
    }

    /**
     * Parses the player's formula text via {@link ExpressionParser#parse(String)}, resets
     * target/portal states for the current run, and initiates laser firing from {@code x = -10.0}.
     */
    private void fireLaser() {  //fire laser function
        try {
            currentFunction = ExpressionParser.parse(formulaInput.getText()); //change text to function
            for (GridEntity entity : levelManager.getEntities()) {      //For entity in current level
                if (entity instanceof Target t) t.setHit(false);        //If entity is Target set to not hit
                if (entity instanceof Portal p) p.setTriggered(false);  //If entity is portal set used to not used yet
            }
            laserTrail.clear();     //clear all the laser trail
            currentX = -10.0;       //set current to x-axis to -10
            portalYOffset = 0.0;    //set offset when traveling through portal to 0.0
            isFiring = true;        //set Firing to already fired
            nextLevelBtn.setDisable(true);  //Disable next stage button
            statusLabel.setText("Firing: y = " + formulaInput.getText());   //change status label with input formula
        } catch (Exception ex) {    //Parser threw error
            statusLabel.setText("Syntax Error: " + ex.getMessage());
        }
    }

    /**
     * Stops the active laser, clears the trail, and reloads the current stage to its initial state.
     */
    private void resetCurrentLevel() {  //reset al the value to original state
        isFiring = false;       //set firing to false not shoot yet
        laserTrail.clear();     //clear all the trace of laser
        portalYOffset = 0.0;    //set portal offset to normal
        nextLevelBtn.setDisable(true);  //disable next stage button
        levelManager.loadLevel(levelManager.getCurrentLevel()); //load current level
        statusLabel.setText(levelManager.getLevelHint());       //set get hint to current level
    }

    /**
     * Advances simulation logic by one frame: updates screen shake decay, animates all
     * {@link GridEntity} objects polymorphically, steps the laser curve, and resolves collisions.
     *
     * @param deltaTime elapsed time since the previous frame in seconds
     */
    private void update(double deltaTime) { //1 frame
        if (shakeIntensity > 0) {   //If shake Intensity > 0 gradually reduce it
            shakeIntensity = Math.max(0, shakeIntensity - deltaTime * 25.0);
        }

        // Polymorphic update across all entities (MovingTarget, Portal spin, etc.)
        for (GridEntity entity : levelManager.getEntities()) {  //For entity in entities update according to its class
            entity.update(deltaTime);
        }

        if (!isFiring || currentFunction == null) return;   //If not firing and current function is null return

        for (int step = 0; step < 6; step++) {  //move laser small step per frame
            double rawY = currentFunction.evaluate(currentX);       //set rawY to f(x) at x
            if (Double.isNaN(rawY) || Double.isInfinite(rawY)) {    //If rawY is not number or is infinity then currentX move
                currentX += 0.03;
                continue;
            }

            double y = rawY + portalYOffset;            //y position if there is any portal shift
            laserTrail.add(new double[]{currentX, y});  //recoding this position to laser trail

            // Polymorphic collision check
            for (GridEntity entity : levelManager.getEntities()) {  //Test laser tip against all object
                if (entity.checkCollision(currentX, y)) {   //If there is collision
                    if (entity instanceof Obstacle) {       //If entity is obstacle check isFiring to false, shake the screen and set title to warn that there is a crash
                        isFiring = false;
                        shakeIntensity = 8.0;
                        statusLabel.setText("CRASHED into obstacle! Adjust your equation.");
                        return;
                    } else if (entity instanceof Target target && !target.isHit()) {    //If entity is Target and Have not been hit set to being hit and shake the screen
                        target.setHit(true);
                        shakeIntensity = 4.5;
                        playHitSound();
                    } else if (entity instanceof Portal portal && portal.isEntry() && !portal.isTriggered() && portal.getLinkedPortal() != null) { //If entity is entry portal and portal have not been used and there is an exit portal
                        portal.setTriggered(true);                  //set portal to be used
                        Portal exit = portal.getLinkedPortal();     //get exit portal

                        // Shift laser height to match the Exit Portal's Y-height
                        double exitRawY = currentFunction.evaluate(exit.getMathX()); //evaluate (x) from the position of exit
                        portalYOffset = exit.getMathY() - exitRawY; //set offset to be the different between entry portal and exit portal y-axis

                        // Jump X forward if exit portal is further right, and insert NaN break
                        if (exit.getMathX() > currentX) {   //get x-axis position from exit portal
                            currentX = exit.getMathX();
                        }
                        laserTrail.add(new double[]{currentX, Double.NaN}); //add to laser trail but set y to not a number so program do not draw line between portal warp
                        playHitSound(); //play hit sound effect
                        break;          //break
                    }
                }
            }

            currentX += 0.03;   //step currentX
            if (currentX > 10.0) {  //If currentX is out of bound
                isFiring = false;   //set isFiring to false
                if (levelManager.areAllTargetsHit()) {  //check if all target is hit
                    if (levelManager.getCurrentLevel() < levelManager.getMaxLevels()) { //if current level strictly less than max level
                        statusLabel.setText("STAGE CLEARED! Click 'Next Stage >>'");    //set top bar text
                        nextLevelBtn.setDisable(false);                                 //make next stage button usable
                    } else {
                        statusLabel.setText("GRAND CHAMPION! All 10 Stages Cleared!");  //If the current stage is max stage set to win text
                    }
                } else {
                    statusLabel.setText("Missed targets! Tweak your formula and fire again."); //If not all target hit set to this text
                }
                return;
            }
        }
    }

    /**
     * Renders the background, coordinate grid, axes, all {@link GridEntity} objects,
     * and the glowing dual-layer laser path onto the canvas.
     *
     * @param gc the {@link GraphicsContext} of the game canvas
     */
    private void render(GraphicsContext gc) {   //canvas rendering
        gc.save();  //save the shaking transition
        if (shakeIntensity > 0) { //In case shakeIntensity > 0
            double dx = (Math.random() - 0.5) * shakeIntensity * 2; //how screen shake in x-axis
            double dy = (Math.random() - 0.5) * shakeIntensity * 2; //how screen change in y-axis
            gc.translate(dx, dy);   //shake the screen with dx and dy
        }

        // Dark background
        gc.setFill(Color.web("#11111b"));   //Background color
        gc.fillRect(0, 0, WIDTH, HEIGHT);       //Fill the entire canvas

        // Grid lines
        gc.setStroke(Color.web("#1e1e2e")); //set the color of grid line
        gc.setLineWidth(1);   //set grid line width to 1
        for (int x = -10; x <= 10; x++) {         //vertical grid line
            double sx = mapper.toScreenX(x);      //change math unit to unit in pixel
            gc.strokeLine(sx, 0, sx, HEIGHT); //vertical line at sx
        }
        for (int y = -6; y <= 6; y++) {           //horizontal grid line
            double sy = mapper.toScreenY(y);      //change math unit to unit in pixel
            gc.strokeLine(0, sy, WIDTH, sy);  //horizontal line at sy
        }

        // Main X and Y Axes
        gc.setStroke(Color.web("#585b70")); //color of the x and y-axis
        gc.setLineWidth(2);   //set width of the line
        gc.strokeLine(0, HEIGHT / 2, WIDTH, HEIGHT / 2); //draw x-axis
        gc.strokeLine(WIDTH / 2, 0, WIDTH / 2, HEIGHT);  //draw y-axis

        // Axis Numbers
        gc.setFill(Color.web("#a6adc8"));
        gc.setFont(Font.font("Monospace", FontWeight.BOLD, 11));
        for (int x = -9; x <= 9; x++) { //For all this number
            if (x != 0) gc.fillText(String.valueOf(x), mapper.toScreenX(x) - 4, (HEIGHT / 2) + 14); //Fill the number in text form at this coordinate except for 0
        }
        for (int y = -5; y <= 5; y++) { //For all this number
            if (y != 0) gc.fillText(String.valueOf(y), (WIDTH / 2) + 6, mapper.toScreenY(y) + 4);   //Fill the number in text form at this coordinate except for 0
        }

        // Polymorphic rendering of all GridEntities
        for (GridEntity entity : levelManager.getEntities()) { //For each entity in entities draw according to its render function
            entity.render(gc, mapper);
        }

        // Render Dual-Layer Neon Laser Curve
        if (laserTrail.size() > 1) { //If item in trail is more than 1
            gc.setStroke(Color.rgb(0, 255, 255, 0.35)); //set color of the laser
            gc.setLineWidth(8);  //set line width to be 8
            drawLaserPath(gc);   //call draw laser path on canvas

            gc.setStroke(Color.WHITE);  //set inner laser color
            gc.setLineWidth(2.5);       //set its width
            drawLaserPath(gc);          //cal draw laser on canvas
        }

        gc.restore(); //undo the shaking transition
    }

    /**
     * Draws connected line segments along {@code laserTrail}, skipping discontinuities
     * caused by portal warps or asymptotic jumps.
     *
     * @param gc the {@link GraphicsContext} used for stroke drawing
     */
    private void drawLaserPath(GraphicsContext gc) {    //draw laser trace
        for (int i = 1; i < laserTrail.size(); i++) {   //For all item in laser trail
            double[] p1 = laserTrail.get(i - 1);        //get previous point
            double[] p2 = laserTrail.get(i);            //get current point
            if (Double.isNaN(p1[1]) || Double.isNaN(p2[1])) continue;   //If one of this is not a number do nothing

            if (Math.abs(p1[1] - p2[1]) < 5.0) {        //If its distance is greater than 5 skip jumping action
                gc.strokeLine(                          //draw the segment line
                        mapper.toScreenX(p1[0]), mapper.toScreenY(p1[1]),
                        mapper.toScreenX(p2[0]), mapper.toScreenY(p2[1])
                );
            }
        }
    }

    /**
     * Launches the JavaFX application runtime.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);  // Starts the JavaFX runtime, creates a MainApp, and calls start(Stage)
    }
}