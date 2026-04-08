import model.Account;
import model.Transaction;
import model.User;
import service.BankService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final BankService bankService = new BankService();
    private static final Scanner scanner = new Scanner(System.in);
    private static User loggedInUser = null;

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("   Welcome to the Professional Bank");
        System.out.println("=========================================");

        boolean running = true;
        while (running) {
            try {
                if (loggedInUser == null) {
                    running = showMainMenu();
                } else {
                    showUserMenu();
                }
            } catch (Exception e) {
                System.out.println("\n[ERROR] " + e.getMessage());
                scanner.nextLine(); // Clear buffer
            }
        }
        System.out.println("Thank you for using our services. Goodbye!");
        scanner.close();
    }

    private static boolean showMainMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Exit");
        System.out.print("Choose an option: ");

        int choice = getIntInput();

        switch (choice) {
            case 1:
                login();
                break;
            case 2:
                register();
                break;
            case 3:
                return false;
            default:
                System.out.println("Invalid option. Please try again.");
        }
        return true;
    }

    private static void login() {
        System.out.print("Enter User ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        User user = bankService.loginUser(id, password);
        if (user != null) {
            loggedInUser = user;
            System.out.println("Login successful. Welcome, " + user.getName() + "!");
        } else {
            System.out.println("Invalid credentials.");
        }
    }

    private static void register() {
        System.out.print("Enter full name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter a strong password: ");
        String password = scanner.nextLine();

        User newUser = bankService.registerUser(name, password);
        System.out.println("\nRegistration successful!");
        System.out.println("IMPORTANT: Your User ID is [" + newUser.getId() + "]. Please keep it safe.");
    }

    private static void showUserMenu() {
        System.out.println("\n--- Dashboard (" + loggedInUser.getName() + ") ---");
        System.out.println("1. View Accounts");
        System.out.println("2. Open New Account");
        System.out.println("3. Deposit");
        System.out.println("4. Withdraw");
        System.out.println("5. Transfer Funds");
        System.out.println("6. Transaction History");
        System.out.println("7. Logout");
        System.out.print("Choose an option: ");

        int choice = getIntInput();

        switch (choice) {
            case 1: viewAccounts(); break;
            case 2: openAccount(); break;
            case 3: performDeposit(); break;
            case 4: performWithdrawal(); break;
            case 5: performTransfer(); break;
            case 6: viewHistory(); break;
            case 7:
                loggedInUser = null;
                System.out.println("Logged out successfully.");
                break;
            default:
                System.out.println("Invalid option.");
        }
    }

    private static void viewAccounts() {
        List<Account> accounts = bankService.getUserAccounts(loggedInUser.getId());
        if (accounts.isEmpty()) {
            System.out.println("You don't have any accounts yet.");
            return;
        }
        System.out.println("\nYour Accounts:");
        for (Account acc : accounts) {
            System.out.println(acc);
        }
    }

    private static void openAccount() {
        Account acc = bankService.createAccount(loggedInUser.getId());
        System.out.println("Account created successfully. Account Number: " + acc.getAccountNumber());
    }

    private static void performDeposit() {
        System.out.print("Enter Account Number: ");
        String accNum = scanner.nextLine().trim();
        System.out.print("Enter deposit amount ($): ");
        BigDecimal amount = getBigDecimalInput();
        
        verifyAccountOwnership(accNum);
        bankService.deposit(accNum, amount);
        System.out.println("Deposit successful. Current Balance: $" + bankService.getAccount(accNum).getBalance());
    }

    private static void performWithdrawal() {
        System.out.print("Enter Account Number: ");
        String accNum = scanner.nextLine().trim();
        System.out.print("Enter withdrawal amount ($): ");
        BigDecimal amount = getBigDecimalInput();

        verifyAccountOwnership(accNum);
        bankService.withdraw(accNum, amount);
        System.out.println("Withdrawal successful. Current Balance: $" + bankService.getAccount(accNum).getBalance());
    }

    private static void performTransfer() {
        System.out.print("Enter Your Account Number (Source): ");
        String sourceAcc = scanner.nextLine().trim();
        System.out.print("Enter Destination Account Number: ");
        String destAcc = scanner.nextLine().trim();
        System.out.print("Enter transfer amount ($): ");
        BigDecimal amount = getBigDecimalInput();

        verifyAccountOwnership(sourceAcc);
        bankService.transfer(sourceAcc, destAcc, amount);
        System.out.println("Transfer successful.");
    }

    private static void viewHistory() {
        System.out.print("Enter Account Number: ");
        String accNum = scanner.nextLine().trim();
        verifyAccountOwnership(accNum);

        List<Transaction> history = bankService.getTransactionHistory(accNum);
        if (history.isEmpty()) {
            System.out.println("No transactions found for this account.");
            return;
        }
        
        System.out.println("\nTransaction History:");
        history.forEach(System.out::println);
    }

    private static void verifyAccountOwnership(String accountNumber) {
        Account acc = bankService.getAccount(accountNumber);
        if (acc == null || !acc.getUserId().equals(loggedInUser.getId())) {
            throw new IllegalArgumentException("Invalid account number or permission denied.");
        }
    }

    private static int getIntInput() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static BigDecimal getBigDecimalInput() {
        try {
            return new BigDecimal(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid amount format. Please enter a valid number.");
        }
    }
}
