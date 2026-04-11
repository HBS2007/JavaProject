package calculator;

/**
 * CalculusEngine: Numerical calculus — differentiation and integration.
 *
 * Differentiation : Central-difference method  O(h²) accuracy
 * Integration     : Adaptive Simpson's 1/3 rule — recursively halves
 *                   intervals until error estimate < tolerance
 *
 * Supported variables:
 *   Single integral / derivative  →  x
 *   Double integral               →  x, y
 *   Triple integral               →  x, y, z
 *
 * Expressions use the same syntax as MathEngine (sin, cos, log, ^, pi, etc.)
 */
public class CalculusEngine {

    private static final double H       = 1e-7;  // central-difference step
    private static final double TOL     = 1e-6;  // adaptive Simpson tolerance
    private static final int    MAX_REC = 50;    // max recursion depth guard

    // -------------------------------------------------------------------------
    // Derivative
    // -------------------------------------------------------------------------

    /**
     * n-th derivative of f(x) at x = point  (1 ≤ order ≤ 5).
     * Uses repeated central differences: each pass costs 2 evaluations,
     * so order-5 costs 2^5 = 32 evaluations.
     */
    public double nthDerivative(String expr, double point, int order)
            throws CalculatorException {
        if (order < 1) throw new CalculatorException("Derivative order must be ≥ 1");
        if (order > 5) throw new CalculatorException("Maximum supported order is 5");
        return centralDiff(expr, point, order);
    }

    /** Recursive central-difference helper. */
    private double centralDiff(String expr, double x, int order)
            throws CalculatorException {
        if (order == 0) {
            return new MathEngine().evaluate(substitute(expr, "x", x));
        }
        double fwd = centralDiff(expr, x + H, order - 1);
        double bwd = centralDiff(expr, x - H, order - 1);
        return (fwd - bwd) / (2.0 * H);
    }

    // -------------------------------------------------------------------------
    // Single integral  ∫_a^b f(x) dx
    // -------------------------------------------------------------------------

    public double integrate(String expr, double a, double b)
            throws CalculatorException {
        return adaptiveSimpsonsX(new MathEngine(), expr, a, b, TOL, 0);
    }

    private double adaptiveSimpsonsX(MathEngine eng, String expr,
                                     double a, double b,
                                     double tol, int depth)
            throws CalculatorException {
        double m  = (a + b) / 2.0;
        double fa = eng.evaluate(substitute(expr, "x", a));
        double fm = eng.evaluate(substitute(expr, "x", m));
        double fb = eng.evaluate(substitute(expr, "x", b));
        double whole = simpson(fa, fm, fb, b - a);

        double lm  = (a + m) / 2.0;
        double rm  = (m + b) / 2.0;
        double flm = eng.evaluate(substitute(expr, "x", lm));
        double frm = eng.evaluate(substitute(expr, "x", rm));
        double left  = simpson(fa, flm, fm, m - a);
        double right = simpson(fm, frm, fb, b - m);

        if (depth >= MAX_REC || Math.abs(left + right - whole) <= 15.0 * tol) {
            return left + right + (left + right - whole) / 15.0; // Richardson extrapolation
        }
        return adaptiveSimpsonsX(eng, expr, a, m, tol / 2, depth + 1)
             + adaptiveSimpsonsX(eng, expr, m, b, tol / 2, depth + 1);
    }

    // -------------------------------------------------------------------------
    // Double integral  ∫_yA^yB ∫_xA^xB f(x,y) dx dy
    // -------------------------------------------------------------------------

    public double doubleIntegral(String expr,
                                 double xA, double xB,
                                 double yA, double yB)
            throws CalculatorException {
        return adaptiveSimpsonsY(expr, xA, xB, yA, yB, TOL, 0);
    }

