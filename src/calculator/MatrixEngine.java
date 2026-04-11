package calculator;

/**
 * MatrixEngine: Pure mathematical logic for all matrix operations.
 * No UI code. Completely separated from MatrixDialog.
 *
 * Supported operations:
 *   - Addition, Subtraction
 *   - Scalar Multiplication
 *   - Matrix Multiplication
 *   - Transpose
 *   - Determinant (up to any size via LU decomposition)
 *   - Inverse (via Gauss-Jordan elimination)
 *   - Rank
 *   - Trace
 *   - Power (A^n for integer n)
 *   - Row Echelon Form (REF)
 *   - Reduced Row Echelon Form (RREF)
 *   - LU Decomposition (returns L and U as formatted string)
 *   - Eigenvalues (2×2 only, via characteristic polynomial)
 */
public class MatrixEngine {

    private static final double EPSILON = 1e-10;

    // -------------------------------------------------------------------------
    // Basic Operations
    // -------------------------------------------------------------------------

    /** A + B */
    public Matrix add(Matrix a, Matrix b) throws CalculatorException {
        checkSameSize(a, b, "Addition");
        double[][] result = new double[a.rows][a.cols];
        for (int i = 0; i < a.rows; i++)
            for (int j = 0; j < a.cols; j++)
                result[i][j] = a.get(i, j) + b.get(i, j);
        return new Matrix(result);
    }

    /** A - B */
    public Matrix subtract(Matrix a, Matrix b) throws CalculatorException {
        checkSameSize(a, b, "Subtraction");
        double[][] result = new double[a.rows][a.cols];
        for (int i = 0; i < a.rows; i++)
            for (int j = 0; j < a.cols; j++)
                result[i][j] = a.get(i, j) - b.get(i, j);
        return new Matrix(result);
    }

    /** scalar × A */
    public Matrix scalarMultiply(Matrix a, double scalar) throws CalculatorException {
        double[][] result = new double[a.rows][a.cols];
        for (int i = 0; i < a.rows; i++)
            for (int j = 0; j < a.cols; j++)
                result[i][j] = a.get(i, j) * scalar;
        return new Matrix(result);
    }

    /** A × B (matrix multiplication) */
    public Matrix multiply(Matrix a, Matrix b) throws CalculatorException {
        if (a.cols != b.rows) {
            throw new CalculatorException(
                "Matrix multiply: A cols (" + a.cols + ") must equal B rows (" + b.rows + ")");
        }
        double[][] result = new double[a.rows][b.cols];
        for (int i = 0; i < a.rows; i++)
            for (int j = 0; j < b.cols; j++)
                for (int k = 0; k < a.cols; k++)
                    result[i][j] += a.get(i, k) * b.get(k, j);
        return new Matrix(result);
    }

    /** Transpose of A */
    public Matrix transpose(Matrix a) throws CalculatorException {
        double[][] result = new double[a.cols][a.rows];
        for (int i = 0; i < a.rows; i++)
            for (int j = 0; j < a.cols; j++)
                result[j][i] = a.get(i, j);
        return new Matrix(result);
    }

    // -------------------------------------------------------------------------
    // Scalar Results
    // -------------------------------------------------------------------------

    /** Determinant via LU decomposition with partial pivoting. */
    public double determinant(Matrix a) throws CalculatorException {
        checkSquare(a, "Determinant");
        int n = a.rows;
        double[][] lu = a.toArray();
        int sign = 1;

        for (int col = 0; col < n; col++) {
            // Find pivot
            int pivot = col;
            for (int row = col + 1; row < n; row++) {
                if (Math.abs(lu[row][col]) > Math.abs(lu[pivot][col])) pivot = row;
            }
            if (pivot != col) {
                double[] tmp = lu[col]; lu[col] = lu[pivot]; lu[pivot] = tmp;
                sign = -sign;
            }
            if (Math.abs(lu[col][col]) < EPSILON) return 0.0;
            for (int row = col + 1; row < n; row++) {
                double factor = lu[row][col] / lu[col][col];
                for (int k = col; k < n; k++) {
                    lu[row][k] -= factor * lu[col][k];
                }
            }
        }

        double det = sign;
        for (int i = 0; i < n; i++) det *= lu[i][i];
        return Math.abs(det) < EPSILON ? 0.0 : det;
    }

