package calculator;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.TitledBorder;

/**
 * MatrixDialog: Non-modal dialog for matrix operations.
 * All operation buttons are inside a JScrollPane so nothing is clipped.
 */
public class MatrixDialog extends JDialog {

    // ── Theme ─────────────────────────────────────────────────────────────────
    private static final Color BG_DARK      = new Color(18, 18, 24);
    private static final Color BG_PANEL     = new Color(28, 30, 42);
    private static final Color BG_DISPLAY   = new Color(10, 10, 16);
    private static final Color BTN_FN       = new Color(40, 44, 60);
    private static final Color BTN_FN_HOV   = new Color(60, 65, 90);
    private static final Color BTN_RED      = new Color(200, 60, 60);
    private static final Color BTN_RED_HOV  = new Color(230, 90, 90);
    private static final Color TEXT_PRIMARY = new Color(245, 245, 250);
    private static final Color TEXT_DIM     = new Color(120, 125, 150);
    private static final Color TEXT_ACCENT  = new Color(255, 149, 0);
    private static final Color BORDER_COL   = new Color(60, 65, 85);
    private static final Color CELL_BG      = new Color(35, 38, 55);
    private static final Color CELL_FG      = new Color(220, 225, 240);

    private static final Font FONT_MONO   = new Font("Courier New", Font.PLAIN, 13);
    private static final Font FONT_RESULT = new Font("Courier New", Font.PLAIN, 14);
    private static final Font FONT_BTN    = new Font("SansSerif", Font.BOLD, 12);
    private static final Font FONT_LABEL  = new Font("SansSerif", Font.BOLD, 11);

    // ── State ─────────────────────────────────────────────────────────────────
    private final MatrixEngine engine = new MatrixEngine();
    private int matrixSize = 3;

    private JTextField[][] cellsA;
    private JTextField[][] cellsB;
    private JTextField     scalarField;
    private JTextArea      resultArea;
    private JPanel         gridAreaPanel;

    // ── Constructor ───────────────────────────────────────────────────────────
    public MatrixDialog(JFrame parent) {
        super(parent, "Matrix Calculator", false);
        setBackground(BG_DARK);
        setResizable(true);
        buildUI();
        pack();
        setMinimumSize(new Dimension(820, 560));
        setLocationRelativeTo(parent);
        setVisible(true);
    }

    // ── UI construction ───────────────────────────────────────────────────────

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBackground(BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(buildTopBar(),      BorderLayout.NORTH);
        root.add(buildCenterArea(),  BorderLayout.CENTER);
        root.add(buildResultPanel(), BorderLayout.SOUTH);
        setContentPane(root);
    }

    /** Size selector row + scalar input */
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bar.setBackground(BG_DARK);

        bar.add(styledLabel("Size:"));
        for (int s = 1; s <= 6; s++) {
            final int sz = s;
            JButton btn = makeBtn(s + "×" + s, BTN_FN, BTN_FN_HOV);
            btn.setFont(new Font("SansSerif", Font.PLAIN, 11));
            btn.addActionListener(e -> changeSize(sz));
            bar.add(btn);
        }

