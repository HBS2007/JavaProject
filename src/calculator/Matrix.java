package calculator;

/**
 * Matrix: Immutable 2D matrix data structure.
 * Stores values as a double[][] grid and provides
 * basic accessors, display formatting, and validation.
 */
public class Matrix {

    private final double[][] data;
    public final int rows;
    public final int cols;

    /** Create a matrix from a 2D array (defensive copy). */
    public Matrix(double[][] data) throws CalculatorException {
        if (data == null || data.length == 0 || data[0].length == 0) {
            throw new CalculatorException("Matrix cannot be empty");
        }
        this.rows = data.length;
        this.cols = data[0].length;
        this.data = new double[rows][cols];
        for (int i = 0; i < rows; i++) {
            if (data[i].length != cols) {
                throw new CalculatorException("All rows must have the same number of columns");
            }
            System.arraycopy(data[i], 0, this.data[i], 0, cols);
        }
    }

    /** Create a zero matrix of given dimensions. */
    public static Matrix zeros(int rows, int cols) throws CalculatorException {
        return new Matrix(new double[rows][cols]);
    }

    /** Create an identity matrix of size n×n. */
    public static Matrix identity(int n) throws CalculatorException {
        double[][] d = new double[n][n];
        for (int i = 0; i < n; i++) d[i][i] = 1.0;
        return new Matrix(d);
    }

    /** Get a single value. */
    public double get(int row, int col) {
        return data[row][col];
    }

    /** Return a mutable copy of the internal data array. */
    public double[][] toArray() {
        double[][] copy = new double[rows][cols];
        for (int i = 0; i < rows; i++) {
            System.arraycopy(data[i], 0, copy[i], 0, cols);
        }
        return copy;
    }

    /** True if this matrix has equal dimensions to another. */
    public boolean sameSize(Matrix other) {
        return this.rows == other.rows && this.cols == other.cols;
    }

    /** True if this matrix is square. */
    public boolean isSquare() {
        return rows == cols;
    }

    /**
     * Formats the matrix as a multi-line string for display.
     * Example:
     *   [ 1.00   2.00 ]
     *   [ 3.00   4.00 ]
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        // Find max width for alignment
        int maxLen = 0;
        String[][] formatted = new String[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                formatted[i][j] = formatVal(data[i][j]);
                maxLen = Math.max(maxLen, formatted[i][j].length());
            }
        }
        for (int i = 0; i < rows; i++) {
            sb.append("[ ");
            for (int j = 0; j < cols; j++) {
                String val = formatted[i][j];
                // right-align each value
                sb.append(" ".repeat(maxLen - val.length())).append(val);
                if (j < cols - 1) sb.append("  ");
            }
            sb.append(" ]");
            if (i < rows - 1) sb.append("\n");
        }
        return sb.toString();
    }

    /** Compact single-line summary for display label (e.g. "3×3 Matrix"). */
    public String summary() {
        return rows + "×" + cols + " Matrix";
    }

    private String formatVal(double v) {
        if (v == Math.floor(v) && Math.abs(v) < 1e9 && !Double.isInfinite(v)) {
            return String.valueOf((long) v);
        }
        return String.format("%.4f", v);
    }
}
