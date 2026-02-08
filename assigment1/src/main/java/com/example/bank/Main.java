package com.example.bank;


import java.time.LocalDate;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        Bank bank = new Bank();

        System.out.println("===== BANK SYSTEM DEMO START =====");

        // 1) Open at least 4 accounts
        String checkingA = bank.openAccount("Rahul", AccountType.CHECKING, 0);
        String checkingB = bank.openAccount("Priya", AccountType.CHECKING, 0);

        String savingsA = bank.openAccount("Anita", AccountType.SAVINGS, 200);
        String savingsB = bank.openAccount("Vikram", AccountType.SAVINGS, 500);

        printAccountSummary(bank, checkingA);
        printAccountSummary(bank, checkingB);
        printAccountSummary(bank, savingsA);
        printAccountSummary(bank, savingsB);

        System.out.println("\n===== TRANSACTIONS =====");

        // ---- Transactions (at least 20, including failures) ----
        // We'll count transfers as 2 transactions (out + in) if your Bank.transfer returns both.

        // 1) Deposit valid (CHECKING)
        printTxn(bank.deposit(checkingA, 1000), "1) deposit checkingA 1000");

        // 2) Deposit valid (CHECKING)
        printTxn(bank.deposit(checkingB, 300), "2) deposit checkingB 300");

        // 3) Withdraw valid (CHECKING)
        printTxn(bank.withdraw(checkingA, 100), "3) withdraw checkingA 100");

        // 4) Withdraw invalid - insufficient funds (CHECKING)
        printTxn(bank.withdraw(checkingB, 1000), "4) withdraw checkingB 1000 (should fail)");

        // 5-6) Transfer valid (CHECKING -> CHECKING)
        printTransfer(bank.transfer(checkingA, checkingB, 200), "5-6) transfer checkingA -> checkingB 200");

        // 7-8) Transfer valid (SAVINGS -> SAVINGS)
        printTransfer(bank.transfer(savingsB, savingsA, 250), "7-8) transfer savingsB -> savingsA 250");

        // 9) Savings withdraw invalid - min balance violation
        // savingsA starts 200, then received +250 => 450. Withdrawing 400 would leave 50 (<100) => fail.
        printTxn(bank.withdraw(savingsA, 400), "9) withdraw savingsA 400 (min balance fail)");

        // 10-14) Savings withdrawals within limit (5 max)
        printTxn(bank.withdraw(savingsA, 50), "10) withdraw savingsA 50");
        printTxn(bank.withdraw(savingsA, 50), "11) withdraw savingsA 50");
        printTxn(bank.withdraw(savingsA, 50), "12) withdraw savingsA 50");
        printTxn(bank.withdraw(savingsA, 50), "13) withdraw savingsA 50");
        printTxn(bank.withdraw(savingsA, 50), "14) withdraw savingsA 50");

        // 15) Savings withdrawal invalid - exceeds monthly withdrawal limit
        printTxn(bank.withdraw(savingsA, 10), "15) withdraw savingsA 10 (limit fail)");

        // 16) Transfer invalid - same account
        printTransfer(bank.transfer(checkingA, checkingA, 10), "16) transfer checkingA -> checkingA 10 (should fail)");

        // 17) Deposit invalid (zero)
        printTxn(bank.deposit(checkingA, 0), "17) deposit checkingA 0 (should fail)");

        // 18) Withdraw invalid (negative amount)
        printTxn(bank.withdraw(checkingA, -10), "18) withdraw checkingA -10 (should fail)");

        // 19-? Checking fee demonstration after 10 free monthly transactions
        // Goal: push checkingA above 10 successful monthly transactions and confirm fee applies.
        // checkingA successful so far:
        //   deposit(1), withdraw(3), transfer out(5) => 3 successful
        // We'll do 8 more successful deposits to cross 10 and force fee on the 11th.
        printTxn(bank.deposit(checkingA, 10), "19) deposit checkingA 10");
        printTxn(bank.deposit(checkingA, 10), "20) deposit checkingA 10");
        printTxn(bank.deposit(checkingA, 10), "21) deposit checkingA 10");
        printTxn(bank.deposit(checkingA, 10), "22) deposit checkingA 10");
        printTxn(bank.deposit(checkingA, 10), "23) deposit checkingA 10");
        printTxn(bank.deposit(checkingA, 10), "24) deposit checkingA 10");
        printTxn(bank.deposit(checkingA, 10), "25) deposit checkingA 10");
        // At this point checkingA should have hit 10+ successful transactions.
        // Next successful transaction should charge fee (depending on your exact counting).
        Transaction feeTxn = bank.deposit(checkingA, 10);
        printTxn(feeTxn, "26) deposit checkingA 10 (should apply fee if >10)");

        System.out.println("\n===== APPLY MONTHLY INTEREST (SAVINGS) + RESET COUNTERS =====");
        double beforeSavingsB = bank.getAccount(savingsB).getBalance();
        bank.applyMonthlyInterest();
        double afterSavingsB = bank.getAccount(savingsB).getBalance();
        System.out.println("SavingsB balance before interest: " + formatMoney(beforeSavingsB));
        System.out.println("SavingsB balance after interest:  " + formatMoney(afterSavingsB));

        System.out.println("\n===== TRANSACTION HISTORY FILTER (DATE RANGE) =====");
        LocalDate start = LocalDate.now().minusDays(1);
        LocalDate end = LocalDate.now().plusDays(1);
        List<Transaction> history = bank.getTransactionHistory(checkingA, start, end);
        System.out.println("History for checkingA from " + start + " to " + end + " => " + history.size() + " txns");
        for (Transaction t : history) {
            System.out.println("  " + t);
        }

        System.out.println("\n===== MONTHLY STATEMENTS =====");
        System.out.println("\n--- Statement: checkingA ---");
        System.out.println(bank.generateMonthlyStatement(checkingA));

        System.out.println("\n--- Statement: savingsA ---");
        System.out.println(bank.generateMonthlyStatement(savingsA));

        // Close account test: only if balance is zero
        System.out.println("\n===== CLOSE ACCOUNT RULE =====");
        boolean closeAttempt1 = bank.closeAccount(checkingB);
        System.out.println("Close attempt for checkingB (should fail if balance != 0): " + closeAttempt1);

        // Make checkingB balance zero by withdrawing its current balance (if possible).
        double checkingBBalance = bank.getAccount(checkingB).getBalance();
        if (checkingBBalance > 0) {
            printTxn(bank.withdraw(checkingB, checkingBBalance), "Withdraw all from checkingB to make it 0");
        }

        boolean closeAttempt2 = bank.closeAccount(checkingB);
        System.out.println("Close attempt for checkingB after zeroing balance (should succeed): " + closeAttempt2);

        System.out.println("\n===== FINAL ACCOUNT SUMMARY =====");
        printAccountSummary(bank, checkingA);
        if (safeHasAccount(bank, checkingB)) {
            printAccountSummary(bank, checkingB);
        } else {
            System.out.println("Account checkingB is closed.");
        }
        printAccountSummary(bank, savingsA);
        printAccountSummary(bank, savingsB);

        System.out.println("===== BANK SYSTEM DEMO END =====");
    }

    private static void printTxn(Transaction txn, String label) {
        System.out.println(label);
        System.out.println("  status: " + txn.getStatus()
                + " | amount: " + formatMoney(txn.getAmount())
                + " | before: " + formatMoney(txn.getBalanceBefore())
                + " | after: " + formatMoney(txn.getBalanceAfter())
                + (txn.getFailureReason() != null ? " | reason: " + txn.getFailureReason() : ""));
    }

    private static void printTransfer(List<Transaction> txns, String label) {
        System.out.println(label);

        if (txns == null || txns.isEmpty()) {
            System.out.println("  No transactions returned.");
            return;
        }

        for (int i = 0; i < txns.size(); i++) {
            Transaction t = txns.get(i);
            System.out.println("  part " + (i + 1) + ": " + t.getStatus()
                    + " | before: " + formatMoney(t.getBalanceBefore())
                    + " | after: " + formatMoney(t.getBalanceAfter())
                    + (t.getFailureReason() != null ? " | reason: " + t.getFailureReason() : ""));
        }
    }

    private static void printAccountSummary(Bank bank, String accountNumber) {
        Account acc = bank.getAccount(accountNumber);
        System.out.println("Account => number=" + acc.getAccountNumber()
                + " | name=" + acc.getCustomerName()
                + " | type=" + acc.getAccountType()
                + " | balance=" + formatMoney(acc.getBalance())
                + " | monthlyTxnCount=" + acc.getMonthlyTransactionCount()
                + " | monthlyWithdrawalCount=" + acc.getMonthlyWithdrawalCount());
    }

    private static boolean safeHasAccount(Bank bank, String accountNumber) {
        try {
            bank.getAccount(accountNumber);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    private static String formatMoney(double value) {
        return String.format("$%.2f", value);
    }
}