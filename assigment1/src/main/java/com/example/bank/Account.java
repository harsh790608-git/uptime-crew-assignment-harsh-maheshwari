package com.example.bank;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Account {
    private static final double CHECKING_FEE_AFTER_FREE = 2.50;
    private static final int CHECKING_FREE_TXN_PER_MONTH = 10;

    private static final double SAVINGS_MIN_BALANCE = 100.00;
    private static final double SAVINGS_MONTHLY_INTEREST_RATE = 0.02;
    private static final int SAVINGS_MAX_WITHDRAWALS_PER_MONTH = 5;

    private final String accountNumber;
    private final String customerName;
    private final AccountType accountType;

    private double balance;
    private int monthlyTransactionCount;
    private int monthlyWithdrawalCount;

    private final List<Transaction> transactionHistory = new ArrayList<>();

    public Account(String accountNumber, String customerName, AccountType accountType, double initialBalance) {
        this.accountNumber = Objects.requireNonNull(accountNumber, "accountNumber");
        this.customerName = Objects.requireNonNull(customerName, "customerName");
        this.accountType = Objects.requireNonNull(accountType, "accountType");
        this.balance = initialBalance;
        this.monthlyTransactionCount = 0;
        this.monthlyWithdrawalCount = 0;
    }

    public String getAccountNumber() { return accountNumber; }
    public String getCustomerName() { return customerName; }
    public AccountType getAccountType() { return accountType; }
    public double getBalance() { return balance; }

    public int getMonthlyTransactionCount() { return monthlyTransactionCount; }
    public int getMonthlyWithdrawalCount() { return monthlyWithdrawalCount; }

    public List<Transaction> getTransactionHistory() {
        return Collections.unmodifiableList(transactionHistory);
    }

    public void resetMonthlyCounters() {
        this.monthlyTransactionCount = 0;
        this.monthlyWithdrawalCount = 0;
    }

    public Transaction deposit(String transactionId, double amount, Instant timestamp) {
        double before = balance;

        if (amount <= 0) {
            return recordFailed(transactionId, timestamp, TransactionType.DEPOSIT, amount, before, "Deposit amount must be positive");
        }

        double fee = calculateCheckingFeeIfApplicable();
        double afterCredit = before + amount;
        double after = afterCredit - fee;

        if (after < 0) {
            return recordFailed(transactionId, timestamp, TransactionType.DEPOSIT, amount, before, "Insufficient balance to cover checking transaction fee");
        }

        balance = after;
        monthlyTransactionCount++;
        return recordSuccess(transactionId, timestamp, TransactionType.DEPOSIT, amount, before, after);
    }

    public Transaction withdraw(String transactionId, double amount, Instant timestamp) {
        double before = balance;

        if (amount <= 0) {
            return recordFailed(transactionId, timestamp, TransactionType.WITHDRAWAL, amount, before, "Withdrawal amount must be positive");
        }

        if (accountType == AccountType.SAVINGS && monthlyWithdrawalCount >= SAVINGS_MAX_WITHDRAWALS_PER_MONTH) {
            return recordFailed(transactionId, timestamp, TransactionType.WITHDRAWAL, amount, before, "Savings account withdrawal limit reached for the month");
        }

        double fee = calculateCheckingFeeIfApplicable();
        double totalDebit = amount + fee;
        double after = before - totalDebit;

        if (after < 0) {
            return recordFailed(transactionId, timestamp, TransactionType.WITHDRAWAL, amount, before, "Insufficient funds");
        }

        if (accountType == AccountType.SAVINGS && after < SAVINGS_MIN_BALANCE) {
            return recordFailed(transactionId, timestamp, TransactionType.WITHDRAWAL, amount, before, "Savings account minimum balance violation");
        }

        balance = after;
        monthlyTransactionCount++;
        if (accountType == AccountType.SAVINGS) {
            monthlyWithdrawalCount++;
        }
        return recordSuccess(transactionId, timestamp, TransactionType.WITHDRAWAL, amount, before, after);
    }

    public Transaction transferOut(String transactionId, double amount, Instant timestamp) {
        double before = balance;

        if (amount <= 0) {
            return recordFailed(transactionId, timestamp, TransactionType.TRANSFER, amount, before, "Transfer amount must be positive");
        }

        if (accountType == AccountType.SAVINGS && monthlyWithdrawalCount >= SAVINGS_MAX_WITHDRAWALS_PER_MONTH) {
            return recordFailed(transactionId, timestamp, TransactionType.TRANSFER, amount, before, "Savings account withdrawal limit reached for the month");
        }

        double fee = calculateCheckingFeeIfApplicable();
        double totalDebit = amount + fee;
        double after = before - totalDebit;

        if (after < 0) {
            return recordFailed(transactionId, timestamp, TransactionType.TRANSFER, amount, before, "Insufficient funds");
        }

        if (accountType == AccountType.SAVINGS && after < SAVINGS_MIN_BALANCE) {
            return recordFailed(transactionId, timestamp, TransactionType.TRANSFER, amount, before, "Savings account minimum balance violation");
        }

        balance = after;
        monthlyTransactionCount++;
        if (accountType == AccountType.SAVINGS) {
            monthlyWithdrawalCount++;
        }
        return recordSuccess(transactionId, timestamp, TransactionType.TRANSFER, amount, before, after);
    }

    public Transaction transferIn(String transactionId, double amount, Instant timestamp) {
        double before = balance;

        if (amount <= 0) {
            return recordFailed(transactionId, timestamp, TransactionType.TRANSFER, amount, before, "Transfer amount must be positive");
        }

        double after = before + amount;
        balance = after;

        monthlyTransactionCount++;
        return recordSuccess(transactionId, timestamp, TransactionType.TRANSFER, amount, before, after);
    }

    public Transaction applyMonthlyInterest(String transactionId, Instant timestamp) {
        if (accountType != AccountType.SAVINGS) {
            double before = balance;
            return recordFailed(transactionId, timestamp, TransactionType.DEPOSIT, 0.0, before, "Interest applies only to savings accounts");
        }

        double before = balance;
        double interest = roundToCents(before * SAVINGS_MONTHLY_INTEREST_RATE);
        double after = before + interest;

        balance = after;
        monthlyTransactionCount++;
        return recordSuccess(transactionId, timestamp, TransactionType.DEPOSIT, interest, before, after);
    }

    private double calculateCheckingFeeIfApplicable() {
        if (accountType != AccountType.CHECKING) {
            return 0.0;
        }
        return (monthlyTransactionCount >= CHECKING_FREE_TXN_PER_MONTH) ? CHECKING_FEE_AFTER_FREE : 0.0;
    }

    private Transaction recordSuccess(String id, Instant ts, TransactionType type, double amount, double before, double after) {
        Transaction txn = new Transaction(id, ts, type, amount, before, after, TransactionStatus.SUCCESS, null);
        transactionHistory.add(txn);
        return txn;
    }

    private Transaction recordFailed(String id, Instant ts, TransactionType type, double amount, double before, String reason) {
        Transaction txn = new Transaction(id, ts, type, amount, before, before, TransactionStatus.FAILED, reason);
        transactionHistory.add(txn);
        return txn;
    }

    private static double roundToCents(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
