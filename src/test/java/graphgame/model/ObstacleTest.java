package graphgame.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * WHY WE TEST THIS CLASS:
 * Obstacle is an area the player's graph must avoid, with a custom radius per
 * level. We verify that the custom radius is used for collision (bigger radius =
 * bigger danger zone) and that it is not mistaken for a Target.
 */
class ObstacleTest {

    private static final double DELTA = 1e-9;

    @Test
    @DisplayName("Obstacle keeps the position and radius it was created with")
    void storesValues() {
        Obstacle o = new Obstacle(0.5, 2.5, 1.3);
        assertEquals(0.5, o.getMathX(), DELTA);
        assertEquals(2.5, o.getMathY(), DELTA);
        assertEquals(1.3, o.getRadius(), DELTA);
    }

    @Test
    @DisplayName("Different obstacles can have different radii")
    void radiusAffectsCollision() {
        Obstacle small = new Obstacle(0, 0, 0.5);
        Obstacle big = new Obstacle(0, 0, 2.0);
        assertFalse(small.checkCollision(1, 0));
        assertTrue(big.checkCollision(1, 0));
    }

    @Test
    @DisplayName("Obstacle is a GridEntity but NOT a Target (hitting it must not count as a target)")
    void isNotATarget() {
        Object o = new Obstacle(0, 0, 1);
        assertInstanceOf(GridEntity.class, o);
        assertFalse(o instanceof Target);
    }
}