    /** Trace (sum of main diagonal). */
    public double trace(Matrix a) throws CalculatorException {
        checkSquare(a, "Trace");
        double sum = 0;
        for (int i = 0; i < a.rows; i++) sum += a.get(i, i);
        return sum;
    }

    /** Rank via Gaussian elimination. */
    public int rank(Matrix a) throws CalculatorException {
        double[][] m = a.toArray();
        int rows = a.rows, cols = a.cols;
        int rank = 0;
        boolean[] rowUsed = new boolean[rows];

        for (int col = 0; col < cols; col++) {
            int pivot = -1;
            for (int row = 0; row < rows; row++) {
                if (!rowUsed[row] && Math.abs(m[row][col]) > EPSILON) {
                    pivot = row; break;
                }
            }
            if (pivot == -1) continue;
            rowUsed[pivot] = true;
            rank++;
            double pivotVal = m[pivot][col];
            for (int k = col; k < cols; k++) m[pivot][k] /= pivotVal;
            for (int row = 0; row < rows; row++) {
                if (row != pivot && Math.abs(m[row][col]) > EPSILON) {
                    double factor = m[row][col];
                    for (int k = col; k < cols; k++) m[row][k] -= factor * m[pivot][k];
                }
            }
        }
        return rank;
    }

    // -------------------------------------------------------------------------
    // Matrix Results
    // -------------------------------------------------------------------------

    /** Inverse via Gauss-Jordan elimination. */
    public Matrix inverse(Matrix a) throws CalculatorException {
        checkSquare(a, "Inverse");
        int n = a.rows;
        double det = determinant(a);
        if (Math.abs(det) < EPSILON) {
            throw new CalculatorException("Matrix is singular (determinant = 0), inverse does not exist");
        }

        // Augment [A | I]
        double[][] aug = new double[n][2 * n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) aug[i][j] = a.get(i, j);
            aug[i][i + n] = 1.0;
        }

        // Forward elimination with partial pivoting
        for (int col = 0; col < n; col++) {
            int pivot = col;
            for (int row = col + 1; row < n; row++) {
                if (Math.abs(aug[row][col]) > Math.abs(aug[pivot][col])) pivot = row;
            }
            double[] tmp = aug[col]; aug[col] = aug[pivot]; aug[pivot] = tmp;

            double pivotVal = aug[col][col];
            for (int k = 0; k < 2 * n; k++) aug[col][k] /= pivotVal;

            for (int row = 0; row < n; row++) {
                if (row != col) {
                    double factor = aug[row][col];
                    for (int k = 0; k < 2 * n; k++) aug[row][k] -= factor * aug[col][k];
                }
            }
        }

        // Extract right half
        double[][] inv = new double[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                inv[i][j] = aug[i][j + n];

        return new Matrix(inv);
    }

    /** A^n for integer n (n >= 0). For n < 0, returns inverse^|n|. */
    public Matrix power(Matrix a, int n) throws CalculatorException {
        checkSquare(a, "Matrix Power");
        if (n < 0) return power(inverse(a), -n);
        if (n == 0) return Matrix.identity(a.rows);
        Matrix result = Matrix.identity(a.rows);
        Matrix base = a;
        int exp = n;
        while (exp > 0) {
            if ((exp & 1) == 1) result = multiply(result, base);
            base = multiply(base, base);
            exp >>= 1;
        }
        return result;
    }

    /** Row Echelon Form (REF). */
    public Matrix rowEchelon(Matrix a) throws CalculatorException {
        double[][] m = a.toArray();
        int rows = a.rows, cols = a.cols;
        int pivotRow = 0;

        for (int col = 0; col < cols && pivotRow < rows; col++) {
            int pivot = pivotRow;
            for (int row = pivotRow + 1; row < rows; row++) {
                if (Math.abs(m[row][col]) > Math.abs(m[pivot][col])) pivot = row;
            }
            if (Math.abs(m[pivot][col]) < EPSILON) continue;

            double[] tmp = m[pivotRow]; m[pivotRow] = m[pivot]; m[pivot] = tmp;

            double pivotVal = m[pivotRow][col];
            for (int k = col; k < cols; k++) m[pivotRow][k] /= pivotVal;

            for (int row = pivotRow + 1; row < rows; row++) {
                double factor = m[row][col];
                for (int k = col; k < cols; k++) m[row][k] -= factor * m[pivotRow][k];
            }
            pivotRow++;
        }
        return new Matrix(m);
    }

