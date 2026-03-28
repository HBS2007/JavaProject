package calculator;

/**
 * CalculatorException: Custom exception for calculator-specific errors.
 * Provides user-friendly error messages for display in the UI.
 */
public class CalculatorException extends Exception {

    public CalculatorException(String message) {
        super(message);
    }

    public CalculatorException(String message, Throwable cause) {
        super(message, cause);
    }
}
