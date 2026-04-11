package calculator;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;

/**
 * CalculatorUI: Java Swing GUI for the Scientific Calculator.
 * Separates all UI rendering from mathematical logic (handled by MathEngine).
 *
 * Layout:
 *   - Top: Display panel (expression + result)
 *   - Middle: Mode toggles (DEG/RAD, INV)
 *   - Bottom: Button grid (scientific + standard)
 */
public class CalculatorUI extends JFrame {

    // -------------------------------------------------------------------------
    // Constants
    // -------------------------------------------------------------------------
    private static final Color BG_DARK       = new Color(18, 18, 24);
    private static final Color BG_DISPLAY    = new Color(10, 10, 16);
    private static final Color BTN_FUNCTION  = new Color(40, 44, 60);
    private static final Color BTN_OPERATOR  = new Color(255, 149, 0);
    private static final Color BTN_OPERATOR_HOVER = new Color(255, 179, 64);
    private static final Color BTN_STANDARD  = new Color(52, 56, 72);
    private static final Color BTN_STANDARD_HOVER = new Color(70, 75, 95);
    private static final Color BTN_EQUALS    = new Color(50, 205, 120);
    private static final Color BTN_EQUALS_HOVER = new Color(80, 230, 150);
    private static final Color BTN_CLEAR     = new Color(200, 60, 60);
    private static final Color TEXT_PRIMARY  = new Color(245, 245, 250);
    private static final Color TEXT_SECONDARY= new Color(160, 165, 190);
    private static final Color TEXT_ACCENT   = new Color(255, 149, 0);
    private static final Color BORDER_COLOR  = new Color(60, 65, 85);

    private static final Font FONT_DISPLAY_RESULT = new Font("Courier New", Font.BOLD, 36);
    private static final Font FONT_DISPLAY_EXPR   = new Font("Courier New", Font.PLAIN, 14);
    private static final Font FONT_BUTTON_LARGE   = new Font("SansSerif", Font.BOLD, 16);
    private static final Font FONT_BUTTON_SMALL   = new Font("SansSerif", Font.PLAIN, 13);

    // -------------------------------------------------------------------------
    // State
    // -------------------------------------------------------------------------
    private final MathEngine engine = new MathEngine();
    private final StringBuilder expression = new StringBuilder();
    private boolean justEvaluated = false;  // If true, next number starts fresh
    private boolean inverseMode = false;    // Toggles sin↔asin, etc.

    // -------------------------------------------------------------------------
    // UI Components
    // -------------------------------------------------------------------------
    private JLabel displayResult;
    private JLabel displayExpression;
    private JLabel modeLabel;
    private JToggleButton degRadBtn;
    private JToggleButton invBtn;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------
    public CalculatorUI() {
        super("Scientific Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setBackground(BG_DARK);

        buildUI();

        pack();
        setLocationRelativeTo(null); // Center on screen
        setVisible(true);
    }

    // -------------------------------------------------------------------------
    // UI Construction
    // -------------------------------------------------------------------------

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        root.add(buildDisplayPanel(), BorderLayout.NORTH);
        root.add(buildButtonPanel(), BorderLayout.CENTER);

        setContentPane(root);
    }

