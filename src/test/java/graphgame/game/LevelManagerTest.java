package graphgame.game;

import graphgame.model.GridEntity;
import graphgame.model.Obstacle;
import graphgame.model.Portal;
import graphgame.model.Target;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * WHY WE TEST THIS CLASS:
 * LevelManager decides what is on the board in each of the 10 levels and when a
 * level is finished. We test the starting state, that loading a level replaces
 * the previous entities, the content of the first levels, that every level is
 * playable (has at least one target), and the win condition areAllTargetsHit().
 */
class LevelManagerTest {

    private static final double DELTA = 1e-9;
    private LevelManager manager;

    @BeforeEach
    void setUp() {
        manager = new LevelManager();
    }

    private static int count(List<GridEntity> list, Class<?> type) {
        return (int) list.stream().filter(type::isInstance).count();
    }

    private static void hitAllTargets(List<GridEntity> list) {
        for (GridEntity e : list) {
            if (e instanceof Target t) {
                t.setHit(true);
            }
        }
    }

    // ---------- initial state ----------

    @Test
    @DisplayName("The game starts at level 1 out of 10 with entities loaded")
    void initialState() {
        assertEquals(1, manager.getCurrentLevel());
        assertEquals(10, manager.getMaxLevels());
        assertFalse(manager.getEntities().isEmpty());
    }

    // ---------- loadLevel ----------

    @Test
    @DisplayName("loadLevel sets the current level")
    void loadLevelSetsCurrentLevel() {
        manager.loadLevel(5);
        assertEquals(5, manager.getCurrentLevel());
    }

    @Test
    @DisplayName("loadLevel clears entities from the previous level")
    void loadLevelClearsOldEntities() {
        List<GridEntity> level1 = List.copyOf(manager.getEntities());
        manager.loadLevel(2);
        for (GridEntity old : level1) {
            assertFalse(manager.getEntities().contains(old));
        }
    }

    @Test
    @DisplayName("Reloading the same level gives a fresh board (targets reset to not-hit)")
    void reloadingResetsTargets() {
        hitAllTargets(manager.getEntities());
        assertTrue(manager.areAllTargetsHit());
        manager.loadLevel(1);
        assertFalse(manager.areAllTargetsHit());
    }

    @Test
    @DisplayName("getEntities returns the same list object that is updated by loadLevel")
    void getEntitiesIsLive() {
        List<GridEntity> list = manager.getEntities();
        manager.loadLevel(3);
        assertSame(list, manager.getEntities());
    }

    // ---------- content of specific levels ----------

    @Test
    @DisplayName("Level 1: three plain targets at (-4,-1), (2,2), (6,4) and nothing else")
    void level1Content() {
        manager.loadLevel(1);
        List<GridEntity> e = manager.getEntities();
        assertEquals(3, e.size());
        assertEquals(3, count(e, Target.class));
        assertEquals(-4, e.get(0).getMathX(), DELTA);
        assertEquals(-1, e.get(0).getMathY(), DELTA);
        assertEquals(2, e.get(1).getMathX(), DELTA);
        assertEquals(2, e.get(1).getMathY(), DELTA);
        assertEquals(6, e.get(2).getMathX(), DELTA);
        assertEquals(4, e.get(2).getMathY(), DELTA);
    }

    @Test
    @DisplayName("Level 2 introduces an obstacle")
    void level2HasObstacle() {
        manager.loadLevel(2);
        assertEquals(3, count(manager.getEntities(), Target.class));
        assertEquals(1, count(manager.getEntities(), Obstacle.class));
    }

    @Test
    @DisplayName("Level 3 introduces a linked portal pair (one entry, one exit)")
    void level3HasLinkedPortals() {
        manager.loadLevel(3);
        List<Portal> portals = manager.getEntities().stream()
                .filter(e -> e instanceof Portal).map(e -> (Portal) e).toList();
        assertEquals(2, portals.size());
        Portal entry = portals.stream().filter(Portal::isEntry).findFirst().orElseThrow();
        Portal exit = portals.stream().filter(p -> !p.isEntry()).findFirst().orElseThrow();
        assertSame(exit, entry.getLinkedPortal());
    }

    // ---------- every level ----------

    @Test
    @DisplayName("Every level 1..max loads, has at least one target, and has a hint")
    void everyLevelIsPlayable() {
        for (int level = 1; level <= manager.getMaxLevels(); level++) {
            manager.loadLevel(level);
            assertEquals(level, manager.getCurrentLevel());
            assertTrue(count(manager.getEntities(), Target.class) >= 1, "level " + level + " has no target");
            String hint = manager.getLevelHint();
            assertNotNull(hint);
            assertFalse(hint.isBlank(), "level " + level + " has an empty hint");
        }
    }

    // ---------- win condition ----------

    @Test
    @DisplayName("areAllTargetsHit is false when no target is hit")
    void notWonAtStart() {
        assertFalse(manager.areAllTargetsHit());
    }

    @Test
    @DisplayName("areAllTargetsHit is false when only some targets are hit")
    void notWonWhenPartiallyHit() {
        ((Target) manager.getEntities().get(0)).setHit(true);
        assertFalse(manager.areAllTargetsHit());
    }

    @Test
    @DisplayName("areAllTargetsHit is true when every target is hit (obstacles/portals are ignored)")
    void wonWhenAllHit() {
        for (int level = 1; level <= manager.getMaxLevels(); level++) {
            manager.loadLevel(level);
            hitAllTargets(manager.getEntities());
            assertTrue(manager.areAllTargetsHit(), "level " + level);
        }
    }
}
