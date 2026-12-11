package graphgame.model;

import graphgame.math.CoordinateMapper;         //to coordinate
import javafx.scene.canvas.GraphicsContext;     //to draw object
import javafx.scene.paint.Color;                //to color object

/**
 * Represents a paired teleportation portal (Entry or Exit) on the coordinate grid.
 * <p>
 * When the laser enters an un-triggered entry portal, it warps to the linked exit
 * portal's coordinates while preserving its mathematical slope.
 * </p>
 */
public class Portal extends GridEntity {
    private Portal linkedPortal;        //partner portal
    private final boolean isEntry;      //true when portal is entry portal and false when portal is exit portal
    private boolean triggered = false;  //check if portal is used or not
    private double spinAngle = 0;       //current spin of the outer portal

    /**
     * Constructs a {@code Portal} with a fixed radius of {@code 0.5}.
     *
     * @param mathX   X-coordinate in mathematical units
     * @param mathY   Y-coordinate in mathematical units
     * @param isEntry {@code true} for an entry portal (orange); {@code false} for an exit portal (blue)
     */
    public Portal(double mathX, double mathY, boolean isEntry) { //Constructure
        super(mathX, mathY, 0.5); //size with radius 0.5 include the ring
        this.isEntry = isEntry;         //normally the entry portal
    }

    /**
     * Links this entry portal to its destination exit portal.
     *
     * @param exitPortal the exit {@link Portal} where the laser will emerge
     */
    public void linkTo(Portal exitPortal) { //partner
        this.linkedPortal = exitPortal;
    }

    /**
     * Returns the linked destination portal.
     *
     * @return linked {@link Portal}, or {@code null} if unlinked
     */
    public Portal getLinkedPortal() { //getter for partner portal
        return linkedPortal;
    }

    /**
     * Indicates whether this portal acts as an entry point.
     *
     * @return {@code true} if entry portal; {@code false} if exit portal
     */
    public boolean isEntry() { //is shot enter the poral
        return isEntry;
    }

    /**
     * Indicates whether this portal has already teleported the laser during the current shot.
     *
     * @return {@code true} if already triggered; {@code false} otherwise
     */
    public boolean isTriggered() {  //check if the portal is used or not
        return triggered;
    }

    /**
     * Updates the triggered state of this portal.
     *
     * @param triggered {@code true} once used; {@code false} when reset
     */
    public void setTriggered(boolean triggered) { //setter for trigger
        this.triggered = triggered;
    }

    /**
     * Advances the outer dashed ring's rotation animation.
     *
     * @param deltaTime elapsed time since the previous frame in seconds
     */
    @Override
    public void update(double deltaTime) {
        spinAngle += deltaTime * 180.0; // Rotate portal ring continuously
    }

    /**
     * Renders the portal with a rotating dashed outer ring and glowing inner vortex.
     *
     * @param gc     the {@link GraphicsContext} used for drawing
     * @param mapper the {@link CoordinateMapper} translating math coordinates to screen pixels
     */
    @Override
    public void render(GraphicsContext gc, CoordinateMapper mapper) {
        double sx = mapper.toScreenX(mathX);    //position in x-axis
        double sy = mapper.toScreenY(mathY);    //position in y-axis
        double r = radius * mapper.getScale();  //size of the object
        double innerR = r * 0.75;               //inner radius

        Color primaryColor = isEntry ? Color.DARKORANGE : Color.DEEPSKYBLUE;  //Ring color if it is entry portal color is DARKORANGE if not DEEPSKYBLUE
        Color coreColor = isEntry ? Color.GOLD : Color.LIGHTCYAN;             //Inner color if it is entry portal color is GOLD if not the color is LIGHTCYAN

        // Outer rotating dashed ring
        gc.save();                  //save the current rotation
        gc.translate(sx, sy);       //move to the center of the
        gc.rotate(spinAngle);       //rotate the ring with current spin angle
        gc.setStroke(primaryColor); //set the outline color to primary color
        gc.setLineWidth(3);         //set the outline thickness to 3
        gc.setLineDashes(8, 5);     //turn the stroke to dash line with 8 thick and 5 gap
        gc.strokeOval(-r, -r, r * 2, r * 2);   //draw the outline
        gc.restore();               //set the setting to default

        // Inner glowing portal vortex
        // Inner glowing portal vortex (using existing primaryColor at 35% opacity)
        gc.setGlobalAlpha(0.35);    //set opacity current color
        gc.setFill(primaryColor);   //set color of the fill
        gc.fillOval(sx - innerR, sy - innerR, innerR * 2, innerR * 2);  //color the color

        // Inner ring border
        gc.setGlobalAlpha(1.0);
        gc.setStroke(coreColor);    //set outline color
        gc.setLineWidth(2);         //set how thick is the outline
        gc.strokeOval(sx - innerR, sy - innerR, innerR * 2, innerR * 2); //draw the outline
    }
}
