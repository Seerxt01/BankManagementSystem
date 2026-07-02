import dao.AccountDAO;
import dao.CustomerDAO;
import dao.TransactionDAO;
import exception.AccountNotFoundException;
import exception.AuthenticationException;
import exception.InsufficientBalanceException;
import exception.InvalidAmountException;
import model.Account;
import model.Admin;
import model.Customer;
import model.Transaction;
import service.AuthService;
import service.BankService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static Scanner sc = new Scanner(System.in);
    private static AuthService authService = new AuthService();
    private static BankService bankService = new BankService();
    private static CustomerDAO customerDAO = new CustomerDAO();
    private static AccountDAO accountDAO = new AccountDAO();
    private static TransactionDAO transactionDAO = new TransactionDAO();

    private static Admin loggedInUser;

    public static void main(String[] args) {
        System.out.println("===================================================");
        System.out.println("        BANK MANAGEMENT SYSTEM (Java + JDBC + MySQL)");
        System.out.println("===================================================");

        if (!login()) {
            System.out.println("Too many failed attempts. Exiting.");
            return;
        }

        runMainMenu();
        sc.close();
    }

    // ---------------- LOGIN ----------------

    private static boolean login() {
        int attempts = 3;
        while (attempts > 0) {
            System.out.print("\nUsername: ");
            String username = sc.nextLine();
            System.out.print("Password: ");
            String password = sc.nextLine();

            try {
                loggedInUser = authService.login(username, password);
                System.out.println("\nLogin successful! Welcome, " + loggedInUser.getUsername()
                        + " (" + loggedInUser.getRole() + ")");
                return true;
            } catch (AuthenticationException e) {
                attempts--;
                System.out.println("Login failed: " + e.getMessage() + " (" + attempts + " attempts left)");
            } catch (SQLException e) {
                System.out.println("Database error during login: " + e.getMessage());
                return false;
            }
        }
        return false;
    }

    // ---------------- MAIN MENU ----------------

    private static void runMainMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n================ MAIN MENU ================");
            System.out.println("1.  Add Customer");
            System.out.println("2.  View All Customers");
            System.out.println("3.  Search Customer by Name");
            System.out.println("4.  Update Customer");
            System.out.println("5.  Delete Customer" + (isAdmin() ? "" : "  [Admin only]"));
            System.out.println("6.  Open Account");
            System.out.println("7.  View All Accounts");
            System.out.println("8.  Deposit");
            System.out.println("9.  Withdraw");
            System.out.println("10. Transfer Funds");
            System.out.println("11. View Transaction History");
            System.out.println("12. Close Account" + (isAdmin() ? "" : "  [Admin only]"));
            System.out.println("0.  Logout & Exit");

            int choice = readInt("Enter choice: ");

            try {
                switch (choice) {
                    case 1: addCustomer(); break;
                    case 2: viewAllCustomers(); break;
                    case 3: searchCustomer(); break;
                    case 4: updateCustomer(); break;
                    case 5: deleteCustomer(); break;
                    case 6: openAccount(); break;
                    case 7: viewAllAccounts(); break;
                    case 8: deposit(); break;
                    case 9: withdraw(); break;
                    case 10: transfer(); break;
                    case 11: viewTransactionHistory(); break;
                    case 12: closeAccount(); break;
                    case 0:
                        System.out.println("Goodbye, " + loggedInUser.getUsername() + "!");
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            } catch (AccountNotFoundException | InvalidAmountException | InsufficientBalanceException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(loggedInUser.getRole());
    }

    private static void requireAdmin() throws SecurityException {
        if (!isAdmin()) {
            throw new SecurityException("This action requires ADMIN privileges.");
        }
    }

    // ---------------- CUSTOMER OPERATIONS ----------------

    private static void addCustomer() throws SQLException {
        System.out.print("Name: ");
        String name = sc.nextLine();
        System.out.print("Email: ");
        String email = sc.nextLine();
        System.out.print("Phone: ");
        String phone = sc.nextLine();
        System.out.print("Address: ");
        String address = sc.nextLine();

        Customer customer = new Customer(name, email, phone, address);
        int id = customerDAO.addCustomer(customer);
        System.out.println("Customer added successfully with ID: " + id);
    }

    private static void viewAllCustomers() throws SQLException {
        List<Customer> customers = customerDAO.getAllCustomers();
        if (customers.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }
        System.out.printf("%-5s %-20s %-25s %-15s %-25s%n", "ID", "Name", "Email", "Phone", "Address");
        customers.forEach(System.out::println);
    }

    private static void searchCustomer() throws SQLException {
        System.out.print("Enter name keyword: ");
        String keyword = sc.nextLine();
        List<Customer> results = customerDAO.searchByName(keyword);
        if (results.isEmpty()) {
            System.out.println("No matching customers.");
            return;
        }
        results.forEach(System.out::println);
    }

    private static void updateCustomer() throws SQLException {
        int id = readInt("Enter Customer ID to update: ");
        Customer existing = customerDAO.getCustomerById(id);
        if (existing == null) {
            System.out.println("Customer not found.");
            return;
        }

        System.out.print("New Name [" + existing.getName() + "]: ");
        String name = sc.nextLine();
        System.out.print("New Email [" + existing.getEmail() + "]: ");
        String email = sc.nextLine();
        System.out.print("New Phone [" + existing.getPhone() + "]: ");
        String phone = sc.nextLine();
        System.out.print("New Address [" + existing.getAddress() + "]: ");
        String address = sc.nextLine();

        if (!name.isBlank()) existing.setName(name);
        if (!email.isBlank()) existing.setEmail(email);
        if (!phone.isBlank()) existing.setPhone(phone);
        if (!address.isBlank()) existing.setAddress(address);

        boolean updated = customerDAO.updateCustomer(existing);
        System.out.println(updated ? "Customer updated successfully." : "Update failed.");
    }

    private static void deleteCustomer() throws SQLException {
        try {
            requireAdmin();
        } catch (SecurityException e) {
            System.out.println(e.getMessage());
            return;
        }
        int id = readInt("Enter Customer ID to delete: ");
        boolean deleted = customerDAO.deleteCustomer(id);
        System.out.println(deleted ? "Customer deleted." : "Customer not found (or has linked accounts).");
    }

    // ---------------- ACCOUNT OPERATIONS ----------------

    private static void openAccount() throws SQLException {
        int customerId = readInt("Enter Customer ID: ");
        Customer customer = customerDAO.getCustomerById(customerId);
        if (customer == null) {
            System.out.println("No such customer. Add the customer first.");
            return;
        }

        System.out.print("Account Type (SAVINGS/CURRENT): ");
        String type = sc.nextLine().toUpperCase();
        BigDecimal initialDeposit = readAmount("Initial Deposit Amount: ");

        Account account = new Account(0, customerId, type, initialDeposit, "ACTIVE");
        int accNum = accountDAO.openAccount(account);
        System.out.println("Account opened successfully! Account Number: " + accNum);
    }

    private static void viewAllAccounts() throws SQLException {
        List<Account> accounts = accountDAO.getAllAccounts();
        if (accounts.isEmpty()) {
            System.out.println("No accounts found.");
            return;
        }
        System.out.printf("%-12s %-12s %-10s %-15s %-10s%n", "AccNo", "CustID", "Type", "Balance", "Status");
        accounts.forEach(System.out::println);
    }

    private static void closeAccount() throws SQLException {
        try {
            requireAdmin();
        } catch (SecurityException e) {
            System.out.println(e.getMessage());
            return;
        }
        int accNum = readInt("Enter Account Number to close: ");
        boolean closed = accountDAO.closeAccount(accNum);
        System.out.println(closed ? "Account closed." : "Account not found.");
    }

    // ---------------- TRANSACTIONS ----------------

    private static void deposit() throws SQLException, AccountNotFoundException, InvalidAmountException {
        int accNum = readInt("Account Number: ");
        BigDecimal amount = readAmount("Deposit Amount: ");
        bankService.deposit(accNum, amount);
        System.out.println("Deposit successful!");
    }

    private static void withdraw() throws SQLException, AccountNotFoundException, InvalidAmountException, InsufficientBalanceException {
        int accNum = readInt("Account Number: ");
        BigDecimal amount = readAmount("Withdraw Amount: ");
        bankService.withdraw(accNum, amount);
        System.out.println("Withdrawal successful!");
    }

    private static void transfer() throws SQLException, AccountNotFoundException, InvalidAmountException, InsufficientBalanceException {
        int fromAcc = readInt("From Account Number: ");
        int toAcc = readInt("To Account Number: ");
        BigDecimal amount = readAmount("Transfer Amount: ");
        bankService.transfer(fromAcc, toAcc, amount);
        System.out.println("Transfer successful!");
    }

    private static void viewTransactionHistory() throws SQLException {
        int accNum = readInt("Account Number: ");
        List<Transaction> txns = transactionDAO.getTransactionsByAccount(accNum);
        if (txns.isEmpty()) {
            System.out.println("No transactions found for this account.");
            return;
        }
        System.out.printf("%-6s %-12s %-13s %-12s %-22s %-20s%n",
                "ID", "AccNo", "Type", "Amount", "Date", "Remarks");
        txns.forEach(System.out::println);
    }

    // ---------------- INPUT HELPERS ----------------

    private static int readInt(String prompt) {
        System.out.print(prompt);
        while (!sc.hasNextInt()) {
            System.out.print("Enter a valid number: ");
            sc.next();
        }
        int value = sc.nextInt();
        sc.nextLine();
        return value;
    }

    private static BigDecimal readAmount(String prompt) {
        System.out.print(prompt);
        while (!sc.hasNextBigDecimal()) {
            System.out.print("Enter a valid amount: ");
            sc.next();
        }
        BigDecimal value = sc.nextBigDecimal();
        sc.nextLine();
        return value;
    }
}
