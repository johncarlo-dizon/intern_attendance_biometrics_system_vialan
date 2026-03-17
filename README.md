# Intern Attendance System

A Java Swing desktop application for managing intern records and attendance tracking.

## ✅ What this project includes

- **User authentication:** login with role-based access
- **Intern management:** add/edit/delete intern profiles
- **Attendance tracking:** import and view attendance logs
- **Attendance reports:** compute attendance summaries
- **Role-based permissions:** enable/disable actions based on user role
- **PostgreSQL database backend** (via JDBC)

## 🏗️ Project Structure

- `src/` — Java source code
  - `frame/` — main windows, login, session management
  - `form/` — UI panels shown inside the main window
  - `database/` — DAO classes + database connection manager
  - `model/` — domain model objects (User, Intern, Attendance)
  - `config/` — configuration reader (reads `config/intern.properties`)

- `config/intern.properties` — database connection settings

- `attendance/` — example exported attendance files (CSV/TXT)

## ⚙️ Setup & Run

### 1) Install Java & PostgreSQL

- Java 8+ (or OpenJDK)
- PostgreSQL


### 2) Configure the database

1. Create a PostgreSQL database named `intern_management_db` (or update the URL in `config/intern.properties`).
2. Ensure the `users`, `roles`, `role_permissions`, `intern_info`, `intern_attendance`, and `activity_logs` tables exist, along with expected columns.

> Note: The SQL schema is not included in this repository. If you have a schema file, apply it to the database.


### 3) Update database credentials

Edit `config/intern.properties`:

```properties
# PostgreSQL connection (used by AppConfig)
db.url=jdbc:postgresql://localhost:5432/intern_management_db
db.user=postgres
db.password=postgres
```


### 4) Build & Run (NetBeans / Ant)

This project appears to use **NetBeans** with an Ant build script.

From the project root, you can run:

```powershell
ant clean jar
```

Then run the generated JAR (likely in `build/`):

```powershell
java -jar build/YourAppName.jar
```

(Replace `YourAppName.jar` with the actual JAR produced by the build.)


### 5) Run via NetBeans

1. Open the project in NetBeans.
2. Ensure Project Properties → Libraries includes the PostgreSQL JDBC driver.
3. Run the project.


## 🧭 How to Use (Quick Start)

1. **Login**
   - Enter username/password and click **Login**.
   - If the account is inactive or credentials are invalid, an error message will appear.

2. **Intern Management**
   - Use the sidebar to open **Intern Management**.
   - Add, edit, delete interns (based on role permissions).

3. **Attendance**
   - Use **Attendance** to view or import logs.

4. **Compute Attendance**
   - Run attendance summaries and reports.


## 🧩 Notes (For Developers)

- `Main.java` decides whether to show the login screen or the main dashboard based on `SessionManager.getUserId()`.
- `AppConfig` reads DB config from `config/intern.properties`.
- `DatabaseConnection` is a singleton used by DAO classes.

 