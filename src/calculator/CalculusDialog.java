package calculator;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * CalculusDialog: Non-modal dialog for numerical calculus.
 * Opened from CalculatorUI via the "Calculus" button.
 *
 * Four tabs:
 *   1.  d/dx   – n-th derivative of f(x) at a point
 *   2.  ∫      – single integral of f(x) from a to b
 *   3.  ∫∫     – double integral of f(x,y) over [xA,xB]×[yA,yB]
 *   4.  ∫∫∫    – triple integral of f(x,y,z) over [xA,xB]×[yA,yB]×[zA,zB]
 */
public class CalculusDialog extends JDialog {

    // ── Theme (matches CalculatorUI palette) ──────────────────────────────────
    private static final Color BG_DARK     = new Color(18,  18,  24);
    private static final Color BG_PANEL    = new Color(28,  30,  42);
    private static final Color BG_DISPLAY  = new Color(10,  10,  16);
    private static final Color BTN_GO      = new Color(50,  150, 120);
    private static final Color BTN_GO_H    = new Color(70,  190, 150);
    private static final Color TEXT_PRI    = new Color(245, 245, 250);
    private static final Color TEXT_DIM    = new Color(120, 125, 150);
    private static final Color TEXT_ACCENT = new Color(255, 149,   0);
    private static final Color BORDER_COL  = new Color(60,  65,  85);
    private static final Color FIELD_BG    = new Color(35,  38,  55);
    private static final Color FIELD_FG    = new Color(220, 225, 240);
    private static final Color ERR_COL     = new Color(220,  80,  80);

    private static final Font FONT_MONO   = new Font("Courier New", Font.PLAIN,  14);
    private static final Font FONT_RESULT = new Font("Courier New", Font.BOLD,   20);
    private static final Font FONT_LABEL  = new Font("SansSerif",   Font.BOLD,   11);
    private static final Font FONT_BTN    = new Font("SansSerif",   Font.BOLD,   13);
    private static final Font FONT_HINT   = new Font("SansSerif",   Font.ITALIC, 11);
    private static final Font FONT_INTRO  = new Font("SansSerif",   Font.ITALIC, 12);

    private final CalculusEngine engine = new CalculusEngine();

    /** Shared result area at the bottom (all tabs write here). */
    private JTextArea resultArea;

    // ── Constructor ───────────────────────────────────────────────────────────

    public CalculusDialog(JFrame parent) {
        super(parent, "Calculus", false);
        setBackground(BG_DARK);
        setResizable(true);
        buildUI();
        pack();
        setMinimumSize(new Dimension(540, 500));
        setLocationRelativeTo(parent);
        setVisible(true);
    }

    // ── Root layout ───────────────────────────────────────────────────────────

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // ── Tabbed pane ──
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(BG_PANEL);
        tabs.setForeground(TEXT_PRI);
        tabs.setFont(new Font("SansSerif", Font.BOLD, 12));
        tabs.addTab("d/dx  Derivative", buildDerivativeTab());
        tabs.addTab("∫  Single",         buildSingleTab());
        tabs.addTab("∫∫  Double",         buildDoubleTab());
        tabs.addTab("∫∫∫  Triple",        buildTripleTab());

