# SmartBank – Concurrent Banking Transaction System

SmartBank is a Java Swing desktop banking application backed by MySQL through JDBC. It provides separate customer and administrator workflows and demonstrates object-oriented programming, MVC-based layered architecture, database transactions, and concurrency-aware account updates.

> \*\*Academic project:\*\* This application is for learning and demonstration. It is not a production banking platform.

## Features

### Customer

* Customer registration and login
* Account request and account overview
* Balance inquiry
* Deposits, withdrawals, and transfers
* Transaction history

### Administrator

* Customer and account directory
* Account activation and deactivation
* Transaction and failed-attempt monitoring
* Transaction summaries, date-range queries, and audit information

## Technology Stack

* Java 24
* Java Swing
* MySQL
* JDBC / MySQL Connector/J
* Maven
* JUnit 5

## Architecture

The application uses an MVC-based layered architecture with separate UI, controller, service, DAO, model, and database-connection responsibilities.

|Layer|Package|Responsibility|
|-|-|-|
|Presentation|`ui`|Swing login, registration, customer and admin screens|
|Controller|`controller`|Coordinates UI actions, sessions, role and account-access checks|
|Business logic|`service`|Authentication, account management, transaction processing and monitoring|
|Data access|`dao`|SQL queries and mapping database rows to model objects|
|Domain model|`model`|User, Customer, Account and BankTransaction objects|
|Connectivity|`database`|Centralized JDBC connection configuration|

## OOP and Software Construction Concepts

* **Encapsulation:** private fields and accessors in model classes such as `User`, `Customer`, `Account`, and `BankTransaction`.
* **Inheritance:** `CustomerDashboard` and `AdminDashboard` extend `BaseDashboard`.
* **Abstraction:** `BaseDashboard` is abstract and defines the dashboard content contract.
* **Polymorphism:** each dashboard provides its own implementation of `buildContent()`.
* **DAO pattern:** database access is separated into `UserDAO`, `CustomerDAO`, `AccountDAO`, and `TransactionDAO`.
* **Service Layer:** banking rules and use cases are organized in service classes.
* **Exception handling and validation:** invalid inputs, unauthorized operations, and database failures are handled across service/controller/UI boundaries.
* **JDBC prepared statements:** parameterized SQL is used for database operations.
* **Database transactions and rollback:** related writes are committed together or rolled back on failure.
* **Concurrency control:** transaction processing locks account rows with `SELECT ... FOR UPDATE` inside database transactions.
* **Password hashing:** authentication uses PBKDF2-HMAC-SHA256 password hashing with a salt.
* **Audit and failure logging:** successful transaction activity and rejected attempts are recorded separately.

## Prerequisites

* JDK 24
* Maven (configured on PATH)
* MySQL Server and MySQL Workbench (or another MySQL client)

## Database Setup

1. Create the database and tables by executing `database/01\_schema.sql`.
2. Execute the remaining SQL scripts in order, following their filenames. The two `03\_...` scripts are separate setup tasks: execute the constraints script and the optional admin seed script after the schema.
3. Before running `database/02\_app\_user\_template.sql`, replace `CHANGE\_ME\_WITH\_A\_STRONG\_UNIQUE\_PASSWORD` with a strong password chosen locally.
4. Configure the connection variables in your local environment:

```text
SMARTBANK\_DB\_URL=jdbc:mysql://localhost:3306/smartbank\_db?useSSL=false\&allowPublicKeyRetrieval=true\&serverTimezone=UTC
SMARTBANK\_DB\_USER=smartbank\_app
SMARTBANK\_DB\_PASSWORD=your\_local\_password
```

`DBConnection` also accepts the equivalent Java system properties: `smartbank.db.url`, `smartbank.db.user`, and `smartbank.db.password`. The database password is intentionally not included in this repository.

### Optional administrator setup

The optional `database/03\_demo\_admin.sql` script contains a hash placeholder, not a working default password. Generate a hash using `com.smartbank.GenerateAdminHash` from a terminal, paste the generated hash in place of `REPLACE\_WITH\_GENERATED\_PBKDF2\_HASH`, and then execute the script. Do not publish the password you choose.

## Build and Run

From the directory containing `pom.xml`:

```bash
mvn clean package
mvn exec:java
```

On Windows, `run-smartbank.bat` can launch the project after `SMARTBANK\_DB\_PASSWORD` has been set in the environment.

## Tests

JUnit 5 tests are located under `src/test/java`. The service tests cover registration/login validation and registration rollback. Four concurrency test classes cover concurrent deposits, withdrawals, transfers, and insufficient-funds scenarios. These concurrency tests are opt-in and require the `smartbank.runStressTests=true` system property plus dedicated test accounts.

Run the normal test suite with:

```bash
mvn test
```

Run the opt-in concurrency tests only after configuring dedicated test accounts and reviewing `StressSupport.java`:

```bash
mvn -Dsmartbank.runStressTests=true test
```

Do not run stress tests against accounts containing real or important data. The concurrency tests are present in the repository; their presence alone does not mean they have passed in every environment.

## Project Structure

```text
SmartBank/
├── database/
├── src/
│   ├── main/java/com/smartbank/
│   │   ├── controller/
│   │   ├── dao/
│   │   ├── database/
│   │   ├── model/
│   │   ├── service/
│   │   ├── ui/
│   │   └── SmartBank.java
│   └── test/java/com/smartbank/
│       ├── concurrency/
│       └── service/
├── .env.example
├── .gitignore
├── pom.xml
└── run-smartbank.bat
```

## Author

**Najam UL Sehar Mashori**

Software Engineering Student

## License

No open-source license has been selected. All rights remain with the author unless a license is added.

## GitHub Workflow Practice



This section was added in the lab13-practice branch

to demonstrate branch-based development, commits,

and pull request workflow using GitHub Desktop.

