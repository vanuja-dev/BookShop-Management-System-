# 📚 Bookshop Management System

A Java-based desktop application designed to simplify and manage daily bookshop operations efficiently. The system provides user authentication, role-based access, book and inventory management, sales processing, customer and supplier management, and PDF report generation.

## 🚀 Features

- **User Registration & Login** – Secure user registration and authentication.
- **Admin and Staff Roles** – Role-based access for administrators and staff members.
- **Book Management** – Add, edit, delete, and manage book records.
- **Category Management** – Organize books into different categories.
- **Customer Management** – Maintain customer information.
- **Supplier Management** – Manage supplier details.
- **Sales and Billing** – Process sales and generate bills.
- **Stock Management** – Monitor and manage book inventory.
- **Sales History** – View previous sales transactions.
- **PDF Invoice Generation** – Generate PDF invoices for sales.
- **PDF Reports** – Generate reports in PDF format.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Core programming language |
| Java Swing | Graphical User Interface |
| Microsoft SQL Server | Database management |
| JDBC | Database connectivity |
| FlatLaf | Modern UI appearance |
| Java PDF Libraries | PDF invoice and report generation |

## 📂 Project Structure

```text
BookshopManagementProject/
│
├── src/
│   └── bookshop/
│       ├── dao/
│       ├── model/
│       ├── service/
│       ├── ui/
│       ├── util/
│       ├── Main.java
│       └── TestConnection.java
│
├── lib/
│   ├── flatlaf-3.7.2.jar
│   └── mssql-jdbc-13.4.0.jre11.jar
│
├── .gitignore
└── README.md
```

## ⚙️ Prerequisites

Before running the application, make sure you have installed:

- Java Development Kit (JDK)
- Microsoft SQL Server
- SQL Server Management Studio (SSMS)
- Java IDE (Visual Studio Code / NetBeans)
- Required project libraries

## 💻 Installation and Setup

### 1. Clone the Repository

```bash
git clone https://github.com/vanuja-dev/BookShop-Management-System-.git
```

### 2. Open the Project

Open the cloned project folder using your preferred Java IDE.

### 3. Configure the Database

- Open Microsoft SQL Server.
- Create a database named `BookshopDB`.
- Create the required database tables.
- Configure your local database connection settings.

### 4. Configure Database Credentials

Create a local `database.properties` file in the appropriate classpath location and configure your database connection:

```properties
db.url=jdbc:sqlserver://localhost:1433;databaseName=BookshopDB;encrypt=true;trustServerCertificate=true;
db.username=YOUR_USERNAME
db.password=YOUR_PASSWORD
```

**Note:** Replace the sample values with your own database credentials. Do not upload database credentials to GitHub.

### 5. Run the Application

Run the `Main.java` file to start the Bookshop Management System.

## 🔐 Security

- Database credentials are stored locally and excluded from version control.
- The project uses role-based access for Admin and Staff users.
- Sensitive configuration files should not be uploaded to the public repository.

## 🎯 Project Objectives

- Simplify bookshop management activities.
- Reduce manual record-keeping.
- Improve sales and inventory management.
- Maintain organized customer and supplier records.
- Generate invoices and reports efficiently.

## 👨‍💻 Developer

**Vanuja Badullage**

- GitHub: [@vanuja-dev](https://github.com/vanuja-dev)

## 📄 License

This project is developed for educational purposes.