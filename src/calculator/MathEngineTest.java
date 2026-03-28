package calculator;

/**
 * MathEngineTest: Manual unit tests for the MathEngine class.
 * Tests arithmetic, scientific functions, edge cases, and error handling.
 *
 * Run this class independently to validate logic before UI integration.
 */
public class MathEngineTest {

    private static final MathEngine engine = new MathEngine();
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("=== Scientific Calculator - MathEngine Unit Tests ===\n");

        // Basic Arithmetic
        testEquals("Addition",          "2+3",         5.0);
        testEquals("Subtraction",       "10-4",        6.0);
        testEquals("Multiplication",    "6*7",         42.0);
        testEquals("Division",          "15/4",        3.75);
        testEquals("Exponent",          "2^10",        1024.0);
        testEquals("Modulo",            "17%5",        2.0);
        testEquals("Negative number",   "-5+3",       -2.0);
        testEquals("Unary minus",       "-(-4)",        4.0);

        // Order of Operations
        testEquals("PEMDAS 1",          "2+3*4",       14.0);
        testEquals("PEMDAS 2",          "(2+3)*4",     20.0);
        testEquals("PEMDAS 3",          "10-2^3",       2.0);
        testEquals("Nested parens",     "((2+3)*(4-1))", 15.0);
        testEquals("Chained ops",       "100/5/4",      5.0);

        // Scientific Functions (Degree mode)
        engine.setDegreeMode(true);
        testApprox("sin(0°)",           "sin(0)",      0.0,      1e-10);
        testApprox("sin(90°)",          "sin(90)",     1.0,      1e-10);
        testApprox("cos(0°)",           "cos(0)",      1.0,      1e-10);
        testApprox("cos(180°)",         "cos(180)",   -1.0,      1e-10);
        testApprox("tan(45°)",          "tan(45)",     1.0,      1e-10);

        // Scientific Functions (Radian mode)
        engine.setDegreeMode(false);
        testApprox("sin(π/2) rad",      "sin(pi/2)",   1.0,      1e-10);
        testApprox("cos(π) rad",        "cos(pi)",    -1.0,      1e-10);
        testApprox("tan(π/4) rad",      "tan(pi/4)",   1.0,      1e-10);

        // Inverse trig (rad mode)
        testApprox("asin(1)",           "asin(1)",     Math.PI/2, 1e-10);
        testApprox("acos(1)",           "acos(1)",     0.0,      1e-10);
        testApprox("atan(1)",           "atan(1)",     Math.PI/4, 1e-10);

        // Logarithms
        engine.setDegreeMode(true);
        testApprox("log(100)",          "log(100)",    2.0,      1e-10);
        testApprox("log(1)",            "log(1)",      0.0,      1e-10);
        testApprox("ln(e)",             "ln(e)",       1.0,      1e-10);
        testApprox("ln(1)",             "ln(1)",       0.0,      1e-10);

        // Roots & Powers
        testApprox("sqrt(144)",         "sqrt(144)",  12.0,      1e-10);
        testApprox("cbrt(27)",          "cbrt(27)",    3.0,      1e-10);
        testEquals("x^2",               "5^2",         25.0);
        testEquals("Negative exponent", "2^-3",        0.125);

        // Constants
        testApprox("pi",                "pi",          Math.PI,   1e-10);
        testApprox("e",                 "e",           Math.E,    1e-10);
        testApprox("2*pi",              "2*pi",        2*Math.PI, 1e-10);

        // Factorial
        testEquals("0!",                "fact(0)",     1.0);
        testEquals("5!",                "fact(5)",    120.0);
        testEquals("10!",               "fact(10)",   3628800.0);

        // Absolute value
        testEquals("abs(-7)",           "abs(-7)",     7.0);
        testEquals("abs(7)",            "abs(7)",      7.0);

        // Exp
        testApprox("exp(0)",            "exp(0)",      1.0,      1e-10);
        testApprox("exp(1)",            "exp(1)",      Math.E,   1e-10);

        // Floor / Ceil
        testEquals("floor(3.7)",        "floor(3.7)",  3.0);
        testEquals("ceil(3.2)",         "ceil(3.2)",   4.0);

        // Complex expressions
        testApprox("Compound 1",  "sin(30)+cos(60)",   1.0,      1e-10);
        testApprox("Compound 2",  "sqrt(3^2+4^2)",     5.0,      1e-10);
        testApprox("Compound 3",  "log(10^5)",         5.0,      1e-10);
        testApprox("Compound 4",  "2^3+sqrt(16)-1",   11.0,      1e-10);

        // --- Error Cases ---
        testError("Division by zero",        "5/0");
        testError("sqrt negative",           "sqrt(-1)");
        testError("log zero",                "log(0)");
        testError("log negative",            "log(-5)");
        testError("asin out of range",       "asin(2)");
        testError("Mismatched parens open",  "(2+3");
        testError("Mismatched parens close", "2+3)");
        testError("Unknown identifier",      "xyz");
        testError("Empty expression",        "");
        testError("Factorial negative",      "fact(-1)");
        testError("Factorial float",         "fact(3.5)");
        testError("Factorial too large",     "fact(21)");

        // Summary
        System.out.println("\n=== Test Results ===");
        System.out.printf("Passed: %d  |  Failed: %d  |  Total: %d%n",
                           passed, failed, passed + failed);
        if (failed == 0) {
            System.out.println("✅ All tests PASSED!");
        } else {
            System.out.println("❌ Some tests FAILED. Review output above.");
        }
    }

    // -------------------------------------------------------------------------
    // Test Helpers
    // -------------------------------------------------------------------------

    /** Test exact double equality */
    private static void testEquals(String name, String expr, double expected) {
        try {
            double result = engine.evaluate(expr);
            if (result == expected) {
                System.out.printf("  ✓ %-30s | %s = %s%n", name, expr, formatNum(result));
                passed++;
            } else {
                System.out.printf("  ✗ %-30s | Expected %.6f, got %.6f%n", name, expected, result);
                failed++;
            }
        } catch (CalculatorException e) {
            System.out.printf("  ✗ %-30s | Exception: %s%n", name, e.getMessage());
            failed++;
        }
    }

    /** Test double with epsilon tolerance */
    private static void testApprox(String name, String expr, double expected, double epsilon) {
        try {
            double result = engine.evaluate(expr);
            if (Math.abs(result - expected) <= epsilon) {
                System.out.printf("  ✓ %-30s | %s ≈ %s%n", name, expr, formatNum(result));
                passed++;
            } else {
                System.out.printf("  ✗ %-30s | Expected ~%.10f, got %.10f%n", name, expected, result);
                failed++;
            }
        } catch (CalculatorException e) {
            System.out.printf("  ✗ %-30s | Exception: %s%n", name, e.getMessage());
            failed++;
        }
    }

    /** Test that an expression throws CalculatorException */
    private static void testError(String name, String expr) {
        try {
            double result = engine.evaluate(expr);
            System.out.printf("  ✗ %-30s | Expected error, got: %.6f%n", name, result);
            failed++;
        } catch (CalculatorException e) {
            System.out.printf("  ✓ %-30s | Correctly threw: %s%n", name, e.getMessage());
            passed++;
        }
    }

    private static String formatNum(double v) {
        if (v == Math.floor(v) && Math.abs(v) < 1e15) return String.valueOf((long) v);
        return String.format("%.6f", v);
    }
}
