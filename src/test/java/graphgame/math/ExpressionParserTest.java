package graphgame.math;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * WHY WE TEST THIS CLASS:
 * ExpressionParser is the core game logic: the player types a function such as
 * "x^2 - 3" and the parser must evaluate it correctly for any x. We test
 * (1) basic arithmetic, (2) operator precedence, (3) parentheses, (4) unary signs,
 * (5) power, (6) built-in functions, and (7) invalid input, because a parser bug
 * would make the player's graph miss targets that it should hit.
 */
class ExpressionParserTest {

    private static final double DELTA = 1e-9;

    private static double eval(String expr, double x) {
        return ExpressionParser.parse(expr).evaluate(x);
    }

    // ---------- basic values ----------

    @Test
    @DisplayName("Variable 'x' returns the value passed to evaluate")
    void variableX() {
        assertEquals(5, eval("x", 5), DELTA);
        assertEquals(-2.5, eval("x", -2.5), DELTA);
    }

    @Test
    @DisplayName("Constants (integer and decimal) are parsed")
    void constants() {
        assertEquals(7, eval("7", 0), DELTA);
        assertEquals(0.5, eval("0.5", 0), DELTA);
        assertEquals(3.14, eval("3.14", 123), DELTA);
    }

    // ---------- arithmetic & precedence ----------

    @Test
    @DisplayName("Addition, subtraction, multiplication, division")
    void basicArithmetic() {
        assertEquals(5, eval("2+3", 0), DELTA);
        assertEquals(-1, eval("2-3", 0), DELTA);
        assertEquals(6, eval("2*3", 0), DELTA);
        assertEquals(2.5, eval("5/2", 0), DELTA);
    }

    @Test
    @DisplayName("* and / are evaluated before + and -")
    void precedence() {
        assertEquals(14, eval("2+3*4", 0), DELTA);
        assertEquals(10, eval("2*3+4", 0), DELTA);
        assertEquals(4, eval("10-12/2", 0), DELTA);
    }

    @Test
    @DisplayName("Operators of the same level are evaluated left to right")
    void leftAssociativity() {
        assertEquals(5, eval("10-3-2", 0), DELTA);   // (10-3)-2, not 10-(3-2)
        assertEquals(1, eval("8/4/2", 0), DELTA);    // (8/4)/2, not 8/(4/2)
    }

    @Test
    @DisplayName("Parentheses override precedence")
    void parentheses() {
        assertEquals(20, eval("(2+3)*4", 0), DELTA);
        assertEquals(9, eval("((1+2))*3", 0), DELTA);
    }

    @Test
    @DisplayName("Linear function y = 2x + 1")
    void linearFunction() {
        assertEquals(1, eval("2*x+1", 0), DELTA);
        assertEquals(7, eval("2*x+1", 3), DELTA);
        assertEquals(-3, eval("2*x+1", -2), DELTA);
    }

    // ---------- unary operators ----------

    @Test
    @DisplayName("Unary minus and plus")
    void unarySigns() {
        assertEquals(-3, eval("-x", 3), DELTA);
        assertEquals(3, eval("+x", 3), DELTA);
        assertEquals(5, eval("--5", 0), DELTA);
        assertEquals(-1, eval("2*-x", 0.5), DELTA);
    }

    // ---------- power ----------

    @Test
    @DisplayName("Power operator ^")
    void power() {
        assertEquals(9, eval("x^2", 3), DELTA);
        assertEquals(8, eval("2^x", 3), DELTA);
        assertEquals(0.25, eval("2^-2", 0), DELTA);
    }

    @Test
    @DisplayName("Quadratic function y = x^2 - 4")
    void quadratic() {
        assertEquals(-4, eval("x^2-4", 0), DELTA);
        assertEquals(0, eval("x^2-4", 2), DELTA);
        assertEquals(0, eval("x^2-4", -2), DELTA);
    }

    // ---------- built-in functions ----------

    @Test
    @DisplayName("sin / cos / tan")
    void trigFunctions() {
        assertEquals(0, eval("sin(x)", 0), DELTA);
        assertEquals(1, eval("sin(x)", Math.PI / 2), DELTA);
        assertEquals(1, eval("cos(x)", 0), DELTA);
        assertEquals(-1, eval("cos(x)", Math.PI), DELTA);
        assertEquals(1, eval("tan(x)", Math.PI / 4), 1e-9);
    }

    @Test
    @DisplayName("sqrt and abs")
    void sqrtAndAbs() {
        assertEquals(3, eval("sqrt(x)", 9), DELTA);
        assertEquals(4, eval("abs(x)", -4), DELTA);
        assertEquals(4, eval("abs(x)", 4), DELTA);
    }

    @Test
    @DisplayName("sqrt of a negative number is NaN (graph should not be drawn there)")
    void sqrtNegativeIsNaN() {
        assertTrue(Double.isNaN(eval("sqrt(x)", -1)));
    }

    @Test
    @DisplayName("Functions can be combined with other operators")
    void combinedFunctions() {
        assertEquals(2, eval("sin(x)+1", Math.PI / 2), DELTA);
        assertEquals(6, eval("2*abs(x)", -3), DELTA);
        assertEquals(1, eval("sqrt(abs(x))", -1), DELTA);
    }

    @Test
    @DisplayName("Division by zero gives Infinity instead of crashing")
    void divisionByZero() {
        assertTrue(Double.isInfinite(eval("1/x", 0)));
    }

    // ---------- invalid input ----------

    @Test
    @DisplayName("Missing closing parenthesis throws RuntimeException")
    void missingParenthesis() {
        assertThrows(RuntimeException.class, () -> eval("(1+2", 0));
    }

    @Test
    @DisplayName("Unknown function name throws RuntimeException")
    void unknownFunction() {
        assertThrows(RuntimeException.class, () -> eval("foo(x)", 0));
    }

    @Test
    @DisplayName("Unexpected character throws RuntimeException")
    void unexpectedCharacter() {
        assertThrows(RuntimeException.class, () -> eval("2+$", 0));
        assertThrows(RuntimeException.class, () -> eval("1+2)", 0));
    }

    @Test
    @DisplayName("Incomplete expression throws RuntimeException")
    void incompleteExpression() {
        assertThrows(RuntimeException.class, () -> eval("2+", 0));
    }

    @Test
    @DisplayName("Parsed result is a reusable MathFunction (interface) for many x values")
    void reusableFunction() {
        MathFunction f = ExpressionParser.parse("x*x");
        assertEquals(4, f.evaluate(2), DELTA);
        assertEquals(9, f.evaluate(3), DELTA);
        assertEquals(0.25, f.evaluate(-0.5), DELTA);
    }
}
