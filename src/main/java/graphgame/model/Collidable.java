package graphgame.model;

/**
 * Represents any entity on the coordinate grid capable of testing collision
 * against the laser tip's coordinates.
 */
public interface Collidable { //Interface for object that is collidable

    /**
     * Checks whether the given laser point collides with this entity.
     *
     * @param laserX laser X-coordinate in mathematical space
     * @param laserY laser Y-coordinate in mathematical space
     * @return {@code true} if the laser touches or enters this entity's bounds; {@code false} otherwise
     */
    boolean checkCollision(double laserX, double laserY);
}