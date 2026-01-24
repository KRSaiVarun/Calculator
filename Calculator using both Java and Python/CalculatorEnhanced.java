import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.*;
import java.text.DecimalFormat;
import javax.swing.*;

public class CalculatorEnhanced extends JFrame {
    private JTextField display, expression;
    private JPanel keypad;
    private boolean newNumber = true;
    private double result = 0;
    private String operator = "";
    private boolean shouldClearExpression = false;
    private boolean useBackend = true; // Flag to track if backend is available

    // Apple Colors
    private final Color BLACK = new Color(0, 0, 0);
    private final Color DARK = new Color(44, 44, 46);
    private final Color LIGHT = new Color(165, 165, 165);
    private final Color ORANGE = new Color(255, 159, 10);
    private final Color ORANGE_DARK = new Color(204, 127, 8);

    // Fonts
    private final Font DISPLAY_FONT = new Font("Helvetica Neue", Font.BOLD, 56);
    private final Font EXPR_FONT = new Font("Helvetica Neue", Font.PLAIN, 20);
    private final Font BUTTON_FONT = new Font("Helvetica Neue", Font.BOLD, 22);
    private final Font BUTTON_LARGE_FONT = new Font("Helvetica Neue", Font.BOLD, 24);

    // Decimal formatter
    private final DecimalFormat df = new DecimalFormat("#.##########");

    // Backend process handle
    private Process backendProcess = null;

