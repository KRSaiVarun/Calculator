import java.awt.*;
import java.awt.event.*;
import javax.swing.*; 

public class Calculator extends JFrame {

    private JTextField display, expression;
    private JPanel keypad;
    private boolean newNumber = true;
    private double result = 0;
    private String operator = "";

    // Apple Colors
    private final Color BLACK = new Color(0, 0, 0);
    private final Color DARK = new Color(44, 44, 46);
    private final Color LIGHT = new Color(165, 165, 165);
    private final Color ORANGE = new Color(255, 159, 10);

    // Fonts (safe cross-platform)
    private final Font DISPLAY_FONT = new Font("SansSerif", Font.BOLD, 56);
    private final Font EXPR_FONT = new Font("SansSerif", Font.PLAIN, 20);
    private final Font BUTTON_FONT = new Font("SansSerif", Font.BOLD, 22);

    public Calculator() {
        setTitle("Calculator");
        setSize(420, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(BLACK);
        setLayout(new BorderLayout());

        buildDisplay();
        buildKeypad();
        addKeyBindings();

        setVisible(true);
    }

    /* ---------------- DISPLAY ---------------- */

    private void buildDisplay() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(BLACK);
        top.setBorder(BorderFactory.createEmptyBorder(40, 20, 20, 20));

        expression = new JTextField();
        expression.setEditable(false);
        expression.setBackground(BLACK);
        expression.setForeground(Color.GRAY);
        expression.setFont(EXPR_FONT);
        expression.setHorizontalAlignment(JTextField.RIGHT);
        expression.setBorder(null);

        display = new JTextField("0");
        display.setEditable(false);
        display.setBackground(BLACK);
        display.setForeground(Color.WHITE);
        display.setFont(DISPLAY_FONT);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setBorder(null);

        top.add(expression, BorderLayout.NORTH);
        top.add(display, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);
    }

    /* ---------------- KEYPAD ---------------- */

    private void buildKeypad() {
        keypad = new JPanel(new GridBagLayout());
        keypad.setBackground(BLACK);
        keypad.setBorder(BorderFactory.createEmptyBorder(10, 10, 20, 10));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH;
        g.weightx = 1;
        g.weighty = 1;
        g.insets = new Insets(8, 8, 8, 8);

        // Changed "+/-" to "⌫" (backspace)
        String[][] keys = {
                {"AC", "⌫", "%", "÷"},
                {"7", "8", "9", "×"},
                {"4", "5", "6", "-"},
                {"1", "2", "3", "+"},
                {"0", "0", ".", "="}
        };

        for (int r = 0; r < keys.length; r++) {
            for (int c = 0; c < keys[r].length; c++) {

                if (r == 4 && c == 1) continue; // skip 2nd zero

                g.gridx = c;
                g.gridy = r;
                g.gridwidth = (r == 4 && c == 0) ? 2 : 1;

                keypad.add(createButton(keys[r][c]), g);
            }
        }

        add(keypad, BorderLayout.CENTER);
    }

    /* ---------------- BUTTON ---------------- */

    private JButton createButton(String text) {

        Color baseColor =
                text.matches("[0-9.]") ? DARK :
                "÷×-+=".contains(text) ? ORANGE : LIGHT;

        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 100, 100);
                super.paintComponent(g);
            }
        };

        btn.setFont(BUTTON_FONT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBackground(baseColor);
        btn.setForeground(baseColor == LIGHT ? Color.BLACK : Color.WHITE);

        // Press animation
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                btn.setBackground(baseColor.darker());
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                btn.setBackground(baseColor);
            }
        });

        btn.addActionListener(e -> press(text));
        return btn;
    }

    /* ---------------- LOGIC (UPDATED WITH BACKSPACE) ---------------- */

    private void press(String key) {
        if (key.matches("[0-9]")) {
            display.setText(newNumber ? key : display.getText() + key);
            newNumber = false;
            return;
        }

        if (key.equals(".")) {
            if (!display.getText().contains(".")) {
                display.setText(display.getText() + ".");
            }
            return;
        }

        // Handle backspace key
        if (key.equals("⌫")) {
            String currentText = display.getText();
            if (currentText.length() > 1 && !currentText.equals("0")) {
                display.setText(currentText.substring(0, currentText.length() - 1));
            } else {
                display.setText("0");
                newNumber = true;
            }
            return;
        }

        double value = Double.parseDouble(display.getText());

        switch (key) {
            case "AC" -> {
                display.setText("0");
                expression.setText("");
                result = 0;
                operator = "";
                newNumber = true;
            }
            case "%" -> display.setText(format(value / 100));
            case "=" -> {
                calculate(value);
                display.setText(format(result));
                expression.setText("");
                operator = "";
                newNumber = true;
            }
            default -> {
                if (!operator.isEmpty()) calculate(value);
                else result = value;
                operator = key;
                expression.setText(format(result) + " " + key);
                newNumber = true;
            }
        }
    }

    private void calculate(double n) {
        switch (operator) {
            case "+" -> result += n;
            case "-" -> result -= n;
            case "×" -> result *= n;
            case "÷" -> result = n == 0 ? 0 : result / n;
        }
    }

    private String format(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v)) return "Error";
        if (v == (long) v) return String.valueOf((long) v);
        String s = String.format("%.10f", v);
        return s.replaceAll("0*$", "").replaceAll("\\.$", "");
    }

    private void addKeyBindings() {
        InputMap im = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getRootPane().getActionMap();

        String map = "0123456789.+-*/=";
        for (char c : map.toCharArray()) {
            im.put(KeyStroke.getKeyStroke(c), String.valueOf(c));
            am.put(String.valueOf(c), new AbstractAction() {
                public void actionPerformed(ActionEvent e) {
                    press(c == '*' ? "×" : c == '/' ? "÷" : String.valueOf(c));
                }
            });
        }

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "ENTER");
        am.put("ENTER", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                press("=");
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "ESC");
        am.put("ESC", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                press("AC");
            }
        });

        // Add backspace key binding
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), "BACKSPACE");
        am.put("BACKSPACE", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                press("⌫");
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Calculator::new);
    }
}