        root.add(tabs,               BorderLayout.CENTER);
        root.add(buildResultPanel(), BorderLayout.SOUTH);
        setContentPane(root);
    }

    // =========================================================================
    // Tab 1 – Derivative
    // =========================================================================

    private JPanel buildDerivativeTab() {
        JPanel p = tabPanel();

        p.add(intro("Compute the n-th derivative of f(x) at a given point x = a."));
        p.add(vgap(10));

        JTextField exprField  = field("x^3 - 2*x + 1");
        JTextField pointField = field("2");
        JTextField orderField = field("1");

        p.add(inputRow("f(x) =",    exprField,  "Any expression in x, e.g.  sin(x)  |  x^3 - 2*x  |  exp(x)*cos(x)"));
        p.add(vgap(6));
        p.add(inputRow("x =",       pointField, "The point at which to evaluate the derivative"));
        p.add(vgap(6));
        p.add(inputRow("Order n =", orderField, "1 = first derivative,  2 = second, … up to 5"));
        p.add(vgap(18));
        p.add(goButton("Calculate Derivative", () -> {
            try {
                String expr  = exprField.getText().trim();
                double pt    = parseDouble(pointField, "x");
                int    order = parseInt(orderField, "order n");
                double result = engine.nthDerivative(expr, pt, order);
                String label  = switch (order) {
                    case 1 -> "f'";
                    case 2 -> "f''";
                    case 3 -> "f'''";
                    default -> "f^(" + order + ")";
                };
                showOk(label + "(" + pt + ")  =  " + fmt(result),
                    "f(x) = " + expr + "     order = " + order + "     x = " + pt);
            } catch (CalculatorException ex) {
                showErr(ex.getMessage());
            }
        }));
        return p;
    }

    // =========================================================================
    // Tab 2 – Single integral
    // =========================================================================

    private JPanel buildSingleTab() {
        JPanel p = tabPanel();

        p.add(intro("Compute  ∫ f(x) dx  from a to b  using adaptive Simpson's rule."));
        p.add(vgap(10));

        JTextField exprField = field("x^2");
        JTextField aField    = field("0");
        JTextField bField    = field("1");

        p.add(inputRow("f(x) =", exprField, "Any expression in x, e.g.  x^2  |  sin(x)  |  sqrt(1 - x^2)"));
        p.add(vgap(6));
        p.add(inputRow("a =",    aField,    "Lower bound of integration"));
        p.add(vgap(6));
        p.add(inputRow("b =",    bField,    "Upper bound of integration  (must satisfy a < b)"));
        p.add(vgap(18));
        p.add(goButton("Calculate ∫ f(x) dx", () -> {
            try {
                String expr = exprField.getText().trim();
                double a    = parseDouble(aField, "a");
                double b    = parseDouble(bField, "b");
                if (a >= b) throw new CalculatorException("Lower bound a must be less than upper bound b");
                double result = engine.integrate(expr, a, b);
                showOk("∫ f(x) dx  =  " + fmt(result),
                    "f(x) = " + expr + "     [" + a + ",  " + b + "]");
            } catch (CalculatorException ex) {
                showErr(ex.getMessage());
            }
        }));
        return p;
    }

    // =========================================================================
    // Tab 3 – Double integral
    // =========================================================================

    private JPanel buildDoubleTab() {
        JPanel p = tabPanel();

        p.add(intro("Compute  ∫∫ f(x,y) dx dy  over the rectangle [xA,xB] × [yA,yB]."));
        p.add(vgap(10));

        JTextField exprField = field("x*y");
        JTextField xaField   = field("0");
        JTextField xbField   = field("1");
        JTextField yaField   = field("0");
        JTextField ybField   = field("1");

        p.add(inputRow("f(x,y) =", exprField, "Expression in x and y, e.g.  x*y  |  sin(x)*cos(y)  |  x^2+y^2"));
        p.add(vgap(6));
        p.add(inputRow("xA =",     xaField,   "Lower x bound"));
        p.add(vgap(6));
        p.add(inputRow("xB =",     xbField,   "Upper x bound  (xA < xB)"));
        p.add(vgap(6));
        p.add(inputRow("yA =",     yaField,   "Lower y bound"));
        p.add(vgap(6));
        p.add(inputRow("yB =",     ybField,   "Upper y bound  (yA < yB)"));
        p.add(vgap(18));
        p.add(goButton("Calculate ∫∫ f(x,y) dx dy", () -> {
            try {
                String expr = exprField.getText().trim();
                double xA   = parseDouble(xaField, "xA");
                double xB   = parseDouble(xbField, "xB");
                double yA   = parseDouble(yaField, "yA");
                double yB   = parseDouble(ybField, "yB");
                if (xA >= xB) throw new CalculatorException("xA must be less than xB");
                if (yA >= yB) throw new CalculatorException("yA must be less than yB");
                double result = engine.doubleIntegral(expr, xA, xB, yA, yB);
                showOk("∫∫ f(x,y) dx dy  =  " + fmt(result),
                    "f(x,y) = " + expr + "     x∈[" + xA + ", " + xB + "]     y∈[" + yA + ", " + yB + "]");
            } catch (CalculatorException ex) {
                showErr(ex.getMessage());
            }
        }));
        return p;
    }

    // =========================================================================
    // Tab 4 – Triple integral
    // =========================================================================

    private JPanel buildTripleTab() {
        JPanel p = tabPanel();

        p.add(intro("Compute  ∫∫∫ f(x,y,z) dx dy dz  over [xA,xB] × [yA,yB] × [zA,zB]."));
        p.add(vgap(10));

        JTextField exprField = field("x*y*z");
        JTextField xaField   = field("0");
        JTextField xbField   = field("1");
        JTextField yaField   = field("0");
        JTextField ybField   = field("1");
        JTextField zaField   = field("0");
        JTextField zbField   = field("1");

        p.add(inputRow("f(x,y,z) =", exprField, "Expression in x, y, z  e.g.  x*y*z  |  x^2+y^2+z^2"));
        p.add(vgap(6));
        p.add(inputRow("xA =",       xaField,   "Lower x bound"));
        p.add(vgap(6));
        p.add(inputRow("xB =",       xbField,   "Upper x bound  (xA < xB)"));
        p.add(vgap(6));
        p.add(inputRow("yA =",       yaField,   "Lower y bound"));
        p.add(vgap(6));
        p.add(inputRow("yB =",       ybField,   "Upper y bound  (yA < yB)"));
        p.add(vgap(6));
        p.add(inputRow("zA =",       zaField,   "Lower z bound"));
        p.add(vgap(6));
        p.add(inputRow("zB =",       zbField,   "Upper z bound  (zA < zB)"));
        p.add(vgap(18));
        p.add(goButton("Calculate ∫∫∫ f(x,y,z) dx dy dz", () -> {
            try {
                String expr = exprField.getText().trim();
                double xA = parseDouble(xaField, "xA"), xB = parseDouble(xbField, "xB");
                double yA = parseDouble(yaField, "yA"), yB = parseDouble(ybField, "yB");
                double zA = parseDouble(zaField, "zA"), zB = parseDouble(zbField, "zB");
                if (xA >= xB) throw new CalculatorException("xA must be less than xB");
                if (yA >= yB) throw new CalculatorException("yA must be less than yB");
                if (zA >= zB) throw new CalculatorException("zA must be less than zB");
                double result = engine.tripleIntegral(expr, xA, xB, yA, yB, zA, zB);
                showOk("∫∫∫ f(x,y,z) dx dy dz  =  " + fmt(result),
                    "f = " + expr
                    + "     x∈[" + xA + "," + xB + "]"
                    + "     y∈[" + yA + "," + yB + "]"
                    + "     z∈[" + zA + "," + zB + "]");
            } catch (CalculatorException ex) {
                showErr(ex.getMessage());
            }
        }));
        return p;
    }

    // =========================================================================
    // Shared result panel
    // =========================================================================

    private JPanel buildResultPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_DARK);
        panel.setBorder(titledBorder("Result"));
        panel.setPreferredSize(new Dimension(0, 115));

        resultArea = new JTextArea("Enter values above and press Calculate.");
        resultArea.setFont(FONT_RESULT);
        resultArea.setBackground(BG_DISPLAY);
        resultArea.setForeground(TEXT_PRI);
        resultArea.setCaretColor(TEXT_PRI);
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JScrollPane scroll = new JScrollPane(resultArea);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG_DISPLAY);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // Widget factory helpers
    // =========================================================================

    /** Container for a single tab — vertical BoxLayout */
    private JPanel tabPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(BG_PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        return p;
    }

    /** Label + text field + small hint text arranged as one horizontal row */
    private JPanel inputRow(String labelText, JTextField field, String hintText) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBackground(BG_PANEL);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_ACCENT);
        lbl.setPreferredSize(new Dimension(90, 28));
        lbl.setHorizontalAlignment(SwingConstants.RIGHT);

        JLabel hint = new JLabel(hintText);
        hint.setFont(FONT_HINT);
        hint.setForeground(TEXT_DIM);

        JPanel right = new JPanel(new BorderLayout(0, 2));
        right.setBackground(BG_PANEL);
        right.add(field, BorderLayout.CENTER);
        right.add(hint,  BorderLayout.SOUTH);

        row.add(lbl,   BorderLayout.WEST);
        row.add(right, BorderLayout.CENTER);
        return row;
    }

    private JTextField field(String defaultVal) {
        JTextField tf = new JTextField(defaultVal);
        tf.setFont(FONT_MONO);
        tf.setBackground(FIELD_BG);
        tf.setForeground(FIELD_FG);
        tf.setCaretColor(FIELD_FG);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COL),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        return tf;
    }

    private JButton goButton(String label, Runnable action) {
        JButton btn = new JButton(label);
        btn.setFont(FONT_BTN);
        btn.setBackground(BTN_GO);
        btn.setForeground(TEXT_PRI);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COL),
            BorderFactory.createEmptyBorder(9, 22, 9, 22)
        ));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(BTN_GO_H); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(BTN_GO);   }
        });
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private JLabel intro(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_INTRO);
        lbl.setForeground(TEXT_DIM);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private Component vgap(int h) {
        return Box.createVerticalStrut(h);
    }

    private TitledBorder titledBorder(String title) {
        TitledBorder b = BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(BORDER_COL, 1), title);
        b.setTitleColor(new Color(160, 165, 190));
        b.setTitleFont(new Font("SansSerif", Font.BOLD, 11));
        return b;
    }

    // =========================================================================
    // Output helpers
    // =========================================================================

    private void showOk(String result, String context) {
        resultArea.setForeground(TEXT_PRI);
        resultArea.setText(result + "\n\n" + context);
        resultArea.setCaretPosition(0);
    }

    private void showErr(String msg) {
        resultArea.setForeground(ERR_COL);
        resultArea.setText("⚠  " + msg);
        resultArea.setCaretPosition(0);
    }

    // =========================================================================
    // Parsing helpers
    // =========================================================================

    private double parseDouble(JTextField tf, String name) throws CalculatorException {
        String t = tf.getText().trim();
        try {
            return Double.parseDouble(t);
        } catch (NumberFormatException e) {
            throw new CalculatorException("Invalid value for \"" + name + "\": " + t);
        }
    }

    private int parseInt(JTextField tf, String name) throws CalculatorException {
        String t = tf.getText().trim();
        try {
            return Integer.parseInt(t);
        } catch (NumberFormatException e) {
            throw new CalculatorException("\"" + name + "\" must be a whole number, got: " + t);
        }
    }

    /** Format a result — integer if clean, otherwise 10 decimal places. */
    private String fmt(double v) {
        if (Double.isNaN(v))      return "NaN";
        if (Double.isInfinite(v)) return v > 0 ? "+∞" : "-∞";
        if (v == Math.floor(v) && Math.abs(v) < 1e12 && !Double.isInfinite(v))
            return String.valueOf((long) v);
        return String.format("%.10f", v);
    }
}
