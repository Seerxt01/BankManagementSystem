package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Transaction {
    private int transactionId;
    private int accountNumber;
    private String type; // DEPOSIT, WITHDRAW, TRANSFER_IN, TRANSFER_OUT
    private BigDecimal amount;
    private Timestamp transactionDate;
    private String remarks;

    public Transaction() {}

    public Transaction(int accountNumber, String type, BigDecimal amount, String remarks) {
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.remarks = remarks;
    }

    public Transaction(int transactionId, int accountNumber, String type, BigDecimal amount,
                        Timestamp transactionDate, String remarks) {
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.transactionDate = transactionDate;
        this.remarks = remarks;
    }

    public int getTransactionId() { return transactionId; }
    public void setTransactionId(int transactionId) { this.transactionId = transactionId; }

    public int getAccountNumber() { return accountNumber; }
    public void setAccountNumber(int accountNumber) { this.accountNumber = accountNumber; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public Timestamp getTransactionDate() { return transactionDate; }
    public void setTransactionDate(Timestamp transactionDate) { this.transactionDate = transactionDate; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    @Override
    public String toString() {
        return String.format("%-6d %-12d %-13s %-12s %-22s %-20s",
                transactionId, accountNumber, type, amount.toPlainString(), transactionDate, remarks);
    }
}