    /** Reduced Row Echelon Form (RREF). */
    public Matrix rref(Matrix a) throws CalculatorException {
        double[][] m = a.toArray();
        int rows = a.rows, cols = a.cols;
        int pivotRow = 0;

        for (int col = 0; col < cols && pivotRow < rows; col++) {
            int pivot = pivotRow;
            for (int row = pivotRow + 1; row < rows; row++) {
                if (Math.abs(m[row][col]) > Math.abs(m[pivot][col])) pivot = row;
            }
            if (Math.abs(m[pivot][col]) < EPSILON) continue;

            double[] tmp = m[pivotRow]; m[pivotRow] = m[pivot]; m[pivot] = tmp;

            double pivotVal = m[pivotRow][col];
            for (int k = 0; k < cols; k++) m[pivotRow][k] /= pivotVal;

            for (int row = 0; row < rows; row++) {
                if (row != pivotRow) {
                    double factor = m[row][col];
                    for (int k = 0; k < cols; k++) m[row][k] -= factor * m[pivotRow][k];
                }
            }
            pivotRow++;
        }
        return new Matrix(m);
    }

    /**
     * LU Decomposition (Doolittle method with partial pivoting).
     * Returns a formatted string showing L and U matrices.
     */
    public String luDecomposition(Matrix a) throws CalculatorException {
        checkSquare(a, "LU Decomposition");
        int n = a.rows;
        double[][] L = new double[n][n];
        double[][] U = a.toArray();

        for (int col = 0; col < n; col++) {
            // Find pivot
            int pivot = col;
            for (int row = col + 1; row < n; row++) {
                if (Math.abs(U[row][col]) > Math.abs(U[pivot][col])) pivot = row;
            }
            double[] tmpU = U[col]; U[col] = U[pivot]; U[pivot] = tmpU;
            double[] tmpL = L[col]; L[col] = L[pivot]; L[pivot] = tmpL;

            L[col][col] = 1.0;
            if (Math.abs(U[col][col]) < EPSILON) continue;

            for (int row = col + 1; row < n; row++) {
                L[row][col] = U[row][col] / U[col][col];
                for (int k = col; k < n; k++) {
                    U[row][k] -= L[row][col] * U[col][k];
                }
            }
        }

        Matrix matL = new Matrix(L);
        Matrix matU = new Matrix(U);
        return "L =\n" + matL + "\n\nU =\n" + matU;
    }

    /**
     * Eigenvalues for 2×2 matrices only.
     * Solves characteristic polynomial: λ² - trace·λ + det = 0
     */
    public String eigenvalues2x2(Matrix a) throws CalculatorException {
        checkSquare(a, "Eigenvalues");
        if (a.rows != 2) {
            throw new CalculatorException("Eigenvalues are only supported for 2×2 matrices in this calculator");
        }
        double tr = trace(a);
        double det = determinant(a);
        double discriminant = tr * tr - 4 * det;

        if (discriminant < 0) {
            double real = tr / 2.0;
            double imag = Math.sqrt(-discriminant) / 2.0;
            return String.format("λ₁ = %.4f + %.4fi\nλ₂ = %.4f - %.4fi", real, imag, real, imag);
        } else {
            double lambda1 = (tr + Math.sqrt(discriminant)) / 2.0;
            double lambda2 = (tr - Math.sqrt(discriminant)) / 2.0;
            return String.format("λ₁ = %.4f\nλ₂ = %.4f", lambda1, lambda2);
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private void checkSquare(Matrix m, String op) throws CalculatorException {
        if (!m.isSquare()) {
            throw new CalculatorException(op + " requires a square matrix (got " + m.rows + "×" + m.cols + ")");
        }
    }

    private void checkSameSize(Matrix a, Matrix b, String op) throws CalculatorException {
        if (!a.sameSize(b)) {
            throw new CalculatorException(op + ": matrices must have the same dimensions ("
                + a.rows + "×" + a.cols + " vs " + b.rows + "×" + b.cols + ")");
        }
    }
}
