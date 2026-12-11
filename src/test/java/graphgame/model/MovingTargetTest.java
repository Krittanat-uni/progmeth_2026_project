package graphgame.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * WHY WE TEST THIS CLASS:
 * MovingTarget extends Target and overrides update() so that it oscillates
 * vertically (y = baseY + amplitude * sin(time * speed)). We test the motion
 * formula, that x never changes, that a hit target freezes, and that the override
 * works through a Target reference (polymorphism).
 */
class MovingTargetTest {

    private static final double DELTA = 1e-9;

    @Test
    @DisplayName("Before any update the target is at its starting position")
    void initialPosition() {
        MovingTarget t = new MovingTarget(3, 1, 2, 1);
        assertEquals(3, t.getMathX(), DELTA);
        assertEquals(1, t.getMathY(), DELTA);
    }

    @Test
    @DisplayName("update follows y = baseY + amplitude * sin(elapsed * speed)")
    void updateFollowsSineFormula() {
        MovingTarget t = new MovingTarget(0, 1, 2, 3);
        t.update(0.5);
        assertEquals(1 + 2 * Math.sin(0.5 * 3), t.getMathY(), DELTA);
    }

    @Test
    @DisplayName("Elapsed time accumulates over several updates")
    void timeAccumulates() {
        MovingTarget t = new MovingTarget(0, 0, 1, 1);
        t.update(0.25);
        t.update(0.25);
        t.update(0.5);
        assertEquals(Math.sin(1.0), t.getMathY(), DELTA);
    }

    @Test
    @DisplayName("x stays the same while y moves")
    void xDoesNotChange() {
        MovingTarget t = new MovingTarget(4, 0, 1.5, 2);
        for (int i = 0; i < 20; i++) {
            t.update(0.1);
        }
        assertEquals(4, t.getMathX(), DELTA);
    }

    @Test
    @DisplayName("y always stays inside baseY +/- amplitude")
    void staysWithinAmplitude() {
        MovingTarget t = new MovingTarget(0, 2, 1.5, 4);
        for (int i = 0; i < 500; i++) {
            t.update(0.05);
            assertTrue(t.getMathY() <= 2 + 1.5 + DELTA);
            assertTrue(t.getMathY() >= 2 - 1.5 - DELTA);
        }
    }

    @Test
    @DisplayName("A hit target stops moving")
    void hitTargetFreezes() {
        MovingTarget t = new MovingTarget(0, 0, 1, 1);
        t.update(1.0);
        double frozenY = t.getMathY();
        t.setHit(true);
        t.update(1.0);
        t.update(1.0);
        assertEquals(frozenY, t.getMathY(), DELTA);
    }

    @Test
    @DisplayName("Inheritance: a MovingTarget is a Target and keeps the hit flag")
    void inheritsTarget() {
        MovingTarget t = new MovingTarget(0, 0, 1, 1);
        assertInstanceOf(Target.class, t);
        t.setHit(true);
        assertTrue(t.isHit());
    }

    @Test
    @DisplayName("Polymorphism: update() called through a GridEntity reference moves it")
    void polymorphicUpdate() {
        GridEntity e = new MovingTarget(0, 0, 1, 1);
        e.update(Math.PI / 2);
        assertEquals(1.0, e.getMathY(), DELTA);   // sin(pi/2) = 1
    }

    @Test
    @DisplayName("Collision follows the CURRENT position of the moving target")
    void collisionFollowsMovement() {
        MovingTarget t = new MovingTarget(0, 0, 2, 1);
        t.update(Math.PI / 2);                    // y becomes 2
        assertTrue(t.checkCollision(0, 2));
        assertTrue(!t.checkCollision(0, 0));
    }
}
