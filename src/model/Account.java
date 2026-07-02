package model;

import java.math.BigDecimal;

public class Account {
    private int accountNumber;
    private int customerId;
    private String accountType; // SAVINGS or CURRENT
    private BigDecimal balance;
    private String status; // ACTIVE or CLOSED

    public Account() {}

    public Account(int accountNumber, int customerId, String accountType, BigDecimal balance, String status) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.accountType = accountType;
        this.balance = balance;
        this.status = status;
    }

    public int getAccountNumber() { return accountNumber; }
    public void setAccountNumber(int accountNumber) { this.accountNumber = accountNumber; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return String.format("%-12d %-12d %-10s %-15s %-10s",
                accountNumber, customerId, accountType, balance.toPlainString(), status);
    }
}