        bar.add(Box.createHorizontalStrut(16));
        bar.add(styledLabel("Scalar / Power n:"));
        scalarField = new JTextField("2", 5);
        scalarField.setBackground(CELL_BG);
        scalarField.setForeground(CELL_FG);
        scalarField.setCaretColor(CELL_FG);
        scalarField.setFont(FONT_MONO);
        scalarField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COL),
            BorderFactory.createEmptyBorder(4, 6, 4, 6)
        ));
        bar.add(scalarField);
        return bar;
    }

    /** Matrix grids (left) + scrollable operations panel (right) */
    private JPanel buildCenterArea() {
        JPanel center = new JPanel(new BorderLayout(8, 0));
        center.setBackground(BG_DARK);

        // Matrix grids
        gridAreaPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        gridAreaPanel.setBackground(BG_DARK);
        gridAreaPanel.add(buildMatrixPanel("Matrix A", true));
        gridAreaPanel.add(buildMatrixPanel("Matrix B", false));
        center.add(gridAreaPanel, BorderLayout.CENTER);

        // Scrollable operations sidebar
        center.add(buildScrollableOps(), BorderLayout.EAST);
        return center;
    }

    /** Operations buttons wrapped in a JScrollPane — nothing gets cut off */
    private JScrollPane buildScrollableOps() {
        JPanel ops = new JPanel();
        ops.setLayout(new BoxLayout(ops, BoxLayout.Y_AXIS));
        ops.setBackground(BG_DARK);
        ops.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));

        // ── A & B ────────────────────────────────────────
        ops.add(sectionLabel("── A & B ──"));
        ops.add(opBtn("A + B",        () -> runTwo("add")));
        ops.add(opBtn("A − B",        () -> runTwo("sub")));
        ops.add(opBtn("A × B",        () -> runTwo("mul")));
        ops.add(spacer(10));

        // ── Matrix A ─────────────────────────────────────
        ops.add(sectionLabel("── Matrix A ──"));
        ops.add(opBtn("Transpose",    () -> runOne("transpose")));
        ops.add(opBtn("Determinant",  () -> runOne("det")));
        ops.add(opBtn("Inverse",      () -> runOne("inverse")));
        ops.add(opBtn("Rank",         () -> runOne("rank")));
        ops.add(opBtn("Trace",        () -> runOne("trace")));
        ops.add(opBtn("REF",          () -> runOne("ref")));
        ops.add(opBtn("RREF",         () -> runOne("rref")));
        ops.add(opBtn("LU Decomp",    () -> runOne("lu")));
        ops.add(opBtn("Eigenvalues",  () -> runOne("eigen")));
        ops.add(spacer(10));

        // ── Scalar ───────────────────────────────────────
        ops.add(sectionLabel("── Scalar (k) ──"));
        ops.add(opBtn("k × A",        () -> runScalar("smul")));
        ops.add(opBtn("A ^ n",        () -> runScalar("pow")));
        ops.add(spacer(10));

        // ── Utilities ────────────────────────────────────
        ops.add(sectionLabel("── Utilities ──"));
        ops.add(opBtn("Copy A → B",   this::copyAtoB));
        ops.add(opBtn("Clear Result", this::clearResult, BTN_RED, BTN_RED_HOV));

        // Wrap in scroll pane
        JScrollPane scroll = new JScrollPane(ops,
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.setBackground(BG_DARK);
        scroll.getViewport().setBackground(BG_DARK);
        scroll.setPreferredSize(new Dimension(155, 0));
        // Remove the scroll bar track background
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    /** Titled panel with n×n grid of editable cells + quick-fill buttons */
    private JPanel buildMatrixPanel(String title, boolean isA) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_PANEL);
        wrapper.setBorder(titledBorder(title));

        JPanel grid = new JPanel(new GridLayout(matrixSize, matrixSize, 4, 4));
        grid.setBackground(BG_PANEL);
        grid.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JTextField[][] cells = new JTextField[matrixSize][matrixSize];
        for (int i = 0; i < matrixSize; i++) {
            for (int j = 0; j < matrixSize; j++) {
                JTextField tf = new JTextField("0", 5);
                tf.setBackground(CELL_BG);
                tf.setForeground(CELL_FG);
                tf.setCaretColor(CELL_FG);
                tf.setFont(FONT_MONO);
                tf.setHorizontalAlignment(JTextField.CENTER);
                tf.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_COL),
                    BorderFactory.createEmptyBorder(4, 2, 4, 2)
                ));
                cells[i][j] = tf;
                grid.add(tf);
            }
        }
        if (isA) cellsA = cells; else cellsB = cells;

        // Quick-fill strip
        JPanel fill = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        fill.setBackground(BG_PANEL);
        JButton bzero = makeSmallBtn("Zeros");
        JButton bident = makeSmallBtn("Identity");
        JButton brand = makeSmallBtn("Random");
        bzero .addActionListener(e -> fillCells(cells, "zero"));
        bident.addActionListener(e -> fillCells(cells, "identity"));
        brand .addActionListener(e -> fillCells(cells, "random"));
        fill.add(bzero); fill.add(bident); fill.add(brand);

        wrapper.add(grid, BorderLayout.CENTER);
        wrapper.add(fill, BorderLayout.SOUTH);
        return wrapper;
    }

    /** Result display at bottom */
    private JPanel buildResultPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_DARK);
        panel.setBorder(titledBorder("Result"));
        panel.setPreferredSize(new Dimension(0, 170));

        resultArea = new JTextArea("Ready. Choose an operation from the panel →");
        resultArea.setFont(FONT_RESULT);
        resultArea.setBackground(BG_DISPLAY);
        resultArea.setForeground(TEXT_PRIMARY);
        resultArea.setCaretColor(TEXT_PRIMARY);
        resultArea.setEditable(false);
        resultArea.setLineWrap(false);
        resultArea.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JScrollPane scroll = new JScrollPane(resultArea);
        scroll.setBorder(null);
        scroll.setBackground(BG_DISPLAY);
        scroll.getViewport().setBackground(BG_DISPLAY);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ── Operations ────────────────────────────────────────────────────────────

    private void runTwo(String op) {
        try {
            Matrix a = readMatrix(cellsA, "A");
            Matrix b = readMatrix(cellsB, "B");
            Matrix result = switch (op) {
                case "add" -> engine.add(a, b);
                case "sub" -> engine.subtract(a, b);
                case "mul" -> engine.multiply(a, b);
                default    -> throw new CalculatorException("Unknown op: " + op);
            };
            String lbl = switch (op) {
                case "add" -> "A + B";
                case "sub" -> "A − B";
                case "mul" -> "A × B";
                default    -> op;
            };
            showMatrix(lbl, result);
        } catch (CalculatorException ex) { showError(ex.getMessage()); }
    }

    private void runOne(String op) {
        try {
            Matrix a = readMatrix(cellsA, "A");
            switch (op) {
                case "transpose" -> showMatrix("Transpose of A",              engine.transpose(a));
                case "det"       -> showScalar("det(A)",                      engine.determinant(a));
                case "inverse"   -> showMatrix("A⁻¹",                         engine.inverse(a));
                case "rank"      -> showScalar("rank(A)",                     engine.rank(a));
                case "trace"     -> showScalar("trace(A)",                    engine.trace(a));
                case "ref"       -> showMatrix("Row Echelon Form (REF)",      engine.rowEchelon(a));
                case "rref"      -> showMatrix("Reduced Row Echelon (RREF)",  engine.rref(a));
                case "lu"        -> showText  ("LU Decomposition",            engine.luDecomposition(a));
                case "eigen"     -> showText  ("Eigenvalues",                 engine.eigenvalues2x2(a));
                default          -> throw new CalculatorException("Unknown: " + op);
            }
        } catch (CalculatorException ex) { showError(ex.getMessage()); }
    }

    private void runScalar(String op) {
        try {
            Matrix a = readMatrix(cellsA, "A");
            double k = readScalar();
            switch (op) {
                case "smul" -> showMatrix(k + " × A", engine.scalarMultiply(a, k));
                case "pow"  -> {
                    int n = (int) k;
                    if (k != n) throw new CalculatorException("Power n must be an integer");
                    showMatrix("A^" + n, engine.power(a, n));
                }
                default -> throw new CalculatorException("Unknown: " + op);
            }
        } catch (CalculatorException ex) { showError(ex.getMessage()); }
    }

    private void copyAtoB() {
        for (int i = 0; i < matrixSize; i++)
            for (int j = 0; j < matrixSize; j++)
                cellsB[i][j].setText(cellsA[i][j].getText());
        resultArea.setForeground(TEXT_PRIMARY);
        resultArea.setText("Copied Matrix A → Matrix B");
    }

    private void clearResult() {
        resultArea.setForeground(TEXT_PRIMARY);
        resultArea.setText("");
    }

    // ── Size change ───────────────────────────────────────────────────────────

    private void changeSize(int n) {
        matrixSize = n;
        gridAreaPanel.removeAll();
        gridAreaPanel.add(buildMatrixPanel("Matrix A", true));
        gridAreaPanel.add(buildMatrixPanel("Matrix B", false));
        gridAreaPanel.revalidate();
        gridAreaPanel.repaint();
        resultArea.setForeground(TEXT_PRIMARY);
        resultArea.setText("Size changed to " + n + "×" + n + ". Matrices reset to 0.");
    }

    // ── I/O helpers ───────────────────────────────────────────────────────────

    private Matrix readMatrix(JTextField[][] cells, String name) throws CalculatorException {
        int n = cells.length;
        double[][] data = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                String t = cells[i][j].getText().trim();
                try {
                    data[i][j] = Double.parseDouble(t.isEmpty() ? "0" : t);
                } catch (NumberFormatException ex) {
                    throw new CalculatorException(
                        name + "[" + (i+1) + "][" + (j+1) + "] invalid: \"" + t + "\"");
                }
            }
        }
        return new Matrix(data);
    }

    private double readScalar() throws CalculatorException {
        try { return Double.parseDouble(scalarField.getText().trim()); }
        catch (NumberFormatException e) {
            throw new CalculatorException("Invalid scalar: \"" + scalarField.getText().trim() + "\"");
        }
    }

    private void showMatrix(String title, Matrix m) {
        resultArea.setForeground(TEXT_PRIMARY);
        resultArea.setText("── " + title + " ──\n\n" + m);
    }

    private void showScalar(String title, double v) {
        resultArea.setForeground(TEXT_PRIMARY);
        String fmt = (v == Math.floor(v) && Math.abs(v) < 1e15)
            ? String.valueOf((long) v) : String.format("%.8f", v);
        resultArea.setText("── " + title + " ──\n\n" + fmt);
    }

    private void showText(String title, String text) {
        resultArea.setForeground(TEXT_PRIMARY);
        resultArea.setText("── " + title + " ──\n\n" + text);
    }

    private void showError(String msg) {
        resultArea.setForeground(new Color(220, 80, 80));
        resultArea.setText("⚠  Error: " + msg);
    }

    private void fillCells(JTextField[][] cells, String mode) {
        int n = cells.length;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                cells[i][j].setText(switch (mode) {
                    case "identity" -> (i == j) ? "1" : "0";
                    case "random"   -> String.valueOf((int)(Math.random() * 9) + 1);
                    default         -> "0";
                });
    }

    // ── Widget builders ───────────────────────────────────────────────────────

    private JButton opBtn(String label, Runnable action) {
        return opBtn(label, action, BTN_FN, BTN_FN_HOV);
    }

    private JButton opBtn(String label, Runnable action, Color base, Color hover) {
        JButton btn = makeBtn(label, base, hover);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btn.setPreferredSize(new Dimension(148, 34));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private JButton makeBtn(String label, Color base, Color hover) {
        JButton btn = new JButton(label);
        btn.setFont(FONT_BTN);
        btn.setBackground(base);
        btn.setForeground(TEXT_PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COL, 1),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(hover); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(base);  }
        });
        return btn;
    }

    private JButton makeSmallBtn(String label) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 10));
        btn.setBackground(new Color(50, 55, 75));
        btn.setForeground(TEXT_DIM);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COL, 1),
            BorderFactory.createEmptyBorder(3, 6, 3, 6)
        ));
        return btn;
    }

    private JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        lbl.setForeground(TEXT_ACCENT);
        lbl.setBorder(BorderFactory.createEmptyBorder(6, 2, 3, 2));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JLabel styledLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_DIM);
        return lbl;
    }

    private Component spacer(int h) {
        return Box.createVerticalStrut(h);
    }

    private TitledBorder titledBorder(String title) {
        TitledBorder b = BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(BORDER_COL, 1), title);
        b.setTitleColor(new Color(160, 165, 190));
        b.setTitleFont(new Font("SansSerif", Font.BOLD, 11));
        return b;
    }
}