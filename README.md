# ServeEase

ServeEase is a full-stack home-services marketplace web application (inspired by Urban Company) built with **Java 24**, **Jakarta Servlet 6.1 / JSP / JSTL**, **MySQL 8.0**, and **Apache Tomcat 11**. It supports three role-isolated workspaces: **Customer**, **Professional (Partner)**, and **Admin**.

---

## Features

### Customer Portal
- Browse and search active services by category, price, duration, and customer rating (`/`, `/services`, `/service-details`)
- Register and log in securely with BCrypt password hashing (`/register`, `/login`)
- Manage multiple saved addresses with add, edit, delete, and default-address selection (`/addresses`)
- Book services by selecting a saved address, future date/time, and an available, conflict-free verified professional (`/book-service`)
- Track booking status, reschedule or cancel pending bookings, rebook past services, and rate & review completed services (`/my-bookings`)
- Manage profile details and password (`/profile`)

### Professional (Partner) Portal
- Dedicated Partner navbar and role-isolated workspace (`/professional-dashboard`, `/profile`)
- Self-registration with city, experience, bio, and offered services (`/professional-register`)
- Toggle booking availability (`Available` / `Unavailable`) once verified by an admin
- Accept or decline pending booking requests, view customer contact & notes on accepted jobs, mark jobs completed (recording cash payment), and track total earnings

### Admin Control Center
- Dedicated Admin navbar and role-isolated workspace (`/admin-dashboard`)
- Platform KPIs (customers, verified/pending professionals, active services, completed bookings & revenue)
- Approve or reject pending professionals and activate/deactivate user accounts
- Create and toggle service categories and services
- Monitor platform bookings and partner enquiries

---

## Tech Stack

- **Backend:** Java 24, Jakarta Servlet API 6.1, Jakarta JSTL 3.0, JDBC
- **Database:** MySQL 8.0+ (`mysql-connector-j` 8.4.0)
- **Security:** `jBCrypt` 0.4, role-based request filtering (`RoleAccessFilter`)
- **Frontend:** JSP, JSPF fragments, HTML5, CSS3, Vanilla JavaScript
- **Build & Runtime:** Maven (`war` packaging), Apache Tomcat 11

---

## Prerequisites

1. **Java JDK 24** (or matching `maven.compiler.release` in `pom.xml`)
2. **MySQL Server 8.0+**
3. **Apache Tomcat 11** (Jakarta EE 10 / Servlet 6.1 compatible)
4. **Apache Maven 3.9+** (or Eclipse IDE with Maven/WTP & Tomcat 11 configured)

---

## Step-by-Step Local Setup

### 1. Clone the Repository
```bash
git clone https://github.com/RushikeshMahadik108/ServeEase.git
cd ServeEase
```

### 2. Set Up the MySQL Database
Run the complete schema and seed script located at `database/schema.sql`:

```bash
mysql -u root -p < database/schema.sql
```

This creates `serveease_db`, all 10 tables (`users`, `service_categories`, `services`, `customer_addresses`, `professional_profiles`, `professional_services`, `bookings`, `payments`, `reviews`, `professional_enquiries`), and sample categories, services, and demo accounts.

> **Note:** If you already ran an older base schema and only need the `reviews` table and extra categories/services, run `src/main/resources/db/schema_updates.sql` instead.

### 3. Configure Database Credentials (No Hardcoded Secrets)
`DBConnection.java` reads credentials from environment variables, JVM properties, `db.properties`, or `.env` (in that order). Choose **one** of the following options:

**Option A — Classpath `db.properties` (Recommended for Eclipse + Tomcat):**
1. Copy `src/main/resources/db.properties.example` to `src/main/resources/db.properties`:
   ```bash
   cp src/main/resources/db.properties.example src/main/resources/db.properties
   ```
2. Edit `src/main/resources/db.properties` with your MySQL credentials:
   ```properties
   db.url=jdbc:mysql://localhost:3306/serveease_db
   db.user=root
   db.password=your_mysql_password_here
   ```

**Option B — Environment Variables / `.env`:**
1. Copy `.env.example` to `.env` (or set these in your OS / Tomcat Run Configuration environment variables):
   ```env
   SERVEEASE_DB_URL=jdbc:mysql://localhost:3306/serveease_db
   SERVEEASE_DB_USER=root
   SERVEEASE_DB_PASSWORD=your_mysql_password_here
   ```

*(Both `.env` and `src/main/resources/db.properties` are listed in `.gitignore` and will never be committed.)*

### 4. Build & Run Locally

**Using Eclipse IDE (Dynamic Web + Maven Project):**
1. `File` -> `Import...` -> `Maven` -> `Existing Maven Projects` -> select the `serveease` folder.
2. Ensure **Apache Tomcat v11.0** is configured under `Window` -> `Preferences` -> `Server` -> `Runtime Environments`.
3. Right-click the project -> `Run As` -> `Run on Server` -> select Tomcat 11.
4. Open `http://localhost:8080/ServeEase/` (or `http://localhost:8080/` depending on your Tomcat context root).

**Using Maven CLI + Tomcat 11:**
```bash
mvn clean package
```
Copy `target/ServeEase.war` into `<TOMCAT_HOME>/webapps/`, start Tomcat (`bin/startup.bat` or `bin/startup.sh`), and visit `http://localhost:8080/ServeEase/`.

---

## Demo Accounts (Seeded by `database/schema.sql`)

All seeded demo accounts use password **`Test@12345`**:

| Role | Email | Workspace |
| --- | --- | --- |
| **Admin** | `admin@serveease.com` | `/admin-dashboard` |
| **Professional** | `amit.pro@serveease.com` | `/professional-dashboard` |
| **Professional** | `suresh.pro@serveease.com` | `/professional-dashboard` |
| **Customer** | `rahul@gmail.com` | `/services`, `/my-bookings` |
| **Customer** | `priya@gmail.com` | `/services`, `/my-bookings` |

---

## Project Structure

```text
serveease/
├── .env.example                 # Sample environment variables
├── .gitignore                   # Ignores secrets, build artifacts, and IDE files
├── README.md                    # Setup and usage guide
├── pom.xml                      # Maven configuration (Servlet 6.1, MySQL, jBCrypt, JSTL)
├── database/
│   └── schema.sql               # Full MySQL schema + sample seed data
└── src/
    ├── main/
    │   ├── java/com/serveease/
    │   │   ├── config/          # DBConnection (env / properties loader)
    │   │   ├── controller/      # Servlets for Auth, Customer, Professional, Admin
    │   │   ├── dao/             # JDBC Data Access Objects
    │   │   ├── filter/          # RoleAccessFilter for role-based isolation
    │   │   ├── model/           # Domain models
    │   │   └── util/            # PasswordUtil (BCrypt)
    │   ├── resources/
    │   │   ├── db.properties.example
    │   │   └── db/schema_updates.sql
    │   └── webapp/
    │       ├── assets/          # Shared CSS and JS
    │       ├── index.jsp        # Customer/visitor landing page
    │       └── WEB-INF/views/   # Role-separated JSP views & navbar fragments
    └── test/java/com/serveease/ # DB, PasswordUtil, and DAO test utilities
```
