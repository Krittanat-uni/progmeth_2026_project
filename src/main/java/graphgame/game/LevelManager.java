package graphgame.game;

import graphgame.model.*; //Obstacle, Portal, GridEntity, Target, MovingTarget
import java.util.ArrayList; //ArrayList
import java.util.List; //List

/**
 * Manages stage definitions, active entities, hints, and stage-clear conditions
 * across all 10 levels of <b>Function Wizard</b>.
 */
public class LevelManager { //Build the stage and keep the stage
    private int currentLevel = 1; //current level set to 1
    private final int maxLevels = 10; //total number of level

    // Stores all active targets, obstacles, and portals polymorphically using their shared superclass
    private final List<GridEntity> entities = new ArrayList<>(); //everything that is in the grid except laser

    /**
     * Constructs a new {@code LevelManager} and loads Stage 1 by default.
     */
    public LevelManager() {
        loadLevel(1); //start with level 1
    }

    /**
     * Clears existing entities and populates the board with the targets, obstacles,
     * and linked portals configured for the specified stage number (1 to 10).
     *
     * @param level the stage number to load (1 through 10)
     */
    public void loadLevel(int level) {
        this.currentLevel = level; //set the level what level we are now
        entities.clear();          //clear all the old level's object

        switch (level) { //choose level
            case 1 -> {  //if level == 1
                // Stage 1: Linear Equation
                // Exact Answer: 0.5*x + 1
                // Strategy: A straight line with slope 0.5 and y-intercept 1 passes through all three collinear targets.
                entities.add(new Target(-4, -1)); //add target that has mathX at -4 and mathY at -1
                entities.add(new Target(2, 2));   //add target that has mathX at 2 and mathY at 2
                entities.add(new Target(6, 4));   //add target that has mathX at 6 and mathY at 4
            }
            case 2 -> {
                // Stage 2: Quadratic Equation (Parabola)
                // Exact Answer: 0.2*x^2 - 2
                // Strategy: An upward-opening parabola with vertex at (0, -2) dips underneath the central obstacle at (0, 1).
                entities.add(new Target(-4, 1.2)); //add target that has mathX at -4 and mathY at 1.2
                entities.add(new Target(0, -2.0)); //add target that has mathX at 0 and mathY at -2.0
                entities.add(new Target(4, 1.2));  //add target that has mathX at 4 and mathY at 1.2
                entities.add(new Obstacle(0, 1.0, 1.1)); //add obstacle that has mathX at 0 and mathY at 1.0 and radius at 1.1
            }
            case 3 -> {
                // Stage 3: Teleport Portals (Linear)
                // Exact Answer: 0.5*x + 2
                // Alternative Answer: 0.008*x^3 + 0.21*x + 1.48
                // Strategy: Hit the left target at (-6, -1), enter the Orange Portal at (-2, 1),
                // warp past the central wall to the Blue Portal at (2, -3), and hit the right target at (6, -1).
                entities.add(new Target(-6, -1));   //add target
                entities.add(new Target(6, -1));    //add target

                Portal entry = new Portal(-2, 1, true); //create entry portal
                Portal exit = new Portal(2, -3, false); //create exit portal
                entry.linkTo(exit);    //set entry exit
                entities.add(entry);   //add entry portal
                entities.add(exit);    //add exit portal

                // Central obstacle wall blocking any direct shot across x = 0
                entities.add(new Obstacle(0, 2, 1.5));  //add obstacle
                entities.add(new Obstacle(0, -1, 1.5)); //add obstacle
            }
            case 4 -> {
                // Stage 4: Parabola + Teleport Portals + Moving Target Timing
                // Exact Answer: 0.2*x^2 - 3
                // Strategy: Curve through (-3, -1.2) into the Orange Portal at (-1, -2.8),
                // warp to the Blue Portal at (2, 1.0), and time your shot to hit the MovingTarget at (4, 3.4).
                entities.add(new Target(-3, -1.2)); //add target

                Portal entry = new Portal(-1, -2.8, true);  //create entry portal
                Portal exit = new Portal(2, 1.0, false);    //create entry portal
                entry.linkTo(exit);     //set exit portal to entry portal
                entities.add(entry);    //add entry portal
                entities.add(exit);     //add exit portal

                // Vertical barrier at x = 0.5 forcing the laser through the portal
                entities.add(new Obstacle(0.5, 2.5, 1.3));     //add obstacle
                entities.add(new Obstacle(0.5, -0.5, 1.3));    //add bstacle
                entities.add(new Obstacle(0.5, -3.5, 1.3));    //add obstacle

                entities.add(new MovingTarget(4, 3.4, 1.8, 2.0));   //add moving target
            }
            case 5 -> {
                // Stage 5: Absolute Value V-Bounce + Portal Warp!
                // Exact Answer: abs(x + 3) - 4
                // Strategy: Drop down to vertex (-3, -4) below the left obstacle, bounce up into Orange Portal at (-1, -2),
                // warp to Blue Portal at (1, 2), and keep climbing at slope +1 to hit (4, 5)!
                entities.add(new Target(-6, -1));   //add target
                entities.add(new Target(-3, -4));   //add target
                entities.add(new Target(4, 5));     //add target

                Portal entry = new Portal(-1, -2, true);    //create entry portal
                Portal exit = new Portal(1, 2, false);      //create exit portal
                entry.linkTo(exit);     //set exit entry to entry portal
                entities.add(entry);    //add entry portal
                entities.add(exit);     //add exit portal

                // Obstacles forcing the V-dip on the left and blocking the lower right
                entities.add(new Obstacle(-3, -1.2, 1.1));  //add obstacle
                entities.add(new Obstacle(0, 0, 1.4));      //add obstacle
                entities.add(new Obstacle(3, 1.5, 1.2));    //add obstacle

            }
            case 6 -> {
                // Stage 6: Cosine Slalom + Moving Gatekeepers!
                // Exact Answer: 2.5*cos(x)
                // Strategy: Wave over the center obstacle at (0, 2.5), dip through (-pi, -2.5) and (pi, -2.5),
                // and time your shot so the two moving targets align at x = -4.71 and x = +4.71!
                entities.add(new MovingTarget(-4.71, 0, 2.2, 1.8)); //add moving target
                entities.add(new Target(-3.14, -2.5));    //add target
                entities.add(new Target(0, 2.5));         //add target
                entities.add(new Target(3.14, -2.5));     //add target
                entities.add(new MovingTarget(4.71, 0, 2.2, 1.8)); //add moving target

                // Obstacle pillars guarding the wave peaks and troughs
                entities.add(new Obstacle(0, -0.5, 1.3));   //add obstacle
                entities.add(new Obstacle(-3.14, 0.8, 1.1));//add obstacle
                entities.add(new Obstacle(3.14, 0.8, 1.1)); //add obstacle
            }
            case 7 -> {
                // Stage 7: Cubic S-Curve + Long-Distance Portal Jump!
                // Exact Answer: 0.1*x^3 - 1.2*x
                // Strategy: Hit the left S-peak at (-2, 1.6), plunge into the Orange Portal at (0, 0),
                // warp across the fortress wall to the Blue Portal at (3, -2), and ride the steep cubic climb to (4, 1.7)!
                entities.add(new Target(-3, 0.9));  //add target
                entities.add(new Target(-2, 1.6));  //add target

                Portal entry = new Portal(0, 0, true);  //create entry portal
                Portal exit = new Portal(3, -2, false); //create exit portal
                entry.linkTo(exit);     //set exit to entry portal
                entities.add(entry);    //add entry portal
                entities.add(exit);     //add exit portal

                // Thick central wall blocking x = 1.5 from top to bottom
                entities.add(new Obstacle(1.5, 3.2, 1.4));  //add obstacle
                entities.add(new Obstacle(1.5, 0.0, 1.4));  //add obstacle
                entities.add(new Obstacle(1.5, -3.2, 1.4)); //add obstacle

                entities.add(new Target(4, 1.7));  //add target
            }
            case 8 -> {
                // Stage 8: Hyperbola Split + Moving Quadrant Targets!
                // Exact Answer: 6 / x
                // Strategy: Negative branch plunges down Quadrant III (-6,-1 -> -3,-2 -> -2,-3),
                // skips the giant black-hole obstacle at (0,0), and emerges high in Quadrant I (2,3 -> 3,2 -> 6,1)!
                entities.add(new Target(-6, -1));   //add target
                entities.add(new MovingTarget(-3, -2, 1.8, 1.5)); //add moving target
                entities.add(new Target(-2, -3));   //add target

                // Giant central barrier blocking any continuous curve through x = 0
                entities.add(new Obstacle(0, 0, 1.7));    //add obstacle
                entities.add(new Obstacle(-1, 2, 1.0));   //add obstacle
                entities.add(new Obstacle(1, -2, 1.0));   //add obstacle

                entities.add(new Target(2, 3));     //add target
                entities.add(new MovingTarget(3, 2, 1.8, 1.5)); //add moving target
                entities.add(new Target(6, 1));     //add target
            }
            case 9 -> {
                // Stage 9: Square Root Launch + Portal Elevation Shift!
                // Exact Answer: 2*sqrt(x + 7) - 4
                // Strategy: Domain starts abruptly at x = -7 (laser spawns mid-air at (-7, -4)!),
                // curves up through (-3, 0) into Orange Portal at (2, 2), warps down to Blue Portal at (2, -3),
                // and hits the final target at (9, -1)!
                entities.add(new Target(-7, -4));   //add target
                entities.add(new Target(-3, 0));    //add target

                Portal entry = new Portal(2, 2, true);    //create entry portal
                Portal exit = new Portal(2, -3, false);   //create exit portal
                entry.linkTo(exit);     //set exit to entry portal
                entities.add(entry);    //add entry portal
                entities.add(exit);     //add exit portal

                // Obstacles clear of the curve and portals (clearance > 1.3 everywhere)
                entities.add(new Obstacle(-5, 1.5, 1.1));   //add obstacle
                entities.add(new Obstacle(2, -0.5, 1.2));   //add obstacle
                entities.add(new Obstacle(6, 1.5, 1.3));    //add obstacle

                entities.add(new Target(9, -1)); //add target
            }
            case 10 -> {
                // Stage 10 (FINAL BOSS): Sine Wave + Portal Warp + Moving Gauntlet!
                // Exact Answer: 2*sin(x)
                // Strategy: Ride the sine wave through (-4.71, 2), (-3.14, 0), and (-1.57, -2) into Orange Portal (0, 0),
                // warp UP to Blue Portal (0, 2), and ride the shifted wave (2*sin(x) + 2) through the final targets!
                entities.add(new Target(-4.71, 2.0));   //add target
                entities.add(new MovingTarget(-3.14, 0.0, 2.0, 1.6)); //add moving target
                entities.add(new Target(-1.57, -2.0)); //add target

                Portal entry = new Portal(0, 0, true); //create entry portal
                Portal exit = new Portal(0, 2.0, false); //create exit portal
                entry.linkTo(exit);  //set exit to entry portal
                entities.add(entry); //add entry portal
                entities.add(exit);  //add exit portal

                // Fortress obstacles blocking the unshifted wave on the right side
                entities.add(new Obstacle(1.57, 1.2, 1.2)); //add obstacle
                entities.add(new Obstacle(4.71, 3.0, 1.3)); //add obstacle

                entities.add(new Target(1.57, 4.0));  //add target
                entities.add(new MovingTarget(3.14, 2.0, 2.0, 1.6)); //add moving target
                entities.add(new Target(4.71, 0.0)); //add target
                entities.add(new Target(6.28, 2.0)); //add target
            }
        }
    }