    /** Outer loop over y; for each y evaluates the inner x integral. */
    private double adaptiveSimpsonsY(String expr,
                                     double xA, double xB,
                                     double yA, double yB,
                                     double tol, int depth)
            throws CalculatorException {
        double m  = (yA + yB) / 2.0;
        double fa = innerX(expr, xA, xB, yA);
        double fm = innerX(expr, xA, xB, m);
        double fb = innerX(expr, xA, xB, yB);
        double whole = simpson(fa, fm, fb, yB - yA);

        double lm  = (yA + m) / 2.0;
        double rm  = (m + yB) / 2.0;
        double flm = innerX(expr, xA, xB, lm);
        double frm = innerX(expr, xA, xB, rm);
        double left  = simpson(fa, flm, fm, m  - yA);
        double right = simpson(fm, frm, fb, yB - m);

        if (depth >= MAX_REC || Math.abs(left + right - whole) <= 15.0 * tol) {
            return left + right + (left + right - whole) / 15.0;
        }
        return adaptiveSimpsonsY(expr, xA, xB, yA, m,  tol / 2, depth + 1)
             + adaptiveSimpsonsY(expr, xA, xB, m,  yB, tol / 2, depth + 1);
    }

    /** Fix y = yVal, then integrate over x. */
    private double innerX(String expr, double xA, double xB, double yVal)
            throws CalculatorException {
        String fixed = substitute(expr, "y", yVal);
        return adaptiveSimpsonsX(new MathEngine(), fixed, xA, xB, TOL, 0);
    }

    // -------------------------------------------------------------------------
    // Triple integral  ∫_zA^zB ∫_yA^yB ∫_xA^xB f(x,y,z) dx dy dz
    // -------------------------------------------------------------------------

    public double tripleIntegral(String expr,
                                 double xA, double xB,
                                 double yA, double yB,
                                 double zA, double zB)
            throws CalculatorException {
        return adaptiveSimpsonsZ(expr, xA, xB, yA, yB, zA, zB, TOL, 0);
    }

    /** Outer loop over z; for each z evaluates the double integral over x,y. */
    private double adaptiveSimpsonsZ(String expr,
                                     double xA, double xB,
                                     double yA, double yB,
                                     double zA, double zB,
                                     double tol, int depth)
            throws CalculatorException {
        double m  = (zA + zB) / 2.0;
        double fa = innerXY(expr, xA, xB, yA, yB, zA);
        double fm = innerXY(expr, xA, xB, yA, yB, m);
        double fb = innerXY(expr, xA, xB, yA, yB, zB);
        double whole = simpson(fa, fm, fb, zB - zA);

        double lm  = (zA + m) / 2.0;
        double rm  = (m + zB) / 2.0;
        double flm = innerXY(expr, xA, xB, yA, yB, lm);
        double frm = innerXY(expr, xA, xB, yA, yB, rm);
        double left  = simpson(fa, flm, fm, m  - zA);
        double right = simpson(fm, frm, fb, zB - m);

        if (depth >= MAX_REC || Math.abs(left + right - whole) <= 15.0 * tol) {
            return left + right + (left + right - whole) / 15.0;
        }
        return adaptiveSimpsonsZ(expr, xA, xB, yA, yB, zA, m,  tol / 2, depth + 1)
             + adaptiveSimpsonsZ(expr, xA, xB, yA, yB, m,  zB, tol / 2, depth + 1);
    }

    /** Fix z = zVal, then run the double integral over x,y. */
    private double innerXY(String expr,
                           double xA, double xB,
                           double yA, double yB,
                           double zVal)
            throws CalculatorException {
        String fixed = substitute(expr, "z", zVal);
        return adaptiveSimpsonsY(fixed, xA, xB, yA, yB, TOL, 0);
    }

    // -------------------------------------------------------------------------
    // Shared helpers
    // -------------------------------------------------------------------------

    /** Simpson's 1/3 rule: (h/6)(fa + 4·fm + fb) */
    private double simpson(double fa, double fm, double fb, double h) {
        return (h / 6.0) * (fa + 4.0 * fm + fb);
    }

    /**
     * Replaces every stand-alone occurrence of {@code var} in {@code expr}
     * with the numeric value {@code val}.
     *
     * Uses a regex look-around so that single-letter variable "x" is NOT
     * matched inside words like "exp", "sqrt", "pi", etc.
     *
     * Negative values are wrapped in parentheses to avoid sign-parsing issues.
     */
    public static String substitute(String expr, String var, double val) {
        String num = (val < 0) ? "(" + val + ")" : String.valueOf(val);
        return expr.replaceAll(
            "(?<![a-zA-Z0-9_])" + java.util.regex.Pattern.quote(var) + "(?![a-zA-Z0-9_])",
            num
        );
    }
}
