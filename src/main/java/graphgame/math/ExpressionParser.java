package graphgame.math;

/**
 * Factory and recursive-descent parser utility that converts user-entered mathematical
 * formula strings into reusable {@link MathFunction} instances.
 * <p>
 * Supports standard arithmetic operators ({@code +}, {@code -}, {@code *}, {@code /}, {@code ^}),
 * unary signs, parentheses, variable {@code x}, and functions ({@code sin}, {@code cos},
 * {@code tan}, {@code sqrt}, {@code abs}).
 * </p>
 */
public class ExpressionParser { //used to turn string to formula

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private ExpressionParser() {
    }

    /**
     * Validates a mathematical expression string and compiles it into a reusable {@link MathFunction}.
     *
     * @param expression raw formula string entered by the player (e.g., {@code "2*x + 3"})
     * @return a {@link MathFunction} that evaluates the expression for any given {@code x}
     * @throws IllegalArgumentException if {@code expression} is {@code null} or blank
     * @throws RuntimeException         if the expression contains syntax errors or unknown functions
     */
    public static MathFunction parse(String expression) {
        if (expression == null || expression.trim().isEmpty()) { //if the expression is empty
            throw new IllegalArgumentException("Formula cannot be empty");
        }
        String cleanExpr = expression.replaceAll("\\s+", "").toLowerCase(); //remove all space and tab then normalize all to lower case
        new Parser(cleanExpr, 1.0).parse(); //test with 1.0 if fail throw exception
        return new MathFunction() { //Lambda: every call reparses the text with the given x and an anonymous class
            @Override   //anonymous inner class
            public double evaluate(double x) {            //x is passed in as a double
                Parser parser = new Parser(cleanExpr, x); //passes that number into Parser
                return parser.parse();
            }
        };
    }

    //fn.evaluate(0.0);  Runs new Parser("2*x+3", 0.0).parse()  --> returns 3.0

    /**
     * Internal recursive-descent parser implementing operator precedence (PEMDAS).
     */
    private static class Parser {
        private final String str;   //the text that have been normalized
        private final double xVal;  //x value for substitution
        private int pos = -1;       //position
        private int ch;             //current character

        Parser(String str, double xVal) { //Constructor
            this.str = str;
            this.xVal = xVal;
        }

        private void nextChar() { //check if position is out of index
            ch = (++pos < str.length()) ? str.charAt(pos) : -1; //if out of bound return -1 if not return that character
        }

        private boolean eat(int charToEat) {
            if (ch == charToEat) {          //if current character match return true
                nextChar();                 //move forward so we do not read this position again
                return true;
            }
            return false;
        }

        double parse() {
            nextChar(); //change from -1 to 0
            double result = parseExpression(); //call parseExpression the get result
            if (pos < str.length()) { //to check if all the position is read
                throw new RuntimeException("Unexpected character: " + (char) ch);
            }
            return result;
        }

        private double parseExpression() { //Handle lowest priority + and -
            double result = parseTerm();
            while (true) { //keep looking for + and -
                if (eat('+')) result += parseTerm();       //If + is detected result += parseterm()
                else if (eat('-')) result -= parseTerm();  //If - is detected result -= parseterm()
                else return result;  //If not found return result
            }
        }

        private double parseTerm() { //Handle * and /
            double result = parseFactor();
            while (true) {  //keep looking for * and /
                if (eat('*')) result *= parseFactor();      //If * is detected result *= parseFactor()
                else if (eat('/')) result /= parseFactor(); //If / is detected result /= parseFactor()
                else return result;
            }
        }

        private double parseFactor() { //Highest Priority Handle first
            if (eat('+')) return parseFactor();    //if char is + and eat then positive
            if (eat('-')) return -parseFactor();   //if char is - and eat then negative

            double value;   //result
            int startPos = this.pos;      //current position
            if (eat('(')) {     //if current char is ( call parseExpression
                value = parseExpression();   //use parseExpression because this is the highest priority can expression inside is calculated seperately
                if (!eat(')')) {   //If ')' is missing then throw exception
                    throw new RuntimeException("Missing closing parenthesis");
                }
            } else if ((ch >= '0' && ch <= '9') || ch == '.') { //If detect number
                while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();  //while the next character is still number
                value = Double.parseDouble(str.substring(startPos, this.pos));  //change string that we find to number
            } else if (ch >= 'a' && ch <= 'z') { //If alphabet is detected
                while (ch >= 'a' && ch <= 'z') nextChar();  //while next character is still alphabet
                String func = str.substring(startPos, this.pos);  //create a string from start pos to current position
                if (func.equals("x")) { //If the func is x then return value
                    value = xVal;
                } else {    //If not mean the func is x
                    value = parseFactor();  //do parseFactor again this is ( ) inside the function
                    switch (func) {
                        case "sqrt": value = Math.sqrt(value); break; // Square root
                        case "sin":  value = Math.sin(value); break;  // Sine (radians)
                        case "cos":  value = Math.cos(value); break;  // Cosine
                        case "tan":  value = Math.tan(value); break;  // Tangent
                        case "abs":  value = Math.abs(value); break;  // Absolute value
                        default: throw new RuntimeException("Unknown function: " + func); //If not in this case throw exception
                    }
                }
            } else { //other character throw exception
                throw new RuntimeException("Unexpected character: " + (char) ch);
            }

            if (eat('^')) value = Math.pow(value, parseFactor()); //If ^ is detected the value do exponential operation it is like a^( )
            return value;
        }
    }
}