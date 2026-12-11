
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// 1. Abstract Account Class
abstract class Account {

    private long accountNumber;
    private String accountHolderName;
    protected double balance;
    private int pin;

    public Account(long accountNumber, String accountHolderName,
                   double balance, int pin) {

        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.balance = balance;
        this.pin = pin;
    }

    public long getAccountNumber() {
        return accountNumber;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public int getPin() {
        return pin;
    }

    public void setPin(int pin) {
        this.pin = pin;
    }

    public double checkBalance() {
        return balance;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Invalid deposit amount!");
            return;
        }

        balance += amount;
        System.out.println("Amount deposited successfully.");
    }

    public abstract boolean withdraw(double amount);

    public String displayAccountDetails() {
        return "Account Number: " + accountNumber +
               "\nAccount Holder: " + accountHolderName +
               "\nBalance: Rs. " + balance;
    }
}

// 2. Savings Account
class SavingsAccount extends Account {

    public SavingsAccount(long accountNumber, String name,
                          double balance, int pin) {
        super(accountNumber, name, balance, pin);
    }

    @Override
    public boolean withdraw(double amount) {

        if (amount <= 0) {
            System.out.println("Invalid withdrawal amount!");
            return false;
        }

        if (amount > balance) {
            System.out.println("Insufficient balance!");
            return false;
        }

        balance -= amount;
        return true;
    }
}

// 3. Current Account
class CurrentAccount extends Account {

    public CurrentAccount(long accountNumber, String name,
                          double balance, int pin) {
        super(accountNumber, name, balance, pin);
    }

    @Override
    public boolean withdraw(double amount) {

        if (amount <= 0) {
            System.out.println("Invalid withdrawal amount!");
            return false;
        }

        if (amount > balance) {
            System.out.println("Insufficient balance!");
            return false;
        }

        balance -= amount;
        return true;
    }
}

// 4. Transaction Class
class Transaction {

    private static int counter = 1;

    private int transactionId;
    private String transactionType;
    private double amount;
    private String transactionDate;
    private double updatedBalance;

    public Transaction(String transactionType,
                       double amount, double updatedBalance) {

        this.transactionId = counter++;
        this.transactionType = transactionType;
        this.amount = amount;
        this.updatedBalance = updatedBalance;

        this.transactionDate = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
    }

    public void displayTransaction() {

        System.out.println("Transaction ID: " + transactionId);
        System.out.println("Type: " + transactionType);
        System.out.println("Amount: Rs. " + amount);
        System.out.println("Date: " + transactionDate);
        System.out.println("Updated Balance: Rs. " + updatedBalance);
        System.out.println("--------------------------------");
    }
}

// 5. Customer Class
class Customer {

    private int customerId;
    private String customerName;
    private String mobileNumber;
    private List<Account> accounts;

    public Customer(int customerId, String customerName,
                    String mobileNumber) {

        this.customerId = customerId;
        this.customerName = customerName;
        this.mobileNumber = mobileNumber;
        accounts = new ArrayList<>();
    }

    public void addAccount(Account account) {
        accounts.add(account);
    }

    public List<Account> viewAccounts() {
        return accounts;
    }

    public void viewProfile() {

        System.out.println("Customer ID: " + customerId);
        System.out.println("Name: " + customerName);
        System.out.println("Mobile: " + mobileNumber);
    }
}

// 6. ATM Class
class ATM {

    private int atmId;
    private String location;
    private List<Transaction> transactions;

    public ATM(int atmId, String location) {

        this.atmId = atmId;
        this.location = location;
        transactions = new ArrayList<>();
    }

    // Authenticate user
    public Account authenticateUser(Customer customer,
                                    long accountNumber, int pin) {

        for (Account account : customer.viewAccounts()) {

            if (account.getAccountNumber() == accountNumber &&
                account.getPin() == pin) {

                System.out.println("Authentication Successful!");
                return account;
            }
        }

        System.out.println("Invalid Account Number or PIN!");
        return null;
    }

    // Withdraw money
    public void withdrawCash(Account account, double amount) {

        if (account.withdraw(amount)) {

            transactions.add(new Transaction(
                "Withdrawal", amount, account.checkBalance()
            ));

            System.out.println("Withdrawal Successful!");
            System.out.println("Remaining Balance: Rs. "
                               + account.checkBalance());
        }
    }

    // Deposit money
    public void depositCash(Account account, double amount) {

        double oldBalance = account.checkBalance();

        account.deposit(amount);

        if (account.checkBalance() > oldBalance) {

            transactions.add(new Transaction(
                "Deposit", amount, account.checkBalance()
            ));

            System.out.println("Updated Balance: Rs. "
                               + account.checkBalance());
        }
    }

    // Generate mini statement
    public void generateMiniStatement() {

        if (transactions.isEmpty()) {
            System.out.println("No transactions available.");
            return;
        }

        System.out.println("\n========== MINI STATEMENT ==========");

        for (Transaction transaction : transactions) {
            transaction.displayTransaction();
        }
    }

    // Change PIN
    public void changePin(Account account, int oldPin, int newPin) {

        if (account.getPin() != oldPin) {
            System.out.println("Incorrect Old PIN!");
            return;
        }

        if (newPin < 1000 || newPin > 9999) {
            System.out.println("PIN must be 4 digits!");
            return;
        }

        account.setPin(newPin);
        System.out.println("PIN Changed Successfully!");
    }
}

// 7. Main Class
public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // Creating customer
        Customer customer = new Customer(
            1, "Rahul", "9876543210"
        );

        // Creating multiple accounts
        Account savings = new SavingsAccount(
            1001, "Rahul", 20000, 1234
        );

        Account current = new CurrentAccount(
            1002, "Rahul", 50000, 5678
        );

        customer.addAccount(savings);
        customer.addAccount(current);

        // Creating ATM
        ATM atm = new ATM(101, "Delhi");

        // Authentication
        System.out.println("====== ATM BANKING SYSTEM ======");

        System.out.print("Enter Account Number: ");
        long accNo = sc.nextLong();

        System.out.print("Enter PIN: ");
        int pin = sc.nextInt();

        Account account = atm.authenticateUser(
            customer, accNo, pin
        );

        if (account == null) {
            sc.close();
            return;
        }

        // ATM Menu
        int choice;

        do {

            System.out.println("\n====== ATM MENU ======");
            System.out.println("1. Check Balance");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Mini Statement");
            System.out.println("5. Change PIN");
            System.out.println("6. Account Details");
            System.out.println("7. Exit");

            System.out.print("Enter your choice: ");
            choice = sc.nextInt();

            switch (choice) {

                case 1:
                    System.out.println("Balance: Rs. "
                            + account.checkBalance());
                    break;

                case 2:
                    System.out.print("Enter amount: ");
                    double deposit = sc.nextDouble();

                    atm.depositCash(account, deposit);
                    break;

                case 3:
                    System.out.print("Enter amount: ");
                    double withdraw = sc.nextDouble();

                    atm.withdrawCash(account, withdraw);
                    break;

                case 4:
                    atm.generateMiniStatement();
                    break;

                case 5:
                    System.out.print("Enter Old PIN: ");
                    int oldPin = sc.nextInt();

                    System.out.print("Enter New PIN: ");
                    int newPin = sc.nextInt();

                    atm.changePin(account, oldPin, newPin);
                    break;

                case 6:
                    System.out.println(
                        account.displayAccountDetails()
                    );
                    break;

                case 7:
                    System.out.println("Thank you for using ATM!");
                    break;

                default:
                    System.out.println("Invalid Choice!");
            }

        } while (choice != 7);

        sc.close();
    }
}
