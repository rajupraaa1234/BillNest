# BillNest 🏪 Billing & Inventory Management POS App

**BillNest** is a modern, lightweight, and powerful Android Point of Sale (POS), Billing, and Inventory Management application built using **100% Jetpack Compose**, **Kotlin Coroutines & Flow**, **Room Database**, and **Hilt DI**. 

Designed specifically for retail shopkeepers, general stores, supermarkets, grocery shops, and small businesses, BillNest simplifies daily sales billing, automatic price calculation for weighted/piece items, inventory stock tracking, and Bluetooth thermal printer receipt printing.

---

## 💡 Problems BillNest Solves

1. **Manual & Error-Prone Weight Calculations**: Eliminates manual math when selling loose weighted items (e.g., 50g, 200g, 0.5kg, 1.5kg). BillNest automatically calculates the exact item total based on unit price per Kg/Liter.
2. **Selling Out-of-Stock Items**: Prevents overselling by tracking real-time available stock (`DB Quantity - In-Cart Quantity`). Out-of-stock items automatically disable the "+ Add" button in the UI.
3. **Complex Thermal Printer Setup**: Provides built-in Bluetooth ESC/POS integration for 58mm thermal printers with full receipt preview before printing.
4. **Lack of Daily Business Visibility**: Gives shopkeepers instant real-time visibility into Today's Sales revenue, Today's Bill Count, Total Items in Stock, and Low Stock Alerts on the home dashboard.
5. **Accidental Data Loss**: Protects shopkeepers from accidental deletions by enforcing safety confirmation popups before deleting products, inventory items, bill history records, or clearing the active cart.

---

## ✨ Key Features

### 🛒 1. Smart Billing & Cart Management
- **Instant Product Search & Barcode Scanning**: Search products by name, category, or barcode.
- **Weighted & Piece Item Support**:
  - **Quick Weight Presets**: Single-tap preset chips for `50 g`, `100 g`, `200 g`, `250 g`, `500 g`, `1 kg`, `2 kg` (or `ml`/`Liters`).
  - **Custom Quantity Inputs**: Dedicated input fields in **Grams/ml** (e.g., `50`, `200`) or **Kg/Liters** (e.g., `0.05`, `0.2`, `1.5`) with dynamic total price calculation.
- **Live Stock Limit Checks**: Displays real-time remaining available stock on product cards. Disables cart additions if stock is depleted.
- **Customer & Payment Modes**: Record customer name, phone number, and payment mode (`CASH`, `UPI`, `CARD`).

### 🖨️ 2. Bluetooth Thermal Printer Integration
- **ESC/POS Command Support**: Native printing support for 58mm Bluetooth thermal receipt printers.
- **Pre-Print Receipt Preview**: Review items, subtotal, tax, discount, and grand total in a thermal paper receipt simulation before printing.
- **Explicit Item Quantities**: Clear quantity labels printed on receipts (e.g., `50g`, `200g`, `1 kg`, `2 Pcs`).
- **Safe Transaction Execution**: Deducts inventory stock from database and resets cart **only** when the printer is connected and printing succeeds.

### 📦 3. Inventory & Product Catalog
- **Piece-wise & Weight-wise Pricing**: Classify products by pricing type (`PIECE` vs `WEIGHT`).
- **Profitability Analysis**: View unit cost price, selling price, profit margin per unit, and percentage return on investment.
- **Product Details Bottom Sheet**: Quick access to product details, profitability breakdown, edit, and deletion actions.

### ⚠️ 4. Low Stock & Refill Alerts
- **Dynamic Threshold Alerts**: Automatically identifies products falling below minimum stock threshold (`≤ 5` units).
- **One-Tap Quick Refill**: Instant `+5` or `+10` stock refill shortcuts directly from the alerts screen.

### 📊 5. Real-Time Home Dashboard
- **Dynamic Greeting**: Time-aware greeting banner (`Good Morning`, `Good Afternoon`, `Good Evening`, `Good Night`) based on local device time.
- **Live Business Tiles**: Real-time metrics for:
  - 💵 **Today's Sales**: Revenue generated today.
  - 🧾 **Bills**: Count of bills generated today.
  - 📦 **Items in Stock**: Total inventory stock count.
  - ⚠️ **Low Stock**: Items requiring immediate refill.

### 📜 6. Bill History & Sales Records
- **Historical Sales Log**: Filter and view past sales bills.
- **Re-print Receipts**: Single-tap receipt re-printing for previous transactions.
- **Delete Protection**: Confirmation popup before deleting historical bill records.

### 🛡️ 7. Safety Confirmation Popups
- Protection against accidental clicks: Confirmation popups for deleting products, inventory items, bill history records, single cart items, or clearing the cart.

---

## 🛠️ Tech Stack & Architecture

- **Language**: Kotlin 100%
- **UI Framework**: Jetpack Compose (Material 3)
- **Architecture**: MVVM (Model-View-ViewModel) + Clean Architecture Principles
- **Asynchronous Flow**: Kotlin Coroutines & `StateFlow` / `SharedFlow`
- **Database**: Room Persistence Library (SQLite with Flow integration)
- **Dependency Injection**: Hilt (Dagger)
- **Navigation**: Jetpack Compose Navigation (`NavHost`)
- **Hardware Protocol**: Android Bluetooth API with ESC/POS Byte Commands

---

## 📂 Project Structure

```
BillNest/
├── app/                  # Main Android Application module
├── compose-sdk/          # Reusable Compose UI components & design system
├── core/
│   └── data/             # Room DB Entities, DAOs, Repositories, Bluetooth Printer Manager
├── features/
│   ├── home/ui/          # Home Dashboard, Billing Screen, Product List, Inventory, Bill History
│   ├── onboarding/ui/    # Onboarding screens
│   └── shopsetup/ui/     # Shop Preferences & Setup Screen
└── navigation/           # AppNavHost & Navigation Route definitions
```

---

## 🚀 Getting Started

### Prerequisites
- **Android Studio**: Ladybug (2024.2.1) or newer
- **JDK**: Java 17
- **Android SDK**: API Level 24 (Android 7.0) or higher
- **Hardware**: Bluetooth-enabled Android device (for thermal printer testing)

### Installation
1. **Clone the repository**:
   ```bash
   git clone https://github.com/your-username/BillNest.git
   cd BillNest
   ```
2. **Open in Android Studio**:
   Open Android Studio -> `File` -> `Open` -> Select the `BillNest` project folder.

3. **Build the Project**:
   ```bash
   ./gradlew assembleDebug
   ```

4. **Run on Device / Emulator**:
   Select your connected Android device or AVD emulator and click **Run** (`Shift + F10`).

---

## 📄 License
This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
