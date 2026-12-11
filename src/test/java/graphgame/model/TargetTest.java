package graphgame.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * WHY WE TEST THIS CLASS:
 * Target is the object the player must hit. The level is complete only when every
 * Target is hit, so we verify the initial state, the hit flag, the fixed radius
 * and that Target really inherits GridEntity's collision behaviour.
 */
class TargetTest {

    private static final double DELTA = 1e-9;

    @Test
    @DisplayName("A new Target is not hit")
    void newTargetIsNotHit() {
        assertFalse(new Target(1, 1).isHit());
    }

    @Test
    @DisplayName("setHit changes the hit state in both directions")
    void setHitToggles() {
        Target t = new Target(1, 1);
        t.setHit(true);
        assertTrue(t.isHit());
        t.setHit(false);
        assertFalse(t.isHit());
    }

    @Test
    @DisplayName("Target stores its position and has the fixed radius 0.45")
    void positionAndRadius() {
        Target t = new Target(-4, 1.2);
        assertEquals(-4, t.getMathX(), DELTA);
        assertEquals(1.2, t.getMathY(), DELTA);
        assertEquals(0.45, t.getRadius(), DELTA);
    }

    @Test
    @DisplayName("Inheritance: Target is a GridEntity and a Collidable")
    void inheritance() {
        Target t = new Target(0, 0);
        assertInstanceOf(GridEntity.class, t);
        assertInstanceOf(Collidable.class, t);
    }

    @Test
    @DisplayName("Inherited collision works with the 0.45 radius")
    void inheritedCollision() {
        Target t = new Target(2, 2);
        assertTrue(t.checkCollision(2.3, 2));
        assertTrue(t.checkCollision(2.44, 2));
        assertFalse(t.checkCollision(2.46, 2));
    }
}
