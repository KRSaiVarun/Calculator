import tkinter as tk
from tkinter import font
import re

class Calculator:
    def __init__(self):
        self.root = tk.Tk()
        self.root.title("Calculator")
        self.root.geometry("420x680")
        self.root.resizable(False, False)
        self.root.configure(bg="#000000")

        # Colors
        self.BLACK = "#000000"
        self.DARK = "#2C2C2E"
        self.LIGHT = "#A5A5A5"
        self.ORANGE = "#FF9F0A"

        # State variables
        self.new_number = True
        self.result = 0
        self.operator = ""
        self.current_display = "0"

        # Build UI
        self.setup_fonts()
        self.build_display()
        self.build_keypad()
        self.setup_key_bindings()

        self.root.mainloop()

    def setup_fonts(self):
        self.display_font = font.Font(family="Helvetica", size=56, weight="bold")
        self.expr_font = font.Font(family="Helvetica", size=20)
        self.button_font = font.Font(family="Helvetica", size=22, weight="bold")

    def build_display(self):
        # Main container for display
        top_frame = tk.Frame(self.root, bg=self.BLACK, height=200)
        top_frame.pack(fill=tk.BOTH, expand=False)
        top_frame.pack_propagate(False)

        # Expression display (smaller text, top)
        self.expression_var = tk.StringVar()
        expression_label = tk.Label(
            top_frame,
            textvariable=self.expression_var,
            font=self.expr_font,
            fg="#808080",
            bg=self.BLACK,
            anchor="e",
            pady=20
        )
        expression_label.pack(fill=tk.BOTH, expand=True, padx=20)

        # Main display
        self.display_var = tk.StringVar(value="0")
        display_label = tk.Label(
            top_frame,
            textvariable=self.display_var,
            font=self.display_font,
            fg="white",
            bg=self.BLACK,
            anchor="e",
            padx=20
        )
        display_label.pack(fill=tk.BOTH, expand=True, padx=20)

    def create_button(self, text, frame, row, col, colspan=1, is_zero=False):
        # Determine button color
        if text in "0123456789.":
            bg_color = self.DARK
            fg_color = "white"
        elif text in "÷×-+=":
            bg_color = self.ORANGE
            fg_color = "white"
        else:
            bg_color = self.LIGHT
            fg_color = "black"

        # Calculate button width based on colspan
        width = 1 if not is_zero else 2

        # Create button with rounded corners using a canvas
        btn_frame = tk.Frame(
            frame,
            bg=self.BLACK,
            width=80*width + (8*(width-1)),
            height=80
        )
        btn_frame.grid(row=row, column=col, columnspan=colspan, padx=4, pady=4, sticky="nsew")
        btn_frame.grid_propagate(False)

        canvas = RoundedCanvas(
            btn_frame,
            width=80*width + (8*(width-1)),
            height=80,
            bg=self.BLACK,
            highlightthickness=0
        )
        canvas.pack(fill=tk.BOTH, expand=True)

        # Create rounded rectangle
        rect_id = canvas.create_rounded_rect(
            0, 0,
            80*width + (8*(width-1)), 80,
            radius=50,
            fill=bg_color,
            outline=bg_color
        )

        # Add text
        text_id = canvas.create_text(
            (80*width + (8*(width-1))) // 2,
            40,
            text=text,
            font=self.button_font,
            fill=fg_color
        )

        # Bind events for press animation
        def on_press(event):
            canvas.itemconfig(rect_id, fill=self.darken_color(bg_color))

        def on_release(event):
            canvas.itemconfig(rect_id, fill=bg_color)
            self.press(text)

        canvas.bind("<Button-1>", on_press)
        canvas.bind("<ButtonRelease-1>", on_release)

        # Make the canvas respond to mouse events
        canvas.bindtags((canvas, self.root, "all"))

        return btn_frame

    def darken_color(self, color_hex):
        # Convert hex to RGB, darken, and convert back
        r = int(color_hex[1:3], 16)
        g = int(color_hex[3:5], 16)
        b = int(color_hex[5:7], 16)

        r = max(0, r - 30)
        g = max(0, g - 30)
        b = max(0, b - 30)

        return f"#{r:02x}{g:02x}{b:02x}"

    def build_keypad(self):
        # Keypad frame
        keypad_frame = tk.Frame(self.root, bg=self.BLACK, height=480)
        keypad_frame.pack(fill=tk.BOTH, expand=True, padx=10, pady=(0, 20))

        # Configure grid
        for i in range(5):
            keypad_frame.grid_rowconfigure(i, weight=1, uniform="row")
        for i in range(4):
            keypad_frame.grid_columnconfigure(i, weight=1, uniform="col")

        # Button layout with backspace
        buttons = [
            ["AC", "⌫", "%", "÷"],
            ["7", "8", "9", "×"],
            ["4", "5", "6", "-"],
            ["1", "2", "3", "+"],
            ["0", ".", "="]
        ]

        # Create buttons
        for row, row_buttons in enumerate(buttons):
            col = 0
            for button_text in row_buttons:
                if row == 4 and button_text == "0":
                    # Zero button takes 2 columns
                    self.create_button(button_text, keypad_frame, row, col, colspan=2, is_zero=True)
                    col += 2
                elif row == 4 and button_text == "=":
                    # Equals button
                    self.create_button(button_text, keypad_frame, row, 3, colspan=1)
                elif row == 4 and button_text == ".":
                    # Decimal point
                    self.create_button(button_text, keypad_frame, row, 2, colspan=1)
                else:
                    self.create_button(button_text, keypad_frame, row, col, colspan=1)
                    col += 1

    def press(self, key):
        current_text = self.display_var.get()

        # Number input
        if key in "0123456789":
            if self.new_number or current_text == "0":
                self.display_var.set(key)
            else:
                self.display_var.set(current_text + key)
            self.new_number = False
            return

        # Decimal point
        if key == ".":
            if "." not in current_text:
                self.display_var.set(current_text + ".")
                self.new_number = False
            return

        # Backspace
        if key == "⌫":
            if len(current_text) > 1 and current_text != "0":
                self.display_var.set(current_text[:-1])
            else:
                self.display_var.set("0")
                self.new_number = True
            return

        try:
            value = float(current_text)
        except ValueError:
            value = 0

        # Handle operations
        if key == "AC":
            self.display_var.set("0")
            self.expression_var.set("")
            self.result = 0
            self.operator = ""
            self.new_number = True

        elif key == "%":
            self.display_var.set(self.format_number(value / 100))

        elif key == "=":
            if self.operator:
                self.calculate(value)
                self.display_var.set(self.format_number(self.result))
                self.expression_var.set("")
                self.operator = ""
                self.new_number = True

        else:  # Operators: ÷, ×, -, +
            if self.operator:
                self.calculate(value)
            else:
                self.result = value

            self.operator = key
            self.expression_var.set(f"{self.format_number(self.result)} {key}")
            self.new_number = True

    def calculate(self, n):
        if self.operator == "+":
            self.result += n
        elif self.operator == "-":
            self.result -= n
        elif self.operator == "×":
            self.result *= n
        elif self.operator == "÷":
            self.result = 0 if n == 0 else self.result / n

    def format_number(self, num):
        if not isinstance(num, (int, float)):
            return "Error"

        # Check for NaN or infinity
        if num != num or abs(num) == float('inf'):
            return "Error"

        # If it's an integer, don't show decimal
        if num == int(num):
            return str(int(num))

        # Format with up to 10 decimal places, then strip trailing zeros
        formatted = f"{num:.10f}"
        formatted = formatted.rstrip('0').rstrip('.') if '.' in formatted else formatted

        return formatted

    def setup_key_bindings(self):
        # Number keys
        for num in "0123456789":
            self.root.bind(num, lambda e, n=num: self.press(n))

        # Operator keys
        self.root.bind("+", lambda e: self.press("+"))
        self.root.bind("-", lambda e: self.press("-"))
        self.root.bind("*", lambda e: self.press("×"))
        self.root.bind("/", lambda e: self.press("÷"))

        # Special keys
        self.root.bind(".", lambda e: self.press("."))
        self.root.bind("=", lambda e: self.press("="))
        self.root.bind("<Return>", lambda e: self.press("="))
        self.root.bind("<Escape>", lambda e: self.press("AC"))
        self.root.bind("<BackSpace>", lambda e: self.press("⌫"))
        self.root.bind("%", lambda e: self.press("%"))

        # Also bind lowercase x for multiplication
        self.root.bind("x", lambda e: self.press("×"))
        self.root.bind("X", lambda e: self.press("×"))

# RoundedCanvas subclass to support rounded rectangles
class RoundedCanvas(tk.Canvas):
    def create_rounded_rect(self, x1, y1, x2, y2, radius=25, **kwargs):
        points = [
            x1+radius, y1,
            x2-radius, y1,
            x2, y1,
            x2, y1+radius,
            x2, y2-radius,
            x2, y2,
            x2-radius, y2,
            x1+radius, y2,
            x1, y2,
            x1, y2-radius,
            x1, y1+radius,
            x1, y1
        ]
        return self.create_polygon(points, **kwargs, smooth=True)

if __name__ == "__main__":
    Calculator()
