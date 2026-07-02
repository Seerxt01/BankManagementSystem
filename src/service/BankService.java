package service;

import dao.AccountDAO;
import dao.TransactionDAO;
import exception.AccountNotFoundException;
import exception.InsufficientBalanceException;
import exception.InvalidAmountException;
import model.Account;
import model.Transaction;
import util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

public class BankService {

    private AccountDAO accountDAO = new AccountDAO();
    private TransactionDAO transactionDAO = new TransactionDAO();

    public void deposit(int accountNumber, BigDecimal amount)
            throws AccountNotFoundException, InvalidAmountException, SQLException {

        validateAmount(amount);
        Account account = getActiveAccount(accountNumber);

        BigDecimal newBalance = account.getBalance().add(amount);
        accountDAO.updateBalance(accountNumber, newBalance);
        transactionDAO.recordTransaction(new Transaction(accountNumber, "DEPOSIT", amount, "Cash deposit"));
    }

    public void withdraw(int accountNumber, BigDecimal amount)
            throws AccountNotFoundException, InvalidAmountException, InsufficientBalanceException, SQLException {

        validateAmount(amount);
        Account account = getActiveAccount(accountNumber);

        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient balance. Available: " + account.getBalance() + ", Requested: " + amount);
        }

        BigDecimal newBalance = account.getBalance().subtract(amount);
        accountDAO.updateBalance(accountNumber, newBalance);
        transactionDAO.recordTransaction(new Transaction(accountNumber, "WITHDRAW", amount, "Cash withdrawal"));
    }

    /**
     * Transfers money between two accounts atomically using a JDBC transaction.
     * If any step fails, the whole operation is rolled back so balances never
     * get out of sync — a key DBMS/JDBC concept worth highlighting in interviews.
     */
    public void transfer(int fromAccountNumber, int toAccountNumber, BigDecimal amount)
            throws AccountNotFoundException, InvalidAmountException, InsufficientBalanceException, SQLException {

        validateAmount(amount);
        Connection conn = DBConnection.getConnection();

        try {
            conn.setAutoCommit(false);

            Account fromAccount = getActiveAccount(fromAccountNumber);
            Account toAccount = getActiveAccount(toAccountNumber);

            if (fromAccount.getBalance().compareTo(amount) < 0) {
                throw new InsufficientBalanceException(
                        "Insufficient balance in account " + fromAccountNumber + " for this transfer.");
            }

            accountDAO.updateBalance(fromAccountNumber, fromAccount.getBalance().subtract(amount));
            accountDAO.updateBalance(toAccountNumber, toAccount.getBalance().add(amount));

            transactionDAO.recordTransaction(new Transaction(
                    fromAccountNumber, "TRANSFER_OUT", amount, "Transfer to A/C " + toAccountNumber));
            transactionDAO.recordTransaction(new Transaction(
                    toAccountNumber, "TRANSFER_IN", amount, "Transfer from A/C " + fromAccountNumber));

            conn.commit();
        } catch (SQLException | AccountNotFoundException | InsufficientBalanceException e) {
            try {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    private Account getActiveAccount(int accountNumber) throws AccountNotFoundException, SQLException {
        Account account = accountDAO.getAccountByNumber(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException("No account found with number: " + accountNumber);
        }
        if (!"ACTIVE".equalsIgnoreCase(account.getStatus())) {
            throw new AccountNotFoundException("Account " + accountNumber + " is closed.");
        }
        return account;
    }

    private void validateAmount(BigDecimal amount) throws InvalidAmountException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Amount must be greater than zero.");
        }
    }
}
