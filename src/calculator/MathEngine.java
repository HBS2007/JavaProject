package calculator;

import java.util.*;

/**
 * MathEngine: Core mathematical logic using the Shunting-Yard algorithm.
 * Handles expression parsing, order of operations, and scientific functions.
 * Completely separated from UI concerns.
 */
public class MathEngine {

    /** Trigonometric mode: true = degrees, false = radians */
    private boolean degreeMode = true;

    public void setDegreeMode(boolean degreeMode) {
        this.degreeMode = degreeMode;
    }

    public boolean isDegreeMode() {
        return degreeMode;
    }

    /**
     * Evaluates a mathematical expression string.
     * Supports: +, -, *, /, ^, %, parentheses, and scientific functions.
     *
     * @param expression The expression string to evaluate
     * @return The computed result as a double
     * @throws CalculatorException on invalid syntax or math errors
     */
    public double evaluate(String expression) throws CalculatorException {
        if (expression == null || expression.trim().isEmpty()) {
            throw new CalculatorException("Empty expression");
        }

        try {
            List<Token> tokens = tokenize(expression.trim());
            List<Token> rpn = shuntingYard(tokens);
            return evaluateRPN(rpn);
        } catch (CalculatorException e) {
            throw e;
        } catch (Exception e) {
            throw new CalculatorException("Invalid expression: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Tokenizer
    // -------------------------------------------------------------------------

    /**
     * Converts the raw expression string into a list of typed tokens.
     */
    private List<Token> tokenize(String expr) throws CalculatorException {
        List<Token> tokens = new ArrayList<>();
        int i = 0;

        while (i < expr.length()) {
            char c = expr.charAt(i);

            // Skip whitespace
            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }

            // Numbers (including decimals)
            if (Character.isDigit(c) || (c == '.' && i + 1 < expr.length() && Character.isDigit(expr.charAt(i + 1)))) {
                StringBuilder num = new StringBuilder();
                while (i < expr.length() && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
                    num.append(expr.charAt(i++));
                }
                tokens.add(new Token(Token.Type.NUMBER, num.toString()));
                continue;
            }

            // Functions and constants (alphabetic)
            if (Character.isLetter(c)) {
                StringBuilder word = new StringBuilder();
                while (i < expr.length() && (Character.isLetter(expr.charAt(i)) || expr.charAt(i) == '_')) {
                    word.append(expr.charAt(i++));
                }
                String w = word.toString().toLowerCase();
                // Constants
                if (w.equals("pi") || w.equals("π")) {
                    tokens.add(new Token(Token.Type.NUMBER, String.valueOf(Math.PI)));
                } else if (w.equals("e")) {
                    tokens.add(new Token(Token.Type.NUMBER, String.valueOf(Math.E)));
                } else if (isFunction(w)) {
                    tokens.add(new Token(Token.Type.FUNCTION, w));
                } else {
                    throw new CalculatorException("Unknown identifier: " + w);
                }
                continue;
            }

            // Operators and parentheses
            switch (c) {
                case '+': tokens.add(new Token(Token.Type.OPERATOR, "+")); break;
                case '-':
                    // Unary minus: if previous token is absent, operator, or '('
                    if (tokens.isEmpty() ||
                        tokens.get(tokens.size() - 1).type == Token.Type.OPERATOR ||
                        tokens.get(tokens.size() - 1).value.equals("(")) {
                        tokens.add(new Token(Token.Type.FUNCTION, "neg"));
                    } else {
                        tokens.add(new Token(Token.Type.OPERATOR, "-"));
                    }
                    break;
                case '*': tokens.add(new Token(Token.Type.OPERATOR, "*")); break;
                case '×': tokens.add(new Token(Token.Type.OPERATOR, "*")); break;
                case '/': tokens.add(new Token(Token.Type.OPERATOR, "/")); break;
                case '÷': tokens.add(new Token(Token.Type.OPERATOR, "/")); break;
                case '^': tokens.add(new Token(Token.Type.OPERATOR, "^")); break;
                case '%': tokens.add(new Token(Token.Type.OPERATOR, "%")); break;
                case '(': tokens.add(new Token(Token.Type.LEFT_PAREN, "(")); break;
                case ')': tokens.add(new Token(Token.Type.RIGHT_PAREN, ")")); break;
                default:
                    throw new CalculatorException("Unknown character: " + c);
            }
            i++;
        }
        return tokens;
    }

    private boolean isFunction(String s) {
        Set<String> funcs = new HashSet<>(Arrays.asList(
            "sin", "cos", "tan", "asin", "acos", "atan",
            "sinh", "cosh", "tanh",
            "log", "log10", "log2", "ln",
            "sqrt", "cbrt", "abs", "neg",
            "exp", "ceil", "floor", "round", "fact"
        ));
        return funcs.contains(s);
    }

    // -------------------------------------------------------------------------
    // Shunting-Yard Algorithm
    // -------------------------------------------------------------------------

    /**
     * Converts infix token list to Reverse Polish Notation (postfix).
     * Correctly handles operator precedence and associativity.
     */
    private List<Token> shuntingYard(List<Token> tokens) throws CalculatorException {
        List<Token> output = new ArrayList<>();
        Deque<Token> operatorStack = new ArrayDeque<>();

        for (Token token : tokens) {
            switch (token.type) {
                case NUMBER:
                    output.add(token);
                    break;
                case FUNCTION:
                    operatorStack.push(token);
                    break;
                case OPERATOR:
                    while (!operatorStack.isEmpty() &&
                           operatorStack.peek().type == Token.Type.OPERATOR &&
                           ((precedence(operatorStack.peek().value) > precedence(token.value)) ||
                            (precedence(operatorStack.peek().value) == precedence(token.value) && isLeftAssociative(token.value))) &&
                           !operatorStack.peek().value.equals("(")) {
                        output.add(operatorStack.pop());
                    }
                    operatorStack.push(token);
                    break;
                case LEFT_PAREN:
                    operatorStack.push(token);
                    break;
                case RIGHT_PAREN:
                    while (!operatorStack.isEmpty() && !operatorStack.peek().value.equals("(")) {
                        output.add(operatorStack.pop());
                    }
                    if (operatorStack.isEmpty()) {
                        throw new CalculatorException("Mismatched parentheses");
                    }
                    operatorStack.pop(); // discard '('
                    if (!operatorStack.isEmpty() && operatorStack.peek().type == Token.Type.FUNCTION) {
                        output.add(operatorStack.pop());
                    }
                    break;
            }
        }

        while (!operatorStack.isEmpty()) {
            Token top = operatorStack.pop();
            if (top.value.equals("(") || top.value.equals(")")) {
                throw new CalculatorException("Mismatched parentheses");
            }
            output.add(top);
        }

        return output;
    }

    private int precedence(String op) {
        switch (op) {
            case "+": case "-": return 1;
            case "*": case "/": case "%": return 2;
            case "^": return 3;
            default: return 0;
        }
    }

    private boolean isLeftAssociative(String op) {
        return !op.equals("^");
    }

    // -------------------------------------------------------------------------
    // RPN Evaluator
    // -------------------------------------------------------------------------

    /**
     * Evaluates a Reverse Polish Notation token list using a stack.
     */
    private double evaluateRPN(List<Token> rpn) throws CalculatorException {
        Deque<Double> stack = new ArrayDeque<>();

        for (Token token : rpn) {
            if (token.type == Token.Type.NUMBER) {
                stack.push(Double.parseDouble(token.value));
            } else if (token.type == Token.Type.FUNCTION) {
                if (stack.isEmpty()) throw new CalculatorException("Invalid expression");
                double a = stack.pop();
                stack.push(applyFunction(token.value, a));
            } else if (token.type == Token.Type.OPERATOR) {
                if (stack.size() < 2) throw new CalculatorException("Invalid expression");
                double b = stack.pop();
                double a = stack.pop();
                stack.push(applyOperator(token.value, a, b));
            }
        }

        if (stack.size() != 1) {
            throw new CalculatorException("Invalid expression");
        }

        double result = stack.pop();
        if (Double.isNaN(result)) throw new CalculatorException("Result is undefined (NaN)");
        if (Double.isInfinite(result)) throw new CalculatorException("Result is infinite (division by zero?)");
        return result;
    }

    private double applyOperator(String op, double a, double b) throws CalculatorException {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/":
                if (b == 0) throw new CalculatorException("Division by zero");
                return a / b;
            case "^": return Math.pow(a, b);
            case "%":
                if (b == 0) throw new CalculatorException("Modulo by zero");
                return a % b;
            default: throw new CalculatorException("Unknown operator: " + op);
        }
    }

    private double applyFunction(String func, double x) throws CalculatorException {
        double angleRad = degreeMode ? Math.toRadians(x) : x;

        switch (func) {
            case "sin":   return Math.sin(angleRad);
            case "cos":   return Math.cos(angleRad);
            case "tan":
                if (degreeMode && (x % 180 == 90)) throw new CalculatorException("tan is undefined at 90°");
                return Math.tan(angleRad);
            case "asin":
                if (x < -1 || x > 1) throw new CalculatorException("asin: input must be in [-1, 1]");
                return degreeMode ? Math.toDegrees(Math.asin(x)) : Math.asin(x);
            case "acos":
                if (x < -1 || x > 1) throw new CalculatorException("acos: input must be in [-1, 1]");
                return degreeMode ? Math.toDegrees(Math.acos(x)) : Math.acos(x);
            case "atan":
                return degreeMode ? Math.toDegrees(Math.atan(x)) : Math.atan(x);
            case "sinh":  return Math.sinh(x);
            case "cosh":  return Math.cosh(x);
            case "tanh":  return Math.tanh(x);
            case "log":
            case "log10":
                if (x <= 0) throw new CalculatorException("log: input must be positive");
                return Math.log10(x);
            case "ln":
                if (x <= 0) throw new CalculatorException("ln: input must be positive");
                return Math.log(x);
            case "log2":
                if (x <= 0) throw new CalculatorException("log2: input must be positive");
                return Math.log(x) / Math.log(2);
            case "sqrt":
                if (x < 0) throw new CalculatorException("sqrt: input must be non-negative");
                return Math.sqrt(x);
            case "cbrt":  return Math.cbrt(x);
            case "abs":   return Math.abs(x);
            case "neg":   return -x;
            case "exp":   return Math.exp(x);
            case "ceil":  return Math.ceil(x);
            case "floor": return Math.floor(x);
            case "round": return (double) Math.round(x);
            case "fact":
                if (x < 0 || x != Math.floor(x)) throw new CalculatorException("Factorial: non-negative integers only");
                return factorial((int) x);
            default: throw new CalculatorException("Unknown function: " + func);
        }
    }

    private double factorial(int n) throws CalculatorException {
        if (n > 20) throw new CalculatorException("Factorial too large (max 20!)");
        double result = 1;
        for (int i = 2; i <= n; i++) result *= i;
        return result;
    }

    // -------------------------------------------------------------------------
    // Inner Classes
    // -------------------------------------------------------------------------

    /** Represents a single lexical token in the expression */
    static class Token {
        enum Type { NUMBER, OPERATOR, FUNCTION, LEFT_PAREN, RIGHT_PAREN }
        final Type type;
        final String value;

        Token(Type type, String value) {
            this.type = type;
            this.value = value;
        }

        @Override
        public String toString() {
            return "[" + type + ":" + value + "]";
        }
    }
}
