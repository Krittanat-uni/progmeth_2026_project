package graphgame.math;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * WHY WE TEST THIS CLASS:
 * CoordinateMapper converts math coordinates (origin at the centre, y pointing UP)
 * into screen coordinates (origin top-left, y pointing DOWN). If this is wrong,
 * every entity and every graph line is drawn in the wrong place, so we verify the
 * origin, scaling, and the y-axis flip.
 */
class CoordinateMapperTest {

    private static final double DELTA = 1e-9;
    private final CoordinateMapper mapper = new CoordinateMapper(800, 600, 40);

    @Test
    @DisplayName("Math origin (0,0) maps to the centre of the screen")
    void originMapsToCentre() {
        assertEquals(400, mapper.toScreenX(0), DELTA);
        assertEquals(300, mapper.toScreenY(0), DELTA);
    }

    @Test
    @DisplayName("Positive x moves right, scaled by 'scale' pixels per unit")
    void xIsScaledAndMovesRight() {
        assertEquals(400 + 2 * 40, mapper.toScreenX(2), DELTA);
        assertEquals(400 - 3 * 40, mapper.toScreenX(-3), DELTA);
    }

    @Test
    @DisplayName("Positive y moves UP the screen (screen y decreases) - y-axis is flipped")
    void yAxisIsFlipped() {
        assertEquals(300 - 2 * 40, mapper.toScreenY(2), DELTA);
        assertEquals(300 + 3 * 40, mapper.toScreenY(-3), DELTA);
    }

    @Test
    @DisplayName("Fractional coordinates are handled correctly")
    void fractionalValues() {
        assertEquals(400 + 0.5 * 40, mapper.toScreenX(0.5), DELTA);
        assertEquals(300 - 1.25 * 40, mapper.toScreenY(1.25), DELTA);
    }

    @Test
    @DisplayName("getScale returns the scale given to the constructor")
    void getScaleReturnsConstructorValue() {
        assertEquals(40, mapper.getScale(), DELTA);
    }

    @Test
    @DisplayName("A different canvas size/scale gives a different centre and spacing")
    void differentCanvasSize() {
        CoordinateMapper m = new CoordinateMapper(1000, 500, 10);
        assertEquals(500, m.toScreenX(0), DELTA);
        assertEquals(250, m.toScreenY(0), DELTA);
        assertEquals(510, m.toScreenX(1), DELTA);
        assertEquals(240, m.toScreenY(1), DELTA);
    }
}
