import tkinter as tk
from tkinter import font
import math

class Calculator:
    def __init__(self):
        self.root = tk.Tk()
        self.root.title("Calculator")
        self.root.geometry("375x667")  # iPhone-like dimensions
        self.root.resizable(False, False)
        self.root.configure(bg="#000000")

        # Set window icon
        try:
            self.root.iconbitmap('calculator_icon.ico')
        except:
            pass

        # Apple Calculator Colors
        self.BLACK = "#000000"
        self.DARK_GRAY = "#333333"
        self.LIGHT_GRAY = "#A5A5A5"
        self.ORANGE = "#FF9F0A"
        self.ORANGE_DARK = "#CC7F08"
        self.WHITE = "#FFFFFF"

        # State variables
        self.current_number = "0"
        self.stored_number = 0
        self.current_operator = ""
        self.should_reset_display = False
        self.has_decimal = False

        # Build UI
        self.setup_fonts()
        self.build_display()
        self.build_keypad()
        self.setup_key_bindings()

        self.root.mainloop()

    def setup_fonts(self):
        # Use system fonts
        self.display_font = font.Font(family="Helvetica", size=80, weight="normal")
        self.button_font = font.Font(family="Helvetica", size=32, weight="normal")
        self.button_font_large = font.Font(family="Helvetica", size=36, weight="normal")

    def build_display(self):
        # Main display area
        display_frame = tk.Frame(self.root, bg=self.BLACK, height=200)
        display_frame.pack(fill=tk.BOTH, expand=True)
        display_frame.pack_propagate(False)

        # Display label
        self.display_var = tk.StringVar(value="0")
        display_label = tk.Label(
            display_frame,
            textvariable=self.display_var,
            font=self.display_font,
            fg=self.WHITE,
            bg=self.BLACK,
            anchor="e",
            padx=30,
            pady=50
        )
        display_label.pack(fill=tk.BOTH, expand=True)

    def create_button(self, parent, text, row, col, col_span=1, is_number=False, is_zero=False):
        # Determine button color
        if is_number:
            bg_color = self.DARK_GRAY
            fg_color = self.WHITE
        elif text in ["÷", "×", "-", "+", "="]:
            bg_color = self.ORANGE
            fg_color = self.WHITE
        else:
            bg_color = self.LIGHT_GRAY
            fg_color = self.BLACK

        # Create button frame
        btn_frame = tk.Frame(
            parent,
            bg=self.BLACK,
            height=90,
            width=90 if not is_zero else 190  # Zero button is wider
        )
        btn_frame.grid_propagate(False)

        # Special grid placement for zero button
        if is_zero:
            btn_frame.grid(row=row, column=col, columnspan=2, padx=2, pady=2, sticky="nsew")
        else:
            btn_frame.grid(row=row, column=col, columnspan=col_span, padx=2, pady=2, sticky="nsew")

        # Create circular button effect
        button = tk.Label(
            btn_frame,
            text=text,
            font=self.button_font_large if is_zero else self.button_font,
            fg=fg_color,
            bg=bg_color,
            relief="flat",
            cursor="hand2"
        )
        button.place(relx=0.5, rely=0.5, anchor="center", width=80 if not is_zero else 180, height=80)

        # Bind events
        def on_enter(e):
            if bg_color == self.ORANGE:
                button.config(bg=self.ORANGE_DARK)
            else:
                # Lighten the color
                r = int(bg_color[1:3], 16)
                g = int(bg_color[3:5], 16)
                b = int(bg_color[5:7], 16)
                r = min(255, r + 20)
                g = min(255, g + 20)
                b = min(255, b + 20)
                button.config(bg=f"#{r:02x}{g:02x}{b:02x}")

        def on_leave(e):
            button.config(bg=bg_color)

        def on_click(e):
            self.button_press(text)

        button.bind("<Enter>", on_enter)
        button.bind("<Leave>", on_leave)
        button.bind("<Button-1>", on_click)

        return button

    def build_keypad(self):
        # Keypad frame
        keypad_frame = tk.Frame(self.root, bg=self.BLACK)
        keypad_frame.pack(fill=tk.BOTH, expand=True, padx=10, pady=(0, 20))

        # Configure grid for 5x4 layout
        for i in range(5):
            keypad_frame.grid_rowconfigure(i, weight=1)
        for i in range(4):
            keypad_frame.grid_columnconfigure(i, weight=1)

        # Updated button layout with Backspace instead of +/-
        buttons = [
            # Row 1: AC, ⌫, %, ÷
            {"text": "AC", "row": 0, "col": 0, "is_number": False},
            {"text": "⌫", "row": 0, "col": 1, "is_number": False},
            {"text": "%", "row": 0, "col": 2, "is_number": False},
            {"text": "÷", "row": 0, "col": 3, "is_number": False},

            # Row 2: 7, 8, 9, ×
            {"text": "7", "row": 1, "col": 0, "is_number": True},
            {"text": "8", "row": 1, "col": 1, "is_number": True},
            {"text": "9", "row": 1, "col": 2, "is_number": True},
            {"text": "×", "row": 1, "col": 3, "is_number": False},

            # Row 3: 4, 5, 6, -
            {"text": "4", "row": 2, "col": 0, "is_number": True},
            {"text": "5", "row": 2, "col": 1, "is_number": True},
            {"text": "6", "row": 2, "col": 2, "is_number": True},
            {"text": "-", "row": 2, "col": 3, "is_number": False},

            # Row 4: 1, 2, 3, +
            {"text": "1", "row": 3, "col": 0, "is_number": True},
            {"text": "2", "row": 3, "col": 1, "is_number": True},
            {"text": "3", "row": 3, "col": 2, "is_number": True},
            {"text": "+", "row": 3, "col": 3, "is_number": False},

            # Row 5: 0, ., =
            {"text": "0", "row": 4, "col": 0, "is_number": True, "is_zero": True, "col_span": 2},
            {"text": ".", "row": 4, "col": 2, "is_number": True},
            {"text": "=", "row": 4, "col": 3, "is_number": False},
        ]

        # Create buttons
        for btn_config in buttons:
            self.create_button(
                keypad_frame,
                text=btn_config["text"],
                row=btn_config["row"],
                col=btn_config["col"],
                col_span=btn_config.get("col_span", 1),
                is_number=btn_config["is_number"],
                is_zero=btn_config.get("is_zero", False)
            )

    def button_press(self, button_text):
        current_display = self.display_var.get()

        # Handle numbers
        if button_text in "0123456789":
            if self.should_reset_display or current_display == "0":
                self.current_number = button_text
                self.should_reset_display = False
            else:
                self.current_number += button_text
            self.display_var.set(self.current_number)
            return

        # Handle decimal point
        if button_text == ".":
            if "." not in self.current_number:
                self.current_number += "."
                self.display_var.set(self.current_number)
            return

        # Handle clear
        if button_text == "AC":
            self.current_number = "0"
            self.stored_number = 0
            self.current_operator = ""
            self.should_reset_display = False
            self.has_decimal = False
            self.display_var.set("0")
            return

        # Handle backspace (⌫)
        if button_text == "⌫":
            if len(self.current_number) > 1:
                self.current_number = self.current_number[:-1]
                # If we removed a decimal point
                if self.current_number.endswith("."):
                    self.current_number = self.current_number[:-1]
                    self.has_decimal = False
            else:
                self.current_number = "0"
            self.display_var.set(self.current_number)
            return

        # Handle percentage
        if button_text == "%":
            try:
                value = float(current_display) / 100
                self.current_number = self.format_number(value)
                self.display_var.set(self.current_number)
            except:
                self.display_var.set("Error")
            return

        # Handle operators
        if button_text in ["÷", "×", "-", "+"]:
            if self.current_operator and not self.should_reset_display:
                self.calculate_result()

            self.stored_number = float(self.current_number)
            self.current_operator = button_text
            self.should_reset_display = True
            return

        # Handle equals
        if button_text == "=":
            if self.current_operator:
                self.calculate_result()
                self.current_operator = ""
            self.should_reset_display = True
            return

    def calculate_result(self):
        try:
            current_value = float(self.current_number)

            if self.current_operator == "÷":
                if current_value == 0:
                    result = "Error"
                else:
                    result = self.stored_number / current_value
            elif self.current_operator == "×":
                result = self.stored_number * current_value
            elif self.current_operator == "-":
                result = self.stored_number - current_value
            elif self.current_operator == "+":
                result = self.stored_number + current_value
            else:
                result = current_value

            if isinstance(result, float) and (math.isnan(result) or math.isinf(result)):
                self.display_var.set("Error")
                self.current_number = "0"
            else:
                self.current_number = self.format_number(result)
                self.display_var.set(self.current_number)
                self.stored_number = result

        except Exception as e:
            self.display_var.set("Error")
            self.current_number = "0"

    def format_number(self, num):
        # Check if it's an integer
        if isinstance(num, float) and num.is_integer():
            num = int(num)

        # Convert to string
        str_num = str(num)

        # Remove trailing zeros for floats
        if "." in str_num:
            str_num = str_num.rstrip("0").rstrip(".")

        # Handle very large or small numbers
        if len(str_num) > 12:
            try:
                return f"{float(num):.6e}"
            except:
                return str_num[:12]

        return str_num if str_num != "" else "0"

    def setup_key_bindings(self):
        # Number keys
        for num in "0123456789":
            self.root.bind(num, lambda e, n=num: self.button_press(n))

        # Operator keys
        self.root.bind("+", lambda e: self.button_press("+"))
        self.root.bind("-", lambda e: self.button_press("-"))
        self.root.bind("*", lambda e: self.button_press("×"))
        self.root.bind("/", lambda e: self.button_press("÷"))

        # Special keys
        self.root.bind(".", lambda e: self.button_press("."))
        self.root.bind("=", lambda e: self.button_press("="))
        self.root.bind("<Return>", lambda e: self.button_press("="))
        self.root.bind("<Escape>", lambda e: self.button_press("AC"))
        self.root.bind("<BackSpace>", lambda e: self.button_press("⌫"))

        # Percentage key
        self.root.bind("%", lambda e: self.button_press("%"))

if __name__ == "__main__":
    Calculator()
