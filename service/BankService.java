package service;

import model.Account;
import model.Transaction;
import model.User;
import util.FileHandler;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

public class BankService {
    private static final String DATA_FILE = "bank_data.dat";

    private Map<String, User> users; // Key: User ID
    private Map<String, Account> accounts; // Key: Account Number
    private List<Transaction> transactions;

    public BankService() {
        loadData();
    }

    @SuppressWarnings("unchecked")
    private void loadData() {
        Object data = FileHandler.loadObject(DATA_FILE);
        if (data instanceof BankData) {
            BankData bankData = (BankData) data;
            this.users = bankData.users;
            this.accounts = bankData.accounts;
            this.transactions = bankData.transactions;
        } else {
            this.users = new HashMap<>();
            this.accounts = new HashMap<>();
            this.transactions = new ArrayList<>();
        }
    }

    private void saveData() {
        BankData data = new BankData(users, accounts, transactions);
        FileHandler.saveObject(data, DATA_FILE);
    }

    // --- User Operations ---

    public User registerUser(String name, String password) {
        if (name == null || name.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Name and password cannot be empty");
        }
        User newUser = new User(name, password);
        users.put(newUser.getId(), newUser);
        saveData();
        return newUser;
    }

    public User loginUser(String id, String password) {
        User user = users.get(id);
        if (user != null && user.verifyPassword(password)) {
            return user;
        }
        return null;
    }

    // --- Account Operations ---

    public Account createAccount(String userId) {
        if (!users.containsKey(userId)) {
            throw new IllegalArgumentException("User not found");
        }
        Account newAccount = new Account(userId);
        accounts.put(newAccount.getAccountNumber(), newAccount);
        saveData();
        return newAccount;
    }

    public List<Account> getUserAccounts(String userId) {
        return accounts.values().stream()
            .filter(a -> a.getUserId().equals(userId))
            .collect(Collectors.toList());
    }

    public Account getAccount(String accountNumber) {
        return accounts.get(accountNumber);
    }

    // --- Transaction Operations ---

    public void deposit(String accountNumber, BigDecimal amount) {
        Account account = getAccount(accountNumber);
        if (account == null) throw new IllegalArgumentException("Account not found");

        account.deposit(amount);
        transactions.add(new Transaction(accountNumber, amount, Transaction.TransactionType.DEPOSIT, "Deposit at branch"));
        saveData();
    }

    public void withdraw(String accountNumber, BigDecimal amount) {
        Account account = getAccount(accountNumber);
        if (account == null) throw new IllegalArgumentException("Account not found");

        account.withdraw(amount);
        transactions.add(new Transaction(accountNumber, amount, Transaction.TransactionType.WITHDRAWAL, "Cash withdrawal"));
        saveData();
    }

    public void transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount) {
        if (fromAccountNumber.equals(toAccountNumber)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        Account fromAccount = getAccount(fromAccountNumber);
        Account toAccount = getAccount(toAccountNumber);

        if (fromAccount == null) throw new IllegalArgumentException("Source account not found");
        if (toAccount == null) throw new IllegalArgumentException("Destination account not found");

        // Atomic-like operation via lock or synchronized sequence in a real app
        fromAccount.withdraw(amount);
        toAccount.deposit(amount);

        transactions.add(new Transaction(fromAccountNumber, amount, Transaction.TransactionType.TRANSFER_OUT, "Transfer to " + toAccountNumber));
        transactions.add(new Transaction(toAccountNumber, amount, Transaction.TransactionType.TRANSFER_IN, "Transfer from " + fromAccountNumber));
        
        saveData();
    }

    public List<Transaction> getTransactionHistory(String accountNumber) {
        return transactions.stream()
            .filter(t -> t.getAccountId().equals(accountNumber))
            .sorted(Comparator.comparing(Transaction::getTimestamp).reversed())
            .collect(Collectors.toList());
    }

    // Internal data wrapper for easy serialization
    private static class BankData implements java.io.Serializable {
        private static final long serialVersionUID = 1L;
        Map<String, User> users;
        Map<String, Account> accounts;
        List<Transaction> transactions;

        public BankData(Map<String, User> users, Map<String, Account> accounts, List<Transaction> transactions) {
            this.users = users;
            this.accounts = accounts;
            this.transactions = transactions;
        }
    }
}
