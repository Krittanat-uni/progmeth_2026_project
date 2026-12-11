package graphgame.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * WHY WE TEST THIS CLASS:
 * A Portal pair teleports the graph from an entry portal to an exit portal. The
 * game depends on (1) which portal is the entry, (2) the link between the two, and
 * (3) the 'triggered' flag that prevents teleporting twice. We also check the
 * animation update() does not move the portal.
 */
class PortalTest {

    private static final double DELTA = 1e-9;

    @Test
    @DisplayName("Entry portal reports isEntry() = true, exit portal = false")
    void entryAndExit() {
        assertTrue(new Portal(0, 0, true).isEntry());
        assertFalse(new Portal(0, 0, false).isEntry());
    }

    @Test
    @DisplayName("A new portal has no link and is not triggered")
    void initialState() {
        Portal p = new Portal(1, 1, true);
        assertNull(p.getLinkedPortal());
        assertFalse(p.isTriggered());
    }

    @Test
    @DisplayName("linkTo connects the entry portal to its exit portal")
    void linking() {
        Portal in = new Portal(-2, 1, true);
        Portal out = new Portal(2, -3, false);
        in.linkTo(out);
        assertSame(out, in.getLinkedPortal());
    }

    @Test
    @DisplayName("setTriggered changes the triggered flag")
    void triggeredFlag() {
        Portal p = new Portal(0, 0, true);
        p.setTriggered(true);
        assertTrue(p.isTriggered());
        p.setTriggered(false);
        assertFalse(p.isTriggered());
    }

    @Test
    @DisplayName("Portal has radius 0.5 and a collision zone of that size")
    void radiusAndCollision() {
        Portal p = new Portal(1, 1, true);
        assertEquals(0.5, p.getRadius(), DELTA);
        assertTrue(p.checkCollision(1.4, 1));
        assertFalse(p.checkCollision(1.6, 1));
    }

    @Test
    @DisplayName("update() only animates the spin; the position does not change")
    void updateDoesNotMove() {
        Portal p = new Portal(3, -1, false);
        p.update(0.5);
        p.update(0.5);
        assertEquals(3, p.getMathX(), DELTA);
        assertEquals(-1, p.getMathY(), DELTA);
    }
}
