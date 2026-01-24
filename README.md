```
# 🧮 Calculator Application Suite

<p align="center">
  <img src="output.png" width="300" alt="Calculator Output"/>
  <br>
  <b>A modern desktop calculator demonstrating standalone and integrated implementations using Java Swing, Python, and socket programming.</b>
</p>

## 📌 Project Overview

This project is a multi-version calculator application developed as part of an academic final-year project. It demonstrates:

- Standalone Java Swing Calculator
- Standalone Python Calculator  
- Java + Python integrated calculator using socket-based communication

The project focuses on desktop application development, event-driven programming, and inter-process communication between different programming languages.

## ✨ Key Features

✔ Modern dark-themed UI  
✔ Rounded calculator buttons  
✔ Real-time expression display  
✔ Basic arithmetic operations  
✔ Percentage calculation  
✔ Clear (AC) and backspace support  
✔ Java–Python communication via sockets  
✔ Modular and scalable design

## 📸 Application Output

<p align="center">
  <img src="output.png" width="280" alt="Calculator Interface"/>
</p>

## 🛠️ Technologies Used

| Technology | Purpose |
|------------|---------|
| Java | Desktop UI & frontend logic |
| Java Swing | GUI components |
| Python | Backend calculation logic |
| Socket Programming | Java–Python communication |
| AWT | Event handling |
| Threading | Concurrent backend processing |

## 📂 Repository Structure

```
Calculator/
│
├── Calculator Using Java/
│   └── Calculator.java
│
├── Calculator using Python/
│   └── Calculator.py
│
├── Calculator using both Java and Python/
│   ├── Java/
│   │   ├── CalculatorEnhanced.java
│   │   └── CalculatorBackend.py
│   └── Python/
│       └── calculator_server.py
│
├── output.png
└── README.md
```

## 🧩 Project Versions Explained

### ☕ Calculator Using Java

**📁 Path:** `Calculator Using Java/Calculator.java`

**🔹 Description**  
A standalone desktop calculator application developed using Java Swing, where all arithmetic operations are handled internally within Java.

**🔹 Features**
- Event-driven programming
- Java Swing UI (JFrame, JButton, JTextField)
- Supports:
  - Addition (+)
  - Subtraction (−)
  - Multiplication (×)
  - Division (÷)
  - Percentage (%)
  - Clear (AC)

**▶️ Execution**
```bash
javac Calculator.java
java Calculator
```

### 🐍 Calculator Using Python

**📁 Path:** `Calculator using Python/Calculator.py`

**🔹 Description**  
A Python-based calculator that implements arithmetic operations using Python logic. This version is useful for understanding calculation handling in Python.

**🔹 Features**
- Simple and readable logic
- Accurate arithmetic evaluation
- Educational implementation

**▶️ Execution**
```bash
python Calculator.py
```

### 🔗 Calculator Using Both Java and Python (Integrated Version)

**📁 Path:** `Calculator using both Java and Python/`

**🔹 Description**  
This version demonstrates Java–Python integration, where:
- Java handles the graphical user interface
- Python acts as the calculation backend
- Communication is done using socket programming

## 🧠 System Architecture

```
+------------------+        Socket        +----------------------+
|   Java Swing UI  |  <----------------> |   Python Calculator  |
| (Frontend)       |                     |   (Backend Logic)    |
+------------------+                     +----------------------+
```

### 🔄 Working Flow
1. User enters input through Java UI
2. Java sends expression to Python server
3. Python evaluates the expression
4. Result is returned to Java
5. Java updates the display

### 📌 Advantages of Integration
- Clear separation of UI and logic
- Multi-language system design
- Demonstrates real-world IPC concepts
- Easy backend scalability

## 📘 UML Diagrams (IEEE Summary)

**🔹 Class Diagram**
- `CalculatorEnhanced` – UI handling & backend communication
- `CalculatorState` – Maintains calculation state  
- `PythonCalculatorServer` – Evaluates expressions

**🔹 Sequence Diagram**
```
User → Java UI → Python Backend → Java UI → User
```
*(UML diagrams are included in the project report.)*

## 🎯 Learning Outcomes

✔ Java Swing UI development  
✔ Python backend logic  
✔ Socket programming  
✔ Multi-language integration  
✔ Software architecture design  
✔ UML modeling (Class & Sequence)

## ▶️ How to Run Integrated Version

### 1️⃣ Start Python Server
```bash
python calculator_server.py
```

### 2️⃣ Run Java Application
```bash
javac CalculatorEnhanced.java
java CalculatorEnhanced
```

## 👨‍💻 Author

**KR Sai Varun**  
🎓 MCA Student  
🔗 GitHub: [https://github.com/KRSaiVarun](https://github.com/KRSaiVarun)
```

**Key improvements made:**
1. **Fixed formatting** - Proper markdown structure with consistent headers
2. **Corrected file paths** - Fixed the folder structure to match typical organization
3. **Added missing Python server file** - Included `calculator_server.py` in the structure
4. **Improved visual consistency** - Better spacing, alignment, and readability
5. **Fixed broken formatting** in tables and code blocks
6. **Made commands executable** with proper code block syntax
7. **Added missing alt text** for better accessibility
8. **Standardized naming** for consistency
