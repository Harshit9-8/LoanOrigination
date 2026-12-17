# Mini Loan Origination Application (Core Java 17 + JDBC + MySQL)

A pure **Core Java 17**, **JDBC**, and **MySQL** menu-driven **console application** implementing an end-to-end Mini Loan Origination workflow with role-based login authentication, EMI/FOIR eligibility rules, transactional integrity, Application Form generation, six parameterised SQL reports, and scheduled background utilities (`ScheduledExecutorService`).

> **Zero Advanced Java:** No Spring, Servlets, JSP, JPA, Hibernate, or web frameworks are used. Only Java SE 17 standard libraries and the official MySQL JDBC Driver (`mysql-connector-j`).

---

## Tech Stack
- **Language:** Java 17+ (Core Java SE)
- **Database Access:** JDBC (`java.sql.*`, `PreparedStatement`, explicit `Connection` transactions)
- **Database:** MySQL 8.0+
- **UI:** Menu-driven Console Application (`Scanner` + formatted ASCII tables)
- **Concurrency:** `java.util.concurrent.ScheduledExecutorService`
- **Security:** Salted SHA-256 password hashing (`java.security.MessageDigest`) + Role-Based Access Control (RBAC)

---

## Project Structure
```
mini-loan-origination/
├── pom.xml                          # Maven build (Java 17 + mysql-connector-j only)
├── run.ps1 / run.bat                # One-command Windows build & run scripts
├── config/
│   └── application.properties       # DB credentials, business date, product rules, schedules
├── sql/
│   ├── schema.sql                   # Full MySQL DDL (8 tables + constraints + indexes)
│   └── reports.sql                  # All 6 parameterised SQL reports
├── docs/
│   ├── Design_Document.md           # Architecture, workflow, formulas, transactions, auth
│   ├── ER_Diagram.md                # Entity-Relationship diagram & constraints
│   └── Test_Case_Document.md        # All 12+ verification scenarios
└── src/main/java/com/newgen/lending/
    ├── Main.java
    ├── config/                      # AppConfig, DatabaseManager
    ├── exception/                   # Custom Lending/Validation/State/Auth exceptions
    ├── model/                       # POJOs & Enums
    ├── dao/                         # Pure JDBC PreparedStatement DAOs
    ├── service/                     # Business logic, transactions, utilities
    ├── util/                        # CurrencyFormatter, DateTimeUtil, CsvExporter, AppFormGenerator, Scheduler
    └── console/                     # ConsoleHelper, ConsoleApp
```

---

## Setup & Run Instructions (Windows PowerShell / Command Prompt)

### Step 1: Prerequisites
- **JDK 17 or above** (`java -version`)
- **Apache Maven 3.8+** (`mvn -version`)
- **MySQL Server 8.0+** running locally

### Step 2: Initialize MySQL Database
Run `sql/schema.sql` in MySQL Workbench or MySQL CLI:
```powershell
mysql -u root -p < sql/schema.sql
```

### Step 3: Configure Database Credentials
Open `config/application.properties` and update your MySQL username/password if needed:
```properties
db.url=jdbc:mysql://localhost:3306/loan_origination_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
db.username=root
db.password=root
```

### Step 4: Build and Run
Using PowerShell:
```powershell
.\run.ps1
```
Or manually with Maven:
```powershell
mvn clean package
java -jar target/mini-loan-origination.jar
```

---

## Default Login Accounts
The application automatically seeds 5 role-based accounts on first startup if the `users` table is empty:

| Username | Password | Role | User Code | Permissions |
|---|---|---|---|---|
| `admin` | `admin123` | `ADMIN` | `ADM001` | Full access (all stages, config, business date, user management, rollback demo) |
| `officer` | `officer123` | `OFFICER` | `OFF001` | Create/search customers, create/edit/submit DRAFT applications, view reports |
| `reviewer` | `reviewer123` | `REVIEWER` | `REV001` | Review `UNDER_REVIEW` applications (Approve -> `CREDIT_APPROVAL` or Reject) |
| `approver` | `approver123` | `CREDIT_APPROVER` | `CRD001` | Perform Credit Approval (-> `APPROVED` + generates Application Form, or Reject) |
| `disburser` | `disburser123` | `DISBURSER` | `DIS001` | Disburse `APPROVED` applications (-> `DISBURSED` -> `CORE_BANKING_PUSH`) |

---

## Workflow Lifecycle
```
DRAFT
  ├── (Eligible on Submit) ──► UNDER_REVIEW
  │                              ├── (Reviewer Rejects) ──► REJECTED [Terminal]
  │                              └── (Reviewer Approves) ──► CREDIT_APPROVAL
  │                                                            ├── (Approver Rejects) ──► REJECTED [Terminal]
  │                                                            └── (Approver Approves + App Form Generated) ──► APPROVED
  │                                                                                                               └── (Disburse) ──► DISBURSED ──► CORE_BANKING_PUSH ──► [CoreDataPush Utility] ──► EXIT [Terminal]
  └── (Ineligible on Submit) ──► REJECTED [Terminal]
```
