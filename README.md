# Professional Banking System (CLI)

A robust Command Line Interface (CLI) Banking System built in Java. 

## Features
* **User Authentication:** Secure registration and login workflow.
* **Account Management:** Open new bank accounts with UUIDs.
* **Financial Operations:** Deposit, Withdraw, and Transfer funds.
* **Transaction History:** View historical transaction records for accounts.
* **Data Persistence:** Automatically saves and loads states (Users, Accounts, Transactions) using Java Object Serialization.

## Architecture
Built using standard MVC-like layer separation:
* `model/`: Plain Old Java Objects (POJOs) representing Entities (`User`, `Account`, `Transaction`).
* `service/`: Contains the core business logic (`BankService`).
* `util/`: Helper utilities like `FileHandler`.
* `Main.java`: The interactive CLI application runner.

## Quick Start
1. Compile the Java files:
   ```bash
   javac Main.java model/*.java service/*.java util/*.java
   ```
2. Run the application:
   ```bash
   java Main
   ```
