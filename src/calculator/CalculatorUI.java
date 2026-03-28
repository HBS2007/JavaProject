package calculator;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class CalculatorUI extends JFrame {

    private static final Color BG_DARK            = new Color(18, 18, 24);
    private static final Color BG_DISPLAY         = new Color(10, 10, 16);
    private static final Color BTN_FUNCTION        = new Color(40, 44, 60);
    private static final Color BTN_OPERATOR        = new Color(255, 149, 0);
    private static final Color BTN_OPERATOR_HOVER  = new Color(255, 179, 64);
    private static final Color BTN_STANDARD        = new Color(52, 56, 72);
    private static final Color BTN_STANDARD_HOVER  = new Color(70, 75, 95);
    private static final Color BTN_EQUALS          = new Color(50, 205, 120);
    private static final Color BTN_EQUALS_HOVER    = new Color(80, 230, 150);
    private static final Color BTN_CLEAR           = new Color(200, 60, 60);
    private static final Color TEXT_PRIMARY        = new Color(245, 245, 250);
    private static final Color TEXT_SECONDARY      = new Color(160, 165, 190);
    private static final Color TEXT_ACCENT         = new Color(255, 149, 0);
    private static final Color BORDER_COLOR        = new Color(60, 65, 85);

    private static final Font FONT_DISPLAY_RESULT = new Font("Courier New", Font.BOLD, 36);
    private static final Font FONT_DISPLAY_EXPR   = new Font("Courier New", Font.PLAIN, 14);
    private static final Font FONT_BUTTON_LARGE   = new Font("SansSerif", Font.BOLD, 16);
    private static final Font FONT_BUTTON_SMALL   = new Font("SansSerif", Font.PLAIN, 13);

    private static final boolean LARGE = true;
    private static final boolean SMALL = false;

    private final MathEngine engine = new MathEngine();
    private final StringBuilder expression = new StringBuilder();
    private boolean justEvaluated = false;
    private boolean inverseMode = false;

    private JLabel displayResult;
    private JLabel displayExpression;
    private JLabel modeLabel;
    private JToggleButton degRadBtn;

    public CalculatorUI() {
        super("Scientific Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        buildUI();
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG_DARK);
        root.add(buildDisplayPanel(), BorderLayout.NORTH);
        root.add(buildButtonPanel(), BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildDisplayPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new javax.swing.BoxLayout(panel, javax.swing.BoxLayout.Y_AXIS));
        panel.setBackground(BG_DISPLAY);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER_COLOR),
            BorderFactory.createEmptyBorder(18, 20, 14, 20)
        ));

        modeLabel = new JLabel("DEG");
        modeLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        modeLabel.setForeground(TEXT_ACCENT);
        modeLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);

        displayExpression = new JLabel(" ");
        displayExpression.setFont(FONT_DISPLAY_EXPR);
        displayExpression.setForeground(TEXT_SECONDARY);
        displayExpression.setAlignmentX(Component.RIGHT_ALIGNMENT);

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

    private JPanel buildButtonPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_DARK);
        wrapper.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        wrapper.add(buildControlRow(), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(8, 5, 5, 5));
        grid.setBackground(BG_DARK);
        grid.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        // Row 1
        addBtn(grid, "sin",   BTN_FUNCTION, SMALL);
        addBtn(grid, "cos",   BTN_FUNCTION, SMALL);
        addBtn(grid, "tan",   BTN_FUNCTION, SMALL);
        addBtn(grid, "log",   BTN_FUNCTION, SMALL);
        addBtn(grid, "ln",    BTN_FUNCTION, SMALL);
        // Row 2
        addBtn(grid, "asin",  BTN_FUNCTION, SMALL);
        addBtn(grid, "acos",  BTN_FUNCTION, SMALL);
        addBtn(grid, "atan",  BTN_FUNCTION, SMALL);
        addBtn(grid, "sqrt",  BTN_FUNCTION, SMALL);
        addBtn(grid, "x^2",   BTN_FUNCTION, SMALL);
        // Row 3
        addBtn(grid, "x^y",   BTN_FUNCTION, SMALL);
        addBtn(grid, "exp",   BTN_FUNCTION, SMALL);
        addBtn(grid, "pi",    BTN_FUNCTION, SMALL);
        addBtn(grid, "e",     BTN_FUNCTION, SMALL);
        addBtn(grid, "n!",    BTN_FUNCTION, SMALL);
        // Row 4
        addBtn(grid, "(",     BTN_STANDARD, LARGE);
        addBtn(grid, ")",     BTN_STANDARD, LARGE);
        addBtn(grid, "%",     BTN_STANDARD, LARGE);
        addBtn(grid, "DEL",   BTN_FUNCTION, LARGE);
        addBtn(grid, "C",     BTN_CLEAR,    LARGE);
        // Row 5
        addBtn(grid, "7",     BTN_STANDARD, LARGE);
        addBtn(grid, "8",     BTN_STANDARD, LARGE);
        addBtn(grid, "9",     BTN_STANDARD, LARGE);
        addBtn(grid, "/",     BTN_OPERATOR, LARGE);
        addBtn(grid, "*",     BTN_OPERATOR, LARGE);
        // Row 6
        addBtn(grid, "4",     BTN_STANDARD, LARGE);
        addBtn(grid, "5",     BTN_STANDARD, LARGE);
        addBtn(grid, "6",     BTN_STANDARD, LARGE);
        addBtn(grid, "-",     BTN_OPERATOR, LARGE);
        addBtn(grid, "+",     BTN_OPERATOR, LARGE);
        // Row 7
        addBtn(grid, "1",     BTN_STANDARD, LARGE);
        addBtn(grid, "2",     BTN_STANDARD, LARGE);
        addBtn(grid, "3",     BTN_STANDARD, LARGE);
        addBtn(grid, "abs",   BTN_FUNCTION, SMALL);
        addBtn(grid, ".",     BTN_STANDARD, LARGE);
        // Row 8
        addBtn(grid, "0",     BTN_STANDARD, LARGE);
        addBtn(grid, "+-",    BTN_STANDARD, LARGE);
        addBtn(grid, "ceil",  BTN_FUNCTION, SMALL);
        addBtn(grid, "floor", BTN_FUNCTION, SMALL);
        addBtn(grid, "=",     BTN_EQUALS,   LARGE);

        wrapper.add(grid, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildControlRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        row.setBackground(BG_DARK);

        degRadBtn = new JToggleButton("DEG", true);
        styleToggle(degRadBtn);
        degRadBtn.addActionListener(e -> {
            engine.setDegreeMode(degRadBtn.isSelected());
            modeLabel.setText(engine.isDegreeMode() ? "DEG" : "RAD");
            degRadBtn.setText(engine.isDegreeMode() ? "DEG" : "RAD");
        });

        JToggleButton invBtn = new JToggleButton("INV");
        styleToggle(invBtn);
        invBtn.addActionListener(e -> inverseMode = invBtn.isSelected());

        row.add(degRadBtn);
        row.add(invBtn);
        return row;
    }

    private void styleToggle(JToggleButton btn) {
        btn.setFont(new Font("SansSerif", Font.BOLD, 11));
        btn.setBackground(BTN_FUNCTION);
        btn.setForeground(TEXT_SECONDARY);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(4, 12, 4, 12)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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

    private void addBtn(JPanel parent, String label, Color baseColor, boolean largeFont) {
        Color hoverColor = baseColor.equals(BTN_OPERATOR) ? BTN_OPERATOR_HOVER
                         : baseColor.equals(BTN_EQUALS)   ? BTN_EQUALS_HOVER
                         : baseColor.equals(BTN_STANDARD) ? BTN_STANDARD_HOVER
                         : baseColor.brighter();

        JButton btn = new JButton(label);
        btn.setFont(largeFont ? FONT_BUTTON_LARGE : FONT_BUTTON_SMALL);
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
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e)  { btn.setBackground(hoverColor); }
            @Override public void mouseExited(MouseEvent e)   { btn.setBackground(baseColor); }
            @Override public void mousePressed(MouseEvent e)  { btn.setBackground(hoverColor.darker()); }
            @Override public void mouseReleased(MouseEvent e) { btn.setBackground(hoverColor); }
        });
        btn.addActionListener(e -> handleButtonPress(label));
        parent.add(btn);
    }

    private void handleButtonPress(String label) {
        switch (label) {
            case "C":     clearAll();   return;
            case "DEL":   backspace();  return;
            case "=":     evaluate();   return;
            case "+-":    negate();     return;
        }

        if (justEvaluated && label.matches("[0-9.]")) {
            expression.setLength(0);
            justEvaluated = false;
        }
        if (justEvaluated && "+-*/^%".contains(label)) {
            justEvaluated = false;
        }

        switch (label) {
            case "sin":   expression.append(inverseMode ? "asin(" : "sin(");  break;
            case "cos":   expression.append(inverseMode ? "acos(" : "cos(");  break;
            case "tan":   expression.append(inverseMode ? "atan(" : "tan(");  break;
            case "asin":  expression.append("asin(");  break;
            case "acos":  expression.append("acos(");  break;
            case "atan":  expression.append("atan(");  break;
            case "log":   expression.append("log(");   break;
            case "ln":    expression.append("ln(");    break;
            case "sqrt":  expression.append("sqrt(");  break;
            case "x^2":   expression.append("^2");     break;
            case "x^y":   expression.append("^");      break;
            case "exp":   expression.append("exp(");   break;
            case "n!":    expression.append("fact(");  break;
            case "pi":    expression.append("pi");     break;
            case "e":     expression.append("e");      break;
            case "abs":   expression.append("abs(");   break;
            case "ceil":  expression.append("ceil(");  break;
            case "floor": expression.append("floor("); break;
            default:      expression.append(label);    break;
        }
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
        String cur = expression.toString();
        if (cur.isEmpty()) return;
        if (cur.startsWith("-")) expression.deleteCharAt(0);
        else expression.insert(0, "-");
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
        if (expr.length() > 1) {
            try {
                displayResult.setText(formatResult(engine.evaluate(expr)));
                displayResult.setForeground(TEXT_SECONDARY);
            } catch (CalculatorException ignored) {
                displayResult.setForeground(TEXT_SECONDARY);
            }
        } else if (expr.isEmpty()) {
            displayResult.setText("0");
            displayResult.setForeground(TEXT_PRIMARY);
        }
    }

    private String formatResult(double value) {
        if (Double.isNaN(value)) return "NaN";
        if (Double.isInfinite(value)) return value > 0 ? "Infinity" : "-Infinity";
        if (value == Math.floor(value) && Math.abs(value) < 1e15)
            return String.valueOf((long) value);
        if (Math.abs(value) >= 1e10 || (Math.abs(value) < 1e-4 && value != 0))
            return new DecimalFormat("0.##########E0").format(value);
        return new DecimalFormat("#.##########").format(value);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(CalculatorUI::new);
    }
}