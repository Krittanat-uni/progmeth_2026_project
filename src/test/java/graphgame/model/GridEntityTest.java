package graphgame.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * WHY WE TEST THIS CLASS:
 * GridEntity is the abstract parent of Target, Obstacle and Portal. It owns the
 * position/radius and the circle-collision rule used to decide whether the
 * player's graph touches an object. We test it through Obstacle (a simple concrete
 * subclass) and through the Collidable interface to show the inherited behaviour
 * works for every subclass.
 */
class GridEntityTest {

    private static final double DELTA = 1e-9;

    @Test
    @DisplayName("Constructor stores x, y and radius; getters return them")
    void gettersReturnConstructorValues() {
        GridEntity e = new Obstacle(1.5, -2.5, 0.8);
        assertEquals(1.5, e.getMathX(), DELTA);
        assertEquals(-2.5, e.getMathY(), DELTA);
        assertEquals(0.8, e.getRadius(), DELTA);
    }

    @Test
    @DisplayName("A point at the centre collides")
    void centreCollides() {
        Collidable c = new Obstacle(2, 3, 1);
        assertTrue(c.checkCollision(2, 3));
    }

    @Test
    @DisplayName("A point inside the radius collides")
    void insideCollides() {
        Collidable c = new Obstacle(0, 0, 1);
        assertTrue(c.checkCollision(0.5, 0.5));
    }

    @Test
    @DisplayName("A point exactly on the edge collides (distance <= radius)")
    void edgeCollides() {
        Collidable c = new Obstacle(0, 0, 5);
        assertTrue(c.checkCollision(3, 4));   // distance is exactly 5
        assertTrue(c.checkCollision(5, 0));
    }

    @Test
    @DisplayName("A point outside the radius does not collide")
    void outsideDoesNotCollide() {
        Collidable c = new Obstacle(0, 0, 1);
        assertFalse(c.checkCollision(1.01, 0));
        assertFalse(c.checkCollision(0, -2));
        assertFalse(c.checkCollision(1, 1));  // distance ~1.414
    }

    @Test
    @DisplayName("Collision uses the entity's own position, not the origin")
    void collisionIsRelativeToEntityPosition() {
        Collidable c = new Obstacle(10, 10, 1);
        assertTrue(c.checkCollision(10.5, 10));
        assertFalse(c.checkCollision(0, 0));
    }

    @Test
    @DisplayName("Default update() does nothing: a static entity does not move")
    void defaultUpdateDoesNotMove() {
        GridEntity e = new Obstacle(1, 2, 0.5);
        e.update(1.0);
        assertEquals(1, e.getMathX(), DELTA);
        assertEquals(2, e.getMathY(), DELTA);
    }
}
