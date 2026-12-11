package graphgame.math;

/**
 * Functional interface representing a single-variable mathematical function {@code f(x)}.
 */
public interface MathFunction { //act as something that take x and calculate to f(x)

    /**
     * Evaluates this mathematical function at the given {@code x} coordinate.
     *
     * @param x the input value along the horizontal axis
     * @return the resulting {@code f(x)} value along the vertical axis
     */
    double evaluate(double x);  //given x return f(x)
}

//MathFunction myFunc = x -> 2 * x + 3;
// y = myFunc.evaluate(5.0); // Outputs 13.0