    /** Top display area showing expression history and current result */
    private JPanel buildDisplayPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_DISPLAY);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER_COLOR),
            BorderFactory.createEmptyBorder(18, 20, 14, 20)
        ));

        // Mode label (top-right: DEG | RAD)
        modeLabel = new JLabel("DEG");
        modeLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        modeLabel.setForeground(TEXT_ACCENT);
        modeLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);

        // Expression line (shows what user typed)
        displayExpression = new JLabel(" ");
        displayExpression.setFont(FONT_DISPLAY_EXPR);
        displayExpression.setForeground(TEXT_SECONDARY);
        displayExpression.setAlignmentX(Component.RIGHT_ALIGNMENT);

        // Result (large, prominent)
        displayResult = new JLabel("0");
        displayResult.setFont(FONT_DISPLAY_RESULT);
        displayResult.setForeground(TEXT_PRIMARY);
        displayResult.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JPanel modeRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        modeRow.setOpaque(false);
        modeRow.add(modeLabel);

        panel.add(modeRow);
        panel.add(Box.createVerticalStrut(6));
        panel.add(displayExpression);
        panel.add(Box.createVerticalStrut(4));
        panel.add(displayResult);

        panel.setPreferredSize(new Dimension(440, 120));
        return panel;
    }

    /** Full button grid: scientific functions + standard calculator keys */
    private JPanel buildButtonPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_DARK);
        wrapper.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top controls row (DEG/RAD, INV toggles)
        wrapper.add(buildControlRow(), BorderLayout.NORTH);

        // Main button grid
        JPanel grid = new JPanel(new GridLayout(7, 5, 5, 5));
        grid.setBackground(BG_DARK);
        grid.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        // Row 1: Scientific functions (group 1)
        addBtn(grid, "sin",   BTN_FUNCTION, SMALL);
        addBtn(grid, "cos",   BTN_FUNCTION, SMALL);
        addBtn(grid, "tan",   BTN_FUNCTION, SMALL);
        addBtn(grid, "log",   BTN_FUNCTION, SMALL);
        addBtn(grid, "ln",    BTN_FUNCTION, SMALL);

        // Row 2: Inverse / hyp / roots
        addBtn(grid, "asin",  BTN_FUNCTION, SMALL);
        addBtn(grid, "acos",  BTN_FUNCTION, SMALL);
        addBtn(grid, "atan",  BTN_FUNCTION, SMALL);
        addBtn(grid, "√",     BTN_FUNCTION, SMALL);
        addBtn(grid, "x²",    BTN_FUNCTION, SMALL);

        // Row 3: More scientific
        addBtn(grid, "xʸ",    BTN_FUNCTION, SMALL);
        addBtn(grid, "eˣ",    BTN_FUNCTION, SMALL);
        addBtn(grid, "π",     BTN_FUNCTION, SMALL);
        addBtn(grid, "e",     BTN_FUNCTION, SMALL);
        addBtn(grid, "n!",    BTN_FUNCTION, SMALL);

        // Row 4: Parentheses, percent, clear
        addBtn(grid, "(",     BTN_STANDARD, LARGE);
        addBtn(grid, ")",     BTN_STANDARD, LARGE);
        addBtn(grid, "%",     BTN_STANDARD, LARGE);
        addBtn(grid, "⌫",     BTN_FUNCTION, LARGE);
        addBtn(grid, "C",     BTN_CLEAR,    LARGE);

        // Row 5: Numbers 7-9 + divide/multiply
        addBtn(grid, "7",     BTN_STANDARD, LARGE);
        addBtn(grid, "8",     BTN_STANDARD, LARGE);
        addBtn(grid, "9",     BTN_STANDARD, LARGE);
        addBtn(grid, "÷",     BTN_OPERATOR, LARGE);
        addBtn(grid, "×",     BTN_OPERATOR, LARGE);

        // Row 6: Numbers 4-6 + minus/plus
        addBtn(grid, "4",     BTN_STANDARD, LARGE);
        addBtn(grid, "5",     BTN_STANDARD, LARGE);
        addBtn(grid, "6",     BTN_STANDARD, LARGE);
        addBtn(grid, "-",     BTN_OPERATOR, LARGE);
        addBtn(grid, "+",     BTN_OPERATOR, LARGE);

        // Row 7: Numbers 1-3 + dot + equals
        addBtn(grid, "1",     BTN_STANDARD, LARGE);
        addBtn(grid, "2",     BTN_STANDARD, LARGE);
        addBtn(grid, "3",     BTN_STANDARD, LARGE);
        addBtn(grid, ".",     BTN_STANDARD, LARGE);
        addBtn(grid, "0",     BTN_STANDARD, LARGE);

        // Final row: +/- , Ans placeholder, equals (wide)
        addBtn(grid, "±",     BTN_STANDARD, LARGE);
        addBtn(grid, "abs",   BTN_FUNCTION, SMALL);
        addBtn(grid, "ceil",  BTN_FUNCTION, SMALL);
        addBtn(grid, "floor", BTN_FUNCTION, SMALL);
        addBtn(grid, "=",     BTN_EQUALS,   LARGE);

        wrapper.add(grid, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildControlRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        row.setBackground(BG_DARK);

        // DEG/RAD toggle
        degRadBtn = new JToggleButton("DEG", true);
        styleToggle(degRadBtn);
        degRadBtn.addActionListener(e -> {
            engine.setDegreeMode(degRadBtn.isSelected());
            modeLabel.setText(engine.isDegreeMode() ? "DEG" : "RAD");
            degRadBtn.setText(engine.isDegreeMode() ? "DEG" : "RAD");
        });

        // INV toggle
        invBtn = new JToggleButton("INV");
        styleToggle(invBtn);
        invBtn.addActionListener(e -> {
            inverseMode = invBtn.isSelected();
            // INV mode visual feedback - could relabel trig buttons, but we handle in action
        });

        // Matrix Calculator button
        JButton matrixBtn = new JButton("Matrix");
        matrixBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
        matrixBtn.setBackground(new Color(50, 100, 180));
        matrixBtn.setForeground(TEXT_PRIMARY);
        matrixBtn.setFocusPainted(false);
        matrixBtn.setBorderPainted(false);
        matrixBtn.setOpaque(true);
        matrixBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        matrixBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(4, 14, 4, 14)
        ));
        matrixBtn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { matrixBtn.setBackground(new Color(70, 130, 220)); }
            @Override public void mouseExited(MouseEvent e)  { matrixBtn.setBackground(new Color(50, 100, 180)); }
        });
        matrixBtn.addActionListener(e -> new MatrixDialog(this));

        // Calculus button
        JButton calculusBtn = new JButton("Calculus");
        calculusBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
        calculusBtn.setBackground(new Color(50, 150, 120));
        calculusBtn.setForeground(TEXT_PRIMARY);
        calculusBtn.setFocusPainted(false);
        calculusBtn.setBorderPainted(false);
        calculusBtn.setOpaque(true);
        calculusBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        calculusBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(4, 14, 4, 14)
        ));
        calculusBtn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { calculusBtn.setBackground(new Color(70, 190, 150)); }
            @Override public void mouseExited(MouseEvent e)  { calculusBtn.setBackground(new Color(50, 150, 120)); }
        });
        calculusBtn.addActionListener(e -> new CalculusDialog(this));

        row.add(degRadBtn);
        row.add(invBtn);
        row.add(matrixBtn);
        row.add(calculusBtn);
        return row;
    }

    private void styleToggle(JToggleButton btn) {
        btn.setFont(new Font("SansSerif", Font.BOLD, 11));
        btn.setBackground(BTN_FUNCTION);
        btn.setForeground(TEXT_SECONDARY);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(true);
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(4, 12, 4, 12)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        // Visual selected/deselected state via ChangeListener
        btn.addChangeListener(e -> {
            if (btn.isSelected()) {
                btn.setBackground(new Color(60, 65, 90));
                btn.setForeground(TEXT_ACCENT);
            } else {
                btn.setBackground(BTN_FUNCTION);
                btn.setForeground(TEXT_SECONDARY);
            }
        });
    }

    // -------------------------------------------------------------------------
    // Button Factory
    // -------------------------------------------------------------------------
    private static final boolean LARGE = true;
    private static final boolean SMALL = false;

    private void addBtn(JPanel parent, String label, Color baseColor, boolean largFont) {
        Color hoverColor = baseColor.equals(BTN_OPERATOR)  ? BTN_OPERATOR_HOVER
                         : baseColor.equals(BTN_EQUALS)    ? BTN_EQUALS_HOVER
                         : baseColor.equals(BTN_STANDARD)  ? BTN_STANDARD_HOVER
                         : baseColor.brighter();

        JButton btn = new JButton(label);
        btn.setFont(largFont ? FONT_BUTTON_LARGE : FONT_BUTTON_SMALL);
        btn.setBackground(baseColor);
        btn.setForeground(TEXT_PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(10, 5, 10, 5)
        ));

        // Hover animation
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                btn.setBackground(hoverColor);
            }
            @Override public void mouseExited(MouseEvent e) {
                btn.setBackground(baseColor);
            }
            @Override public void mousePressed(MouseEvent e) {
                btn.setBackground(hoverColor.darker());
            }
            @Override public void mouseReleased(MouseEvent e) {
                btn.setBackground(hoverColor);
            }
        });

        btn.addActionListener(e -> handleButtonPress(label));
        parent.add(btn);
    }

    // -------------------------------------------------------------------------
    // Input Handling & Logic
    // -------------------------------------------------------------------------

    /**
     * Central handler for all button clicks.
     * Routes to appropriate action based on label.
     */
    private void handleButtonPress(String label) {
        switch (label) {
            case "C"  -> { clearAll();   return; }
            case "⌫"  -> { backspace();  return; }
            case "="  -> { evaluate();   return; }
            case "±"  -> { negate();     return; }
            default   -> { /* fall through to function/raw handling below */ }
        }

        // If we just evaluated and user presses a number, start fresh
        if (justEvaluated && isDigitOrDot(label)) {
            expression.setLength(0);
            justEvaluated = false;
        }
        // If we just evaluated and user presses an operator, continue with result
        if (justEvaluated && isOperator(label)) {
            justEvaluated = false;
        }

        // Scientific functions - append as function call with opening paren
        switch (label) {
            case "sin"   -> { appendFunction(inverseMode ? "asin(" : "sin(");  return; }
            case "cos"   -> { appendFunction(inverseMode ? "acos(" : "cos(");  return; }
            case "tan"   -> { appendFunction(inverseMode ? "atan(" : "tan(");  return; }
            case "asin"  -> { appendFunction("asin(");  return; }
            case "acos"  -> { appendFunction("acos(");  return; }
            case "atan"  -> { appendFunction("atan(");  return; }
            case "log"   -> { appendFunction("log(");   return; }
            case "ln"    -> { appendFunction("ln(");    return; }
            case "√"     -> { appendFunction("sqrt(");  return; }
            case "x²"    -> { appendRaw("^2");          return; }
            case "xʸ"    -> { appendRaw("^");           return; }
            case "eˣ"    -> { appendFunction("exp(");   return; }
            case "n!"    -> { appendRaw("fact(");       return; }
            case "π"     -> { appendRaw("pi");          return; }
            case "e"     -> { appendRaw("e");           return; }
            case "abs"   -> { appendFunction("abs(");   return; }
            case "ceil"  -> { appendFunction("ceil(");  return; }
            case "floor" -> { appendFunction("floor("); return; }
            default      -> { /* fall through to appendRaw below */ }
        }

        // Standard input
        appendRaw(label);
    }

    private void appendRaw(String s) {
        expression.append(s);
        updateDisplay();
    }

    private void appendFunction(String funcWithParen) {
        expression.append(funcWithParen);
        updateDisplay();
    }

    private void clearAll() {
        expression.setLength(0);
        displayResult.setText("0");
        displayExpression.setText(" ");
        displayResult.setForeground(TEXT_PRIMARY);
        justEvaluated = false;
    }

    private void backspace() {
        if (expression.length() > 0) {
            expression.deleteCharAt(expression.length() - 1);
            updateDisplay();
        }
    }

    private void negate() {
        String current = expression.toString();
        if (current.isEmpty() || current.equals("0")) return;
        if (current.startsWith("-")) {
            expression.deleteCharAt(0);
        } else {
            expression.insert(0, "-");
        }
        updateDisplay();
    }

    private void evaluate() {
        String expr = expression.toString().trim();
        if (expr.isEmpty()) return;

        displayExpression.setText(expr + " =");

        try {
            double result = engine.evaluate(expr);
            String formatted = formatResult(result);
            displayResult.setText(formatted);
            displayResult.setForeground(TEXT_PRIMARY);

            // Load result back into expression for chaining
            expression.setLength(0);
            expression.append(formatted);
            justEvaluated = true;

        } catch (CalculatorException ex) {
            displayResult.setText("Error");
            displayResult.setForeground(new Color(220, 80, 80));
            displayExpression.setText(ex.getMessage());
            expression.setLength(0);
            justEvaluated = false;
        }
    }

    private void updateDisplay() {
        String expr = expression.toString();
        displayExpression.setText(expr.isEmpty() ? " " : expr);
        // Live preview if reasonable length
        if (expr.length() > 1 && !expr.isEmpty()) {
            try {
                double preview = engine.evaluate(expr);
                displayResult.setText(formatResult(preview));
                displayResult.setForeground(TEXT_SECONDARY);
            } catch (CalculatorException ignored) {
                // Not complete yet, just show the expression as-is
                displayResult.setForeground(TEXT_SECONDARY);
            }
        } else if (expr.isEmpty()) {
            displayResult.setText("0");
            displayResult.setForeground(TEXT_PRIMARY);
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /**
     * Formats a double result: shows integers without decimals,
     * uses scientific notation for very large/small numbers.
     */
    private String formatResult(double value) {
        if (Double.isNaN(value)) return "NaN";
        if (Double.isInfinite(value)) return value > 0 ? "∞" : "-∞";

        if (value == Math.floor(value) && Math.abs(value) < 1e15) {
            return String.valueOf((long) value);
        }

        if (Math.abs(value) >= 1e10 || (Math.abs(value) < 1e-4 && value != 0)) {
            return new DecimalFormat("0.##########E0").format(value);
        }

        String s = new DecimalFormat("#.##########").format(value);
        return s;
    }

    private boolean isDigitOrDot(String s) {
        return s.matches("[0-9.]");
    }

    private boolean isOperator(String s) {
        return s.equals("+") || s.equals("-") || s.equals("×") ||
               s.equals("÷") || s.equals("^") || s.equals("%");
    }

    // -------------------------------------------------------------------------
    // Entry Point
    // -------------------------------------------------------------------------

    public static void main(String[] args) {
        // Use system look and feel as base, then override with custom colors
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException |
                 IllegalAccessException | UnsupportedLookAndFeelException e) {
            // Fallback to default look and feel
        }

        // Ensure GUI is created on the Event Dispatch Thread
        SwingUtilities.invokeLater(CalculatorUI::new);
    }
}
