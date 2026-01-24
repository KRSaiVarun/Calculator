import socketserver
import threading
import sys
import math
from typing import Optional


class CalculatorState:
    def __init__(self):
        self.display = "0"
        self.expression = ""
        self.new_number = True
        self.result = 0.0
        self.operator = ""
        self.should_clear_expression = False
        self._lock = threading.Lock()

    def press(self, key: str) -> None:
        with self._lock:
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

    def calculate(self, n: float) -> None:
        with self._lock:
            if self.operator == "+":
                self.result += n
            elif self.operator == "-":
                self.result -= n
            elif self.operator == "×":
                self.result *= n
            elif self.operator == "÷":
                if n == 0:
                    self.result = float('nan')  # Set to NaN for division by zero
                else:
                    self.result /= n

    def format_number(self, num: float) -> str:
        try:
            if math.isnan(num) or math.isinf(num):
                return "Error"
        except Exception:
            return "Error"

        # Normalize -0.0 to 0
        if abs(num) == 0:
            return "0"

        # Integer check using tolerance to avoid floating point glitches
        if abs(num - round(num)) < 1e-10:
            result = str(int(round(num)))
        else:
            result = f"{num:.10f}".rstrip('0').rstrip('.')
            if result == "":
                result = "0"

        # Handle large numbers
        if len(result) > 12:
            try:
                num_float = float(num)
                if abs(num_float) > 1e12 or (abs(num_float) < 1e-10 and num_float != 0):
                    return f"{num_float:.6e}"
                else:
                    return result[:12]
            except Exception:
                return result[:12]

        return result


class CalcTCPHandler(socketserver.StreamRequestHandler):
    def handle(self) -> None:
        try:
            # Read the command
            line = self.rfile.readline().decode('utf-8').strip()
            if not line:
                return

            # Parse command
            if line.startswith('PRESS:'):
                key = line[len('PRESS:'):]
                # Apply to server state
                if hasattr(self.server, 'calculator_state'):
                    self.server.calculator_state.press(key)

                    # Send response
                    disp = self.server.calculator_state.display
                    expr = self.server.calculator_state.expression
                    self.wfile.write((disp + '\n').encode('utf-8'))
                    self.wfile.write((expr + '\n').encode('utf-8'))
                else:
                    self.wfile.write(b'Error\n\n')
            else:
                # Unknown command
                self.wfile.write(b'Error\n\n')
        except Exception as e:
            # Handle any unexpected errors
            print(f"Error handling request: {e}")
            try:
                self.wfile.write(b'Error\n\n')
            except:
                pass


class ThreadedTCPServer(socketserver.ThreadingMixIn, socketserver.TCPServer):
    allow_reuse_address = True
    daemon_threads = True  # Allow server to exit even with active threads
    
    def __init__(self, *args, **kwargs):
        super().__init__(*args, **kwargs)
        self.calculator_state: Optional[CalculatorState] = None


def run_server(host: str = '127.0.0.1', port: int = 5050) -> None:
    try:
        server = ThreadedTCPServer((host, port), CalcTCPHandler)
        server.calculator_state = CalculatorState()

        print(f"Calculator backend listening on {host}:{port}")
        print("Press Ctrl+C to stop the server")

        # Start server
        try:
            server.serve_forever()
        except KeyboardInterrupt:
            print("\nShutting down server...")
            server.shutdown()
            server.server_close()
            print("Server stopped.")

    except OSError as e:
        print(f"Error starting server: {e}")
        print("Make sure port 5050 is available.")
    except Exception as e:
        print(f"Unexpected error: {e}")


if __name__ == '__main__':
    # Check if port is already in use
    import socket
    sock = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
    try:
        sock.bind(('127.0.0.1', 5050))
        sock.close()
        run_server()
    except socket.error:
        print("Port 5050 is already in use. Another instance might be running.")
        print("If not, wait a few seconds and try again.")
        sys.exit(1)
