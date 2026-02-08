package com.example.bank;

import java.time.Instant;
import java.util.Objects;

public final class Transaction {
    private final String transactionId;
    private final Instant timestamp;
    private final TransactionType type;
    private final double amount;
    private final double balanceBefore;
    private final double balanceAfter;
    private final TransactionStatus status;
    private final String failureReason;

    public Transaction(
            String transactionId,
            Instant timestamp,
            TransactionType type,
            double amount,
            double balanceBefore,
            double balanceAfter,
            TransactionStatus status,
            String failureReason
    ) {
        this.transactionId = Objects.requireNonNull(transactionId, "transactionId");
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp");
        this.type = Objects.requireNonNull(type, "type");
        this.status = Objects.requireNonNull(status, "status");
        this.amount = amount;
        this.balanceBefore = balanceBefore;
        this.balanceAfter = balanceAfter;
        this.failureReason = failureReason;
    }

    public String getTransactionId() { return transactionId; }
    public Instant getTimestamp() { return timestamp; }
    public TransactionType getType() { return type; }
    public double getAmount() { return amount; }
    public double getBalanceBefore() { return balanceBefore; }
    public double getBalanceAfter() { return balanceAfter; }
    public TransactionStatus getStatus() { return status; }
    public String getFailureReason() { return failureReason; }

    @Override
    public String toString() {
        String reason = (failureReason == null || failureReason.isBlank()) ? "" : (" | reason=" + failureReason);
        return "Transaction{" +
                "id=" + transactionId +
                ", ts=" + timestamp +
                ", type=" + type +
                ", amount=" + amount +
                ", before=" + balanceBefore +
                ", after=" + balanceAfter +
                ", status=" + status +
                reason +
                '}';
    }
}
