# Team X - Home Goods E-Commerce Platform (Lebanon 🇱🇧)

Team X is a full-stack e-commerce web application specializing in home goods, furniture, and interior decoration. It features a unique, retro-inspired "Web Desktop" (OS-style) user interface, a fully functional shopping cart, WhatsApp order integration, and a secure administrator back-office for product and stock management.

Developed with **Spring Boot 3**, **Thymeleaf**, and **Spring Security**.

## 🌟 Key Features

### 🛍️ Client Experience

* **Interactive Desktop Interface:** A unique browsing experience designed like a classic computer operating system, where categories act as folders and products open in windows.
* **Multilingual UI:** Support for both English and Arabic (RTL support complete).
* **Localized Currency & Contact:** Prices in Lebanese Pounds (LBP) and direct WhatsApp ordering support formatting the cart into a direct message (+961 76400586).
* **Home & Living Catalog:** Specialized categories for Furniture, Tableware, and Decoration.
* **Responsive Design:** Premium UI with custom Vanilla CSS for all screen sizes.

### 🛡️ Administrator Back-Office

* **Secure Access:** Only authenticated users with the `ADMIN` role can access `/admin`.
* **Product Catalog Management:** Full Create, Read, Update, Delete (CRUD) operations for products and variants.
* **Photo Uploads:** Easily upload product images via URL, Drag & Drop from PC, or Camera capture.
* **Granular Stock Control:** Manage specific stock quantities for different variants quickly from the product edit screen.

---

## 🚀 Technologies Used

* **Backend:** Spring Boot 3, Spring MVC, Spring Data JPA, Spring Security
* **Frontend:** Thymeleaf Templates, Vanilla CSS, Vanilla JavaScript
* **Database:** H2 Database (in-memory, preloaded with sample data for demonstration)
* **Build Tool:** Maven

---

## ⚙️ Getting Started

### Prerequisites

* Java 17 or higher
* An IDE (Eclipse, IntelliJ IDEA, or VS Code with Java Extension Pack)

### Running the Application Locally

1. Open the project folder in your IDE.
2. Locate the main application class:
   `src/main/java/com/boutique/vetements/BoutiqueApplication.java` *(Note: Package paths may still reflect the legacy codebase during the transition phase)*
3. Click **Run** in your IDE to start the embedded Tomcat server.
4. The application will be live at: **[http://localhost:8080](http://localhost:8080)**

---

## 🔐 Demonstration Credentials

To test the admin features, use the pre-configured administrator account. The application uses BCrypt password hashing.

**Admin Login:**

* **Email:** `admin@teamx.com`
* **Password:** `password`

You can access the login page via the navigation bar or directly at: [http://localhost:8080/connexion](http://localhost:8080/connexion)

---

## 📂 Project Structure

* `src/main/java/.../controller`: Web endpoints for public pages, cart, auth, and admin features.
* `src/main/java/.../model`: JPA Entities (Product, Category, User, Order, etc.).
* `src/main/java/.../repository`: Spring Data JPA interfaces for database operations.
* `src/main/java/.../service`: Business logic for the application.
* `src/main/java/.../config`: Spring Security and MVC configurations.
* `src/main/resources/templates`: HTML views powered by Thymeleaf (incorporating the Desktop UI).
* `src/main/resources/static`: Static assets (CSS, JS, Uploaded images).
* `src/main/resources/schema.sql & data.sql`: Database schema initialization and demo data insertion on startup.
