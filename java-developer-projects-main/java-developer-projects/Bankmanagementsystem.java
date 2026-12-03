import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;

class InsufficientFundsException extends Exception {
    public InsufficientFundsException(String msg) {
        super(msg);
    }
}
class Transaction {
    private final String type;
    private final double amount;
    private final LocalDateTime timestamp;
    public Transaction(String type, double amount) {
        this.type = type;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
    }
    @Override
    public String toString() {
        return timestamp + " | " + type + " | $" + amount;
    }
}
class BankAccount {
    private final String accountNumber;
    private double balance;
    private final List<Transaction> history;
    public BankAccount(String accountNumber, double initialDeposit) {
        this.accountNumber = accountNumber;
        this.balance = initialDeposit;
        this.history = new ArrayList<>();
        recordTransaction("INITIAL DEPOSIT", initialDeposit);
    }
    private void recordTransaction(String type, double amount) {
        history.add(new Transaction(type, amount));
    }
    public String getAccountNumber() {
        return accountNumber;
    }
    public double getBalance() {
        return balance;
    }
    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            recordTransaction("DEPOSIT", amount);
            System.out.println("Deposited: $" + amount + " to " + accountNumber);
        } else {
            System.out.println("Deposit amount must be positive.");
        }
    }
    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Invalid amount");
        }
        if (balance < amount) {
            throw new InsufficientFundsException("Insufficient funds for withdrawal.");
        }
        balance -= amount;
        recordTransaction("WITHDRAWAL", amount);
        System.out.println("Withdrew: $" + amount + " from " + accountNumber);
    }
    public void applyInterest(double ratePercent) {
        double interest = balance * (ratePercent / 100.0);
        balance += interest;
        recordTransaction("INTEREST", interest);
        System.out.println("Interest of $" + interest + " applied to " + accountNumber);
    }
    public void printStatement() {
        System.out.println("--- Statement for " + accountNumber + " ---");
        history.forEach(System.out::println);
        System.out.println("Current Balance: $" + balance);
    }
}
public class Bankmanagementsystem {
    private final ConcurrentHashMap<String, BankAccount> accounts = new ConcurrentHashMap<>();
    private int nextAccountNumber = 1001;
    public String openAccount(double deposit) {
        String accNum = "ACC-" + nextAccountNumber;
        nextAccountNumber++;
        accounts.putIfAbsent(accNum, new BankAccount(accNum, deposit));
        System.out.println("Account opened: " + accNum + " with balance $" + deposit);
        return accNum;
    }
    public BankAccount getAccount(String accNum) {
        return accounts.get(accNum);
    }
    public void deposit(String accNum, double amount) {
        BankAccount acc = getAccount(accNum);
        if (acc == null) {
            System.out.println("Account " + accNum + " not found.");
            return;
        }
        acc.deposit(amount);
    }
    public void withdraw(String accNum, double amount) {
        BankAccount acc = getAccount(accNum);
        if (acc == null) {
            System.out.println("Account " + accNum + " not found.");
            return;
        }
        try {
            acc.withdraw(amount);
        } catch (InsufficientFundsException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    public void transfer(String fromAccNum, String toAccNum, double amount) {
        BankAccount from = getAccount(fromAccNum);
        BankAccount to = getAccount(toAccNum);
        if (from == null || to == null) {
            System.out.println("One or both accounts not found.");
            return;
        }
        try {
            from.withdraw(amount);
            to.deposit(amount);
            System.out.println("Transferred $" + amount + " from " + fromAccNum + " to " + toAccNum);
        } catch (InsufficientFundsException | IllegalArgumentException e) {
            System.out.println("Transfer failed: " + e.getMessage());
        }
    }
    public void applyInterest(String accNum, double ratePercent) {
        BankAccount acc = getAccount(accNum);
        if (acc == null) {
            System.out.println("Account " + accNum + " not found.");
            return;
        }
        acc.applyInterest(ratePercent);
    }
    public void printStatement(String accNum) {
        BankAccount acc = getAccount(accNum);
        if (acc == null) {
            System.out.println("Account " + accNum + " not found.");
            return;
        }
        acc.printStatement();
    }
    public void listAccounts() {
        if (accounts.isEmpty()) {
            System.out.println("No accounts opened yet.");
            return;
        }
        System.out.println("\n--- All Accounts ---");
        for (BankAccount acc : accounts.values()) {
            System.out.println(acc.getAccountNumber() + " | Balance: $" + acc.getBalance());
        }
    }
    public static void main(String[] args) {
        Bankmanagementsystem bank = new Bankmanagementsystem();
        Scanner scanner = new Scanner(System.in);
        bank.openAccount(1000.0);
        boolean running = true;
        while (running) {
            System.out.println("\n===== Bank Management System =====");
            System.out.println("1. Open Account");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Transfer");
            System.out.println("5. Apply Interest");
            System.out.println("6. Print Statement");
            System.out.println("7. List All Accounts");
            System.out.println("8. Exit");
            System.out.print("Enter your choice: ");
            String input = scanner.nextLine();
            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }
            switch (choice) {
                case 1:
                    System.out.print("Enter initial deposit amount: ");
                    double initial = readDouble(scanner);
                    bank.openAccount(initial);
                    break;
                case 2:
                    System.out.print("Enter account number: ");
                    String depAcc = scanner.nextLine();
                    System.out.print("Enter deposit amount: ");
                    double depAmount = readDouble(scanner);
                    bank.deposit(depAcc, depAmount);
                    break;
                case 3:
                    System.out.print("Enter account number: ");
                    String wAcc = scanner.nextLine();
                    System.out.print("Enter withdrawal amount: ");
                    double wAmount = readDouble(scanner);
                    bank.withdraw(wAcc, wAmount);
                    break;
                case 4:
                    System.out.print("Enter source account number: ");
                    String fromAcc = scanner.nextLine();
                    System.out.print("Enter destination account number: ");
                    String toAcc = scanner.nextLine();
                    System.out.print("Enter transfer amount: ");
                    double tAmount = readDouble(scanner);
                    bank.transfer(fromAcc, toAcc, tAmount);
                    break;
                case 5:
                    System.out.print("Enter account number: ");
                    String intAcc = scanner.nextLine();
                    System.out.print("Enter interest rate (%): ");
                    double rate = readDouble(scanner);
                    bank.applyInterest(intAcc, rate);
                    break;
                case 6:
                    System.out.print("Enter account number: ");
                    String stAcc = scanner.nextLine();
                    bank.printStatement(stAcc);
                    break;
                case 7:
                    bank.listAccounts();
                    break;
                case 8:
                    running = false;
                    System.out.println("Exiting the bank system. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice, please pick an option from 1 to 8.");
            }
        }
        scanner.close();
    }
    private static double readDouble(Scanner scanner) {
        String line = scanner.nextLine();
        try {
            return Double.parseDouble(line);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}