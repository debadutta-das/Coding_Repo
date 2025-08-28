import java.util.*;
import java.io.Console;

class ATMUser {
    private int balance;
    private String pin;
    private final LinkedList<String> transactions = new LinkedList<>();

    public ATMUser() {
        this.balance = 0;
        this.pin = null; // PIN will be set on first use
    }

    public boolean hasPin() {
        return pin != null;
    }

    public boolean setPin(String newPin) {
        if (newPin.matches("\\d{6}")) {
            pin = newPin;
            return true;
        } else {
            return false;
        }
    }

    public boolean verifyPin(String inputPin) {
        return pin != null && pin.equals(inputPin);
    }

    public void deposit(int amount) {
        balance += amount;
        addTransaction("Deposited: " + amount);
    }

    public boolean withdraw(int amount) {
        if (amount <= balance) {
            balance -= amount;
            addTransaction("Withdrawn: " + amount);
            return true;
        } else {
            addTransaction("Failed withdrawal: " + amount);
            return false;
        }
    }

    public int getBalance() {
        return balance;
    }

    private void addTransaction(String detail) {
        if (transactions.size() == 10) {
            transactions.removeFirst();
        }
        transactions.addLast(detail + " [Bal: " + balance + "]");
    }

    public void printTransactions() {
        if (transactions.isEmpty()) {
            System.out.println("No transactions yet.");
        } else {
            System.out.println("Last 10 Transactions:");
            for (String t : transactions) {
                System.out.println(t);
            }
        }
    }
}

public class ATMSystem {
    public static void main(String[] args) {
        Console console = System.console();
        Scanner sc = new Scanner(System.in);
        ATMUser user = new ATMUser();

        // PIN creation if not set
        if (!user.hasPin()) {
            while (true) {
                String pin = readPin(console, sc, "Create a 6-digit ATM PIN: ");
                String pinConfirm = readPin(console, sc, "Re-enter your PIN: ");
                if (!pin.equals(pinConfirm)) {
                    System.out.println("PINs do not match. Please try again.");
                    continue;
                }
                if (user.setPin(pin)) {
                    System.out.println("PIN set successfully.");
                    break;
                } else {
                    System.out.println("Invalid PIN. Please enter exactly 6 digits.");
                }
            }
        } else {
            System.out.print("PIN already exists. Do you want to change it? (yes/no): ");
            if (sc.nextLine().equalsIgnoreCase("yes")) {
                String currentPin = readPin(console, sc, "Enter your current PIN: ");
                if (user.verifyPin(currentPin)) {
                    while (true) {
                        String newPin = readPin(console, sc, "Enter new 6-digit PIN: ");
                        String newPinConfirm = readPin(console, sc, "Re-enter new PIN: ");
                        if (!newPin.equals(newPinConfirm)) {
                            System.out.println("PINs do not match. Try again.");
                            continue;
                        }
                        if (user.setPin(newPin)) {
                            System.out.println("PIN changed successfully.");
                            break;
                        } else {
                            System.out.println("Invalid new PIN format.");
                        }
                    }
                } else {
                    System.out.println("Incorrect current PIN.");
                    System.exit(0);
                }
            }
        }

        // ATM operations loop with PIN verification
        while (true) {
            String inputPin = readPin(console, sc, "Enter your PIN to access ATM: ");
            if (!user.verifyPin(inputPin)) {
                System.out.println("Incorrect PIN! Try again.");
                continue;
            }

            while (true) {
                System.out.println("\nATM Menu:");
                System.out.println("1. Deposit");
                System.out.println("2. Withdraw");
                System.out.println("3. Check Balance");
                System.out.println("4. View Last 10 Transactions");
                System.out.println("5. Change PIN");
                System.out.println("6. Exit");
                System.out.print("Choose an option: ");

                int choice;
                try {
                    choice = Integer.parseInt(sc.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input. Try again.");
                    continue;
                }

                switch (choice) {
                    case 1 -> {
                        System.out.print("Enter amount to deposit: ");
                        int dep = Integer.parseInt(sc.nextLine());
                        if (dep > 0) {
                            user.deposit(dep);
                            System.out.println("Deposited successfully.");
                        } else {
                            System.out.println("Amount must be positive.");
                        }
                    }
                    case 2 -> {
                        System.out.print("Enter amount to withdraw: ");
                        int wd = Integer.parseInt(sc.nextLine());
                        if (wd > 0) {
                            if (user.withdraw(wd)) {
                                System.out.println("Withdrawal successful.");
                            } else {
                                System.out.println("Insufficient funds.");
                            }
                        } else {
                            System.out.println("Amount must be positive.");
                        }
                    }
                    case 3 -> System.out.println("Current balance: " + user.getBalance());
                    case 4 -> user.printTransactions();
                    case 5 -> {
                        String currPin = readPin(console, sc, "Enter current PIN: ");
                        if (user.verifyPin(currPin)) {
                            while (true) {
                                String newPin = readPin(console, sc, "Enter new 6-digit PIN: ");
                                String newPinConfirm = readPin(console, sc, "Re-enter new PIN: ");
                                if (!newPin.equals(newPinConfirm)) {
                                    System.out.println("PINs do not match. Try again.");
                                    continue;
                                }
                                if (user.setPin(newPin)) {
                                    System.out.println("PIN changed successfully.");
                                    break;
                                } else {
                                    System.out.println("Invalid new PIN format.");
                                }
                            }
                        } else {
                            System.out.println("Incorrect current PIN.");
                        }
                    }
                    case 6 -> {
                        System.out.println("Thank you for using the ATM!");
                        sc.close();
                        return;
                    }
                    default -> System.out.println("Invalid menu option.");
                }
            }
        }
    }

    // Read a PIN with masking if possible, else visible input
    private static String readPin(Console console, Scanner sc, String prompt) {
        if (console != null) {
            char[] pinArray = console.readPassword(prompt);
            return new String(pinArray);
        } else {
            System.out.print(prompt);
            return sc.nextLine();
        }
    }
}
