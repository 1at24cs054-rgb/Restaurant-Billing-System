# The Paladar - Smart Restaurant POS

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![Swing](https://img.shields.io/badge/GUI-Swing-blue)
![SQLite](https://img.shields.io/badge/Database-SQLite-lightgrey)

A completely overhauled, premium Java Swing desktop application designed for luxury restaurants. It features a modern dark-mode aesthetic with custom-styled components, rounded glassmorphism panels, and a sleek user experience, built over an MVC architecture using SQLite and JDBC.

## ✨ Premium Features

*   **Luxury Dark UI:** Custom `UITheme` with smooth rounded corners, #FF7A00 orange highlights, and dark moody background panels for a premium feel.
*   **Immersive Splash & Login:** Branded splash screen loading experience and a beautiful, blurred-style login card.
*   **Dashboard & Analytics:** Real-time summary cards, interactive mock charts (Weekly Trends, Category Sales), and edge-to-edge featured photography.
*   **Dynamic Point of Sale (POS):** 3-panel layout (Interactive category sidebar, responsive food image grid, and a live-updating cart summary).
*   **Professional Receipts:** Clean, printed-style receipt dialog built for high-end restaurants.

## 📁 Project Structure

*   `src/model` - Data models (FoodItem, Order, OrderItem, Bill)
*   `src/database` - SQLite connection and DAO classes
*   `src/service` - Business logic and billing processing
*   `src/ui` - The completely overhauled luxury Swing UI screens
*   `src/util` - Shared utilities like `UITheme.java` and `CurrencyUtil.java`
*   `resources/images` - Premium high-resolution food photography for the menu items

## 🚀 How to Run

1.  Make sure **Java 17+** is installed on your system.
2.  Open a terminal in the project folder.
3.  Compile the project:
    ```bash
    mkdir out
    javac -cp "lib/*" -d out -sourcepath src src/Main.java
    ```
4.  Run the application:
    ```bash
    java -cp "out;lib/*" Main
    ```

*On the first run, the SQLite database file (`restaurant.db`) will be created automatically, and the menu items will be seeded.*

## 🔐 Credentials
- **Username:** `admin`
- **Password:** `admin123`
