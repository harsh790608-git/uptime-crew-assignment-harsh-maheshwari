package com.example.bank;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;

public class Bank {
    private final Map<String, Account> accountsByNumber = new HashMap<>();
    private long nextAccountSequence = 1000000000L;
    private long nextTransactionSequence = 1L;

    public String openAccount(String customerName, AccountType accountType, double initialDeposit) {
        Objects.requireNonNull(customerName, "customerName");
        Objects.requireNonNull(accountType, "accountType");

        if (initialDeposit < 0) {
            throw new IllegalArgumentException("Initial deposit cannot be negative");
        }
        if (accountType == AccountType.SAVINGS && initialDeposit < 100.0) {
            throw new IllegalArgumentException("Savings account requires minimum initial deposit of 100.00");
        }

        String accountNumber = String.valueOf(nextAccountSequence++);
        Account account = new Account(accountNumber, customerName, accountType, initialDeposit);
        accountsByNumber.put(accountNumber, account);

        if (initialDeposit > 0) {
            account.deposit(nextTransactionId(), initialDeposit, Instant.now());
            // Note: This will count as a transaction; if you want initial deposit not to count, remove this line.
        }

        return accountNumber;
    }

    public boolean closeAccount(String accountNumber) {
        Account account = getExistingAccount(accountNumber);
        if (account.getBalance() != 0.0) {
            return false;
        }
        accountsByNumber.remove(accountNumber);
        return true;
    }

    public Transaction deposit(String accountNumber, double amount) {
        Account account = getExistingAccount(accountNumber);
        return account.deposit(nextTransactionId(), amount, Instant.now());
    }

    public Transaction withdraw(String accountNumber, double amount) {
        Account account = getExistingAccount(accountNumber);
        return account.withdraw(nextTransactionId(), amount, Instant.now());
    }

    public List<Transaction> transfer(String fromAccountNumber, String toAccountNumber, double amount) {
        if (Objects.equals(fromAccountNumber, toAccountNumber)) {
            Account same = getExistingAccount(fromAccountNumber);
            Transaction failed = new Transaction(
                    nextTransactionId(),
                    Instant.now(),
                    TransactionType.TRANSFER,
                    amount,
                    same.getBalance(),
                    same.getBalance(),
                    TransactionStatus.FAILED,
                    "Cannot transfer to the same account"
            );
            // Still record the failed attempt on the source account.
            // This is consistent with "all transactions must be recorded".
            // We add it manually here:
            forceRecord(same, failed);
            return List.of(failed);
        }

        Account from = getExistingAccount(fromAccountNumber);
        Account to = getExistingAccount(toAccountNumber);

        Instant ts = Instant.now();
        String outId = nextTransactionId();
        Transaction outTxn = from.transferOut(outId, amount, ts);

        if (outTxn.getStatus() == TransactionStatus.FAILED) {
            return List.of(outTxn);
        }

        String inId = nextTransactionId();
        Transaction inTxn = to.transferIn(inId, amount, ts);
        return List.of(outTxn, inTxn);
    }

    public List<Transaction> getTransactionHistory(String accountNumber, LocalDate startDate, LocalDate endDate) {
        Account account = getExistingAccount(accountNumber);
        Objects.requireNonNull(startDate, "startDate");
        Objects.requireNonNull(endDate, "endDate");

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("endDate cannot be before startDate");
        }

        Instant start = startDate.atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant endExclusive = endDate.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);

        return account.getTransactionHistory().stream()
                .filter(t -> !t.getTimestamp().isBefore(start) && t.getTimestamp().isBefore(endExclusive))
                .collect(Collectors.toList());
    }

    public void applyMonthlyInterest() {
        Instant ts = Instant.now();

        for (Account account : accountsByNumber.values()) {
            if (account.getAccountType() == AccountType.SAVINGS) {
                account.applyMonthlyInterest(nextTransactionId(), ts);
            }
        }

        for (Account account : accountsByNumber.values()) {
            account.resetMonthlyCounters();
        }
    }

    public String generateMonthlyStatement(String accountNumber) {
        Account account = getExistingAccount(accountNumber);

        StringBuilder sb = new StringBuilder();
        sb.append("Monthly Statement").append("\n");
        sb.append("Account Number: ").append(account.getAccountNumber()).append("\n");
        sb.append("Customer Name: ").append(account.getCustomerName()).append("\n");
        sb.append("Account Type: ").append(account.getAccountType()).append("\n\n");

        for (Transaction t : account.getTransactionHistory()) {
            sb.append(t.toString()).append("\n");
        }

        sb.append("\nEnding Balance: ").append(String.format(Locale.US, "%.2f", account.getBalance())).append("\n");
        return sb.toString();
    }

    public Account getAccount(String accountNumber) {
        return getExistingAccount(accountNumber);
    }

    public int totalAccounts() {
        return accountsByNumber.size();
    }

    private Account getExistingAccount(String accountNumber) {
        Objects.requireNonNull(accountNumber, "accountNumber");
        Account account = accountsByNumber.get(accountNumber);
        if (account == null) {
            throw new NoSuchElementException("Account not found: " + accountNumber);
        }
        return account;
    }

    private String nextTransactionId() {
        return "TXN-" + (nextTransactionSequence++);
    }

    private static void forceRecord(Account account, Transaction transaction) {
        // Minimal controlled escape hatch used only for a special-case failed transfer-to-self.
        // We avoid exposing internal history mutation publicly.
        try {
            var field = Account.class.getDeclaredField("transactionHistory");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<Transaction> history = (List<Transaction>) field.get(account);
            history.add(transaction);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to record transaction", e);
        }
    }
}