    /**
     * Checks whether every {@link Target} (including {@link MovingTarget} instances)
     * in the current stage has been hit by the laser.
     *
     * @return {@code true} if all targets are hit; {@code false} otherwise
     */
    public boolean areAllTargetsHit() { //check if all target is hit
        for (GridEntity entity : entities) {
            // Pattern matching checks both Target and its subclass MovingTarget
            if (entity instanceof Target target && !target.isHit()) { //if entity is Target and is not hit return false
                return false;
            }
        }
        return true; //all Target is hit
    }

    /**
     * Returns the live list of entities currently placed on the grid.
     *
     * @return list of active {@link GridEntity} objects
     */
    public List<GridEntity> getEntities() { //getter of List
        return entities;
    }

    /**
     * Returns the currently active stage number.
     *
     * @return current level index (1 to 10)
     */
    public int getCurrentLevel() { //getter for current level
        return currentLevel;
    }

    /**
     * Returns the total number of stages available in the game.
     *
     * @return maximum number of levels (10)
     */
    public int getMaxLevels() { //getter for maxLevel
        return maxLevels;
    }

    /**
     * Returns the instructional mathematical hint text for the current stage.
     *
     * @return hint string for the current level, or empty string if out of range
     */
    public String getLevelHint() { //getter for hint text
        return switch (currentLevel) {  //change depend on current level
            case 1 -> "Level 1: Straight line (m*x + c)";
            case 2 -> "Level 2: Curve under the obstacle (a*x^2 + c)";
            case 3 -> "Level 3 (PORTALS): Enter Orange (-2, 1) -> Warp to Blue (2, -3)!";
            case 4 -> "Level 4 (PORTALS + TIMING): Parabola into Orange (-1, -2.8) -> Blue (2, 1) + hit moving target!";
            case 5 -> "Level 5 (V-WARP): Sharp bounce abs(x + 3) + c into Orange Portal (-1, -2)!";
            case 6 -> "Level 6 (WAVE GAUNTLET): Slalom with a*cos(x) and time the moving gatekeepers!";
            case 7 -> "Level 7 (CUBIC WARP): S-Curve (a*x^3 + b*x) into Origin Portal (0, 0)!";
            case 8 -> "Level 8 (QUADRANT SPLIT): Jump the central void using k / x + moving targets!";
            case 9 -> "Level 9 (DOMAIN LAUNCH): Spawn mid-grid at x = -7 with a*sqrt(x + 7) + c + Portal!";
            case 10 -> "Level 10 (FINAL BOSS): 2*sin(x) into Origin Portal -> Warp UP to (1.57, 4)!";
            default -> "";  //else is ""
        };
    }
}