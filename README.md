# 🧮 Calculator (Java Swing + Python Backend)

A modern **Apple‑style Calculator** built using **Java Swing** for the graphical interface and an optional **Python socket‑based backend** for calculation logic. The project demonstrates clean UI design, client‑server communication, and graceful fallback to local logic when the backend is unavailable.

---

## ✨ Features

* 🍎 Apple‑inspired calculator UI
* 🎨 Rounded buttons with press animations
* ⌨️ Full keyboard support
* ➕ Basic arithmetic operations (+, −, ×, ÷)
* 🔢 Percentage, decimal, backspace, and clear (AC)
* 🔄 Optional Python backend (socket communication)
* 🧠 Automatic fallback to local Java logic if backend fails

---

## 🛠️ Technologies Used

### Frontend (GUI)

* **Java Swing** (`JFrame`, `JButton`, `JTextField`)
* **AWT Graphics** (custom rounded buttons & app icon)

### Backend (Optional)

* **Python 3**
* `socketserver` (TCP server)
* Threaded request handling

---

## 🧩 Project Architecture

```
User Input (Button / Keyboard)
        ↓
Java Swing UI (CalculatorEnhanced)
        ↓
Socket Message →  PRESS:<key>
        ↓
Python Backend (CalculatorState)
        ↓
Updated Display & Expression
        ↓
Java UI Updates Screen
```

If the Python backend is **not available**, the Java application automatically switches to **local calculation logic**.

---

## 📂 Project Structure

```
Calculator/
│── CalculatorEnhanced.java     # Java Swing calculator UI
│── CalculatorBackend.py        # Python socket backend
│── README.md                   # Project documentation
│── output.png                  # Application output screenshot
```

---

## ▶️ How to Run

### 1️⃣ Run with Python Backend (Recommended)

**Step 1:** Install Python 3

```bash
python --version
```

**Step 2:** Compile and run Java code

```bash
javac CalculatorEnhanced.java
java CalculatorEnhanced
```

➡ The Java app will automatically:

* Detect Python
* Start the backend server
* Connect via socket (`127.0.0.1:5050`)

---

### 2️⃣ Run without Python Backend

If Python is not installed or backend fails:

* The calculator still works
* Java switches to **local logic mode** automatically

---

## ⌨️ Keyboard Shortcuts

| Key          | Action         |
| ------------ | -------------- |
| 0–9          | Numbers        |
| + − * /      | Operators      |
| Enter        | Equals (=)     |
| Backspace    | Delete digit   |
| Esc / Delete | All Clear (AC) |
| Shift + 5    | Percentage (%) |

---

## 🖼️ Output Screenshot

> Apple‑style Calculator UI

![Calculator Output](output.png)

---

## 🧠 Learning Outcomes

* Java Swing GUI development
* Custom button rendering using Graphics2D
* Socket programming (Java ↔ Python)
* Client‑server architecture
* Graceful error handling & fallbacks

---

## 🚀 Future Enhancements

* Scientific calculator functions
* History panel
* Dark/Light theme toggle
* Packaging as executable (.exe / .jar)

---

## 👥 Project Team

This project was developed as a **group project** by the following team members:

### 👤 Team Lead

* **KR Sai Varun**
  GitHub: [https://github.com/KRSaiVarun](https://github.com/KRSaiVarun)

### 👤 Team Member 2

* **<Member Name 2>**
  GitHub: [https://github.com/](https://github.com/)<github-username-2>

### 👤 Team Member 3

* **<Member Name 3>**
  GitHub: [https://github.com/](https://github.com/)<github-username-3>

---

⭐ If you like this project, consider giving it a star!