    public CalculatorEnhanced() {
        // Try to start backend server (Python)
        if (!startBackendProcess()) {
            useBackend = false;
            JOptionPane.showMessageDialog(this,
                "Backend server not available.\nUsing local calculator logic.",
                "Info", JOptionPane.INFORMATION_MESSAGE);
        }

        setTitle("Calculator");
        setSize(420, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(BLACK);
        setLayout(new BorderLayout());

        // Set application icon
        setIconImage(createAppIcon());

        buildDisplay();
        buildKeypad();
        addKeyBindings();

        // Add shutdown hook to clean up backend
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                shutdownBackend();
            }
        });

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

        String[][] keys = {
                {"AC", "⌫", "%", "÷"},
                {"7", "8", "9", "×"},
                {"4", "5", "6", "-"},
                {"1", "2", "3", "+"},
                {"0", ".", "="}
        };

        for (int r = 0; r < keys.length; r++) {
            for (int c = 0; c < keys[r].length; c++) {
                g.gridx = c + (r == 4 && c >= 1 ? 1 : 0);
                g.gridwidth = (r == 4 && c == 0) ? 2 : 1;
                g.gridy = r;

                keypad.add(createButton(keys[r][c]), g);
            }
        }

        add(keypad, BorderLayout.CENTER);
    }

    /* ---------------- BUTTON ---------------- */

    private JButton createButton(String text) {
        Color baseColor;
        Color textColor;

        if (text.matches("[0-9.]") ) {
            baseColor = DARK;
            textColor = Color.WHITE;
        } else if ("÷×-+=".contains(text)) {
            baseColor = ORANGE;
            textColor = Color.WHITE;
        } else {
            baseColor = LIGHT;
            textColor = Color.BLACK;
        }

        JButton btn = new RoundedButton(text, 100);
        btn.setFont(text.equals("0") ? BUTTON_LARGE_FONT : BUTTON_FONT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBackground(baseColor);
        btn.setForeground(textColor);

        // Press animation
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                btn.setBackground(baseColor.equals(ORANGE) ? ORANGE_DARK : baseColor.darker());
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                btn.setBackground(baseColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(baseColor);
            }
        });

        btn.addActionListener(e -> press(text));
        return btn;
    }

    /* ---------------- CUSTOM ROUNDED BUTTON ---------------- */

    class RoundedButton extends JButton {
        private int radius;

        public RoundedButton(String text, int radius) {
            super(text);
            this.radius = radius;
            setContentAreaFilled(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Paint rounded background
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);

            // Paint text
            super.paintComponent(g);
        }

        @Override
        protected void paintBorder(Graphics g) {
            // No border
        }
    }

    /* ---------------- CALCULATOR LOGIC ---------------- */

    private void press(String key) {
        if (useBackend) {
            sendToBackend(key);
        } else {
            localPress(key);
        }
    }

    private void localPress(String key) {
        String currentText = display.getText();

        // Handle number input
        if (key.matches("[0-9]")) {
            if (newNumber || currentText.equals("0")) {
                display.setText(key);
                if (shouldClearExpression) {
                    expression.setText("");
                    shouldClearExpression = false;
                }
            } else {
                display.setText(currentText + key);
            }
            newNumber = false;
            return;
        }

        // Decimal point
        if (key.equals(".")) {
            if (!currentText.contains(".")) {
                display.setText(currentText + ".");
                newNumber = false;
            }
            return;
        }

        // Backspace
        if (key.equals("⌫")) {
            if (currentText.length() > 1 && !currentText.equals("0")) {
                display.setText(currentText.substring(0, currentText.length() - 1));
            } else {
                display.setText("0");
                newNumber = true;
            }
            return;
        }

        // Get current value
        double value;
        try {
            value = Double.parseDouble(currentText);
        } catch (NumberFormatException e) {
            value = 0;
        }

        // All Clear
        if (key.equals("AC")) {
            display.setText("0");
            expression.setText("");
            result = 0;
            operator = "";
            newNumber = true;
            shouldClearExpression = false;
            return;
        }

        // Percentage
        if (key.equals("%")) {
            display.setText(formatNumber(value / 100));
            newNumber = true;
            return;
        }

        // Equals
        if (key.equals("=")) {
            if (!operator.isEmpty()) {
                calculate(value);
                expression.setText("");
                operator = "";
            }
            display.setText(formatNumber(result));
            newNumber = true;
            shouldClearExpression = true;
            return;
        }

        // Operators: +, -, ×, ÷
        if (key.matches("[+\\-×÷]")) {
            if (!operator.isEmpty()) {
                calculate(value);
            } else {
                result = value;
            }
            operator = key;
            expression.setText(formatNumber(result) + " " + key);
            display.setText(formatNumber(result));
            newNumber = true;
        }
    }

    private void calculate(double n) {
        switch (operator) {
            case "+":
                result += n;
                break;
            case "-":
                result -= n;
                break;
            case "×":
                result *= n;
                break;
            case "÷":
                if (n == 0) {
                    result = Double.NaN;
                } else {
                    result /= n;
                }
                break;
        }
    }

    private String formatNumber(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return "Error";
        }

        // Remove trailing zeros
        String str = df.format(value);
        if (str.contains(".")) {
            str = str.replaceAll("0*$", "").replaceAll("\\.$", "");
        }

        // Format large numbers
        if (str.length() > 12) {
            if (Math.abs(value) > 1e12 || Math.abs(value) < 1e-10 && value != 0) {
                return String.format("%.6e", value);
            }
            return str.substring(0, 12);
        }

        return str.equals("") ? "0" : str;
    }

    /* ---------------- KEY BINDINGS ---------------- */

    private void addKeyBindings() {
        InputMap im = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getRootPane().getActionMap();

        // Number and operator keys
        String map = "0123456789.+-*/=";
        for (char c : map.toCharArray()) {
            im.put(KeyStroke.getKeyStroke(c), String.valueOf(c));
            am.put(String.valueOf(c), new AbstractAction() {
                public void actionPerformed(ActionEvent e) {
                    press(c == '*' ? "×" : c == '/' ? "÷" : String.valueOf(c));
                }
            });
        }

        // Special keys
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

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), "BACKSPACE");
        am.put("BACKSPACE", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                press("⌫");
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "DELETE");
        am.put("DELETE", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                press("AC");
            }
        });

        // Percentage key
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_5, InputEvent.SHIFT_DOWN_MASK), "%");
        am.put("%", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                press("%");
            }
        });
    }

    // Start Python backend process (if available)
    private boolean startBackendProcess() {
        try {
            // Try multiple possible Python command names
            String[] pythonCommands = {"python3", "python", "py"};
            ProcessBuilder pb = null;

            for (String cmd : pythonCommands) {
                try {
                    // First check if Python is available
                    Process check = Runtime.getRuntime().exec(cmd + " --version");
                    if (check.waitFor() == 0) {
                        // Try to find the Python script in the current directory
                        File currentDir = new File(".");
                        File script = new File("CalculatorBackend.py");

                        if (!script.exists()) {
                            // Create the script if it doesn't exist
                            createPythonBackendScript(script);
                        }

                        pb = new ProcessBuilder(cmd, script.getAbsolutePath());
                        pb.directory(currentDir);
                        break;
                    }
                } catch (Exception e) {
                    // Try next command
                }
            }

            if (pb == null) {
                System.err.println("Python not found");
                return false;
            }

            pb.redirectErrorStream(true);
            backendProcess = pb.start();

            // Wait a bit for server to start
            Thread.sleep(1000);

            // Test connection
            if (testBackendConnection()) {
                System.out.println("Backend server started successfully");
                return true;
            } else {
                backendProcess.destroy();
                return false;
            }

        } catch (Exception e) {
            System.err.println("Could not start Python backend: " + e.getMessage());
            return false;
        }
    }

    private boolean testBackendConnection() {
        try (Socket sock = new Socket("127.0.0.1", 5050)) {
            sock.setSoTimeout(1000);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void createPythonBackendScript(File scriptFile) {
        try (PrintWriter writer = new PrintWriter(scriptFile)) {
            writer.println("""
import socketserver
import threading

class CalculatorState:
    def __init__(self):
        self.display = "0"
        self.expression = ""
        self.new_number = True
        self.result = 0.0
        self.operator = ""
        self.should_clear_expression = False

    def press(self, key):
        currentText = self.display

        # Number input
        if key.isdigit():
            if self.new_number or currentText == "0":
                self.display = key
                if self.should_clear_expression:
                    self.expression = ""
                    self.should_clear_expression = False
            else:
                self.display = currentText + key
            self.new_number = False
            return

        # Decimal point
        if key == ".":
            if "." not in currentText:
                self.display = currentText + "."
                self.new_number = False
            return

        # Backspace
        if key == "⌫":
            if len(currentText) > 1 and currentText != "0":
                self.display = currentText[:-1]
            else:
                self.display = "0"
                self.new_number = True
            return

        # Try numeric value for operations
        try:
            value = float(self.display)
        except Exception:
            value = 0.0

        if key == "AC":
            self.display = "0"
            self.expression = ""
            self.result = 0.0
            self.operator = ""
            self.new_number = True
            self.should_clear_expression = False
            return

        if key == "%":
            self.display = self.format_number(value / 100)
            self.new_number = True
            return

        if key == "=":
            if self.operator:
                self.calculate(value)
                self.expression = ""
                self.operator = ""
            self.display = self.format_number(self.result)
            self.new_number = True
            self.should_clear_expression = True
            return

        # Operators
        if key in ["+", "-", "×", "÷"]:
            if self.operator:
                self.calculate(value)
            else:
                self.result = value
            self.operator = key
            self.expression = f"{self.format_number(self.result)} {key}"
            self.display = self.format_number(self.result)
            self.new_number = True
            return

    def calculate(self, n):
        if self.operator == "+":
            self.result += n
        elif self.operator == "-":
            self.result -= n
        elif self.operator == "×":
            self.result *= n
        elif self.operator == "÷":
            if n == 0:
                self.result = float('nan')
            else:
                self.result /= n

    def format_number(self, num):
        try:
            if num != num or abs(num) == float('inf'):
                return "Error"
        except Exception:
            return "Error"

        # Integer
        if int(num) == num:
            return str(int(num))

        s = f"{num:.10f}".rstrip('0').rstrip('.')
        return s if s != "" else "0"


class CalcTCPHandler(socketserver.StreamRequestHandler):
    def handle(self):
        # Each request is single-line commands like: PRESS:<key>\\n
        line = self.rfile.readline().decode('utf-8').strip()
        if not line:
            return
        # Parse
        if line.startswith('PRESS:'):
            key = line[len('PRESS:'):]
            # apply to server state
            self.server.state.press(key)
            # send two-line response: display then expression
            disp = self.server.state.display
            expr = self.server.state.expression
            self.wfile.write((disp + '\\n').encode('utf-8'))
            self.wfile.write((expr + '\\n').encode('utf-8'))
        else:
            # unknown command
            self.wfile.write(b'Error\\n\\n')


class ThreadedTCPServer(socketserver.ThreadingMixIn, socketserver.TCPServer):
    allow_reuse_address = True


def run_server(host='127.0.0.1', port=5050):
    server = ThreadedTCPServer((host, port), CalcTCPHandler)
    server.state = CalculatorState()
    with server:
        print(f"Calculator backend listening on {host}:{port}")
        try:
            server.serve_forever()
        except KeyboardInterrupt:
            pass


if __name__ == '__main__':
    run_server()
""");
        } catch (IOException e) {
            System.err.println("Failed to create Python script: " + e.getMessage());
        }
    }

    // Send a key press to the Python backend
    private void sendToBackend(String key) {
        try (Socket sock = new Socket("127.0.0.1", 5050)) {
            sock.setSoTimeout(1500);
            try (BufferedWriter w = new BufferedWriter(new OutputStreamWriter(sock.getOutputStream(), "UTF-8"));
                 BufferedReader r = new BufferedReader(new InputStreamReader(sock.getInputStream(), "UTF-8"))) {
                w.write("PRESS:");
                w.write(key);
                w.write('\n');
                w.flush();

                String disp = r.readLine();
                String expr = r.readLine();
                if (disp != null) display.setText(disp);
                if (expr != null) expression.setText(expr);
            }
        } catch (Exception ex) {
            // Backend failed, switch to local mode
            System.err.println("Backend communication failed: " + ex.getMessage());
            useBackend = false;
            localPress(key);
        }
    }

    private void shutdownBackend() {
        if (backendProcess != null && backendProcess.isAlive()) {
            backendProcess.destroy();
            try {
                backendProcess.waitFor(2000, java.util.concurrent.TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                backendProcess.destroyForcibly();
            }
        }
    }

    /* ---------------- APP ICON ---------------- */

    private Image createAppIcon() {
        // Create a simple calculator icon
        int size = 64;
        BufferedImage icon = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = icon.createGraphics();

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw rounded rectangle background
        g2.setColor(new Color(44, 44, 46));
        g2.fillRoundRect(0, 0, size, size, 16, 16);

        // Draw calculator display
        g2.setColor(new Color(0, 0, 0));
        g2.fillRoundRect(8, 8, size - 16, 16, 4, 4);

        // Draw buttons
        g2.setColor(new Color(165, 165, 165));
        g2.fillOval(12, 30, 10, 10);
        g2.fillOval(42, 30, 10, 10);

        g2.setColor(new Color(255, 159, 10));
        g2.fillOval(12, 45, 10, 10);
        g2.fillOval(42, 45, 10, 10);

        g2.dispose();
        return icon;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Set system look and feel
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new CalculatorEnhanced();
        });
    }
}
