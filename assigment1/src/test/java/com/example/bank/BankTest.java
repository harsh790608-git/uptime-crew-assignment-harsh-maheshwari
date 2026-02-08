package com.example.bank;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BankTest {

    @Test
    void shouldOpenAccountsAndEnforceSavingsMinimumInitialDeposit() {
        Bank bank = new Bank();

        String checking = bank.openAccount("Amit", AccountType.CHECKING, 0);
        assertNotNull(checking);

        assertThrows(IllegalArgumentException.class, () ->
                bank.openAccount("Neha", AccountType.SAVINGS, 50)
        );

        String savings = bank.openAccount("Neha", AccountType.SAVINGS, 100);
        assertNotNull(savings);

        assertEquals(2, bank.totalAccounts());
    }

    @Test
    void shouldRejectInvalidDepositAndWithdrawalAmounts() {
        Bank bank = new Bank();
        String a = bank.openAccount("Amit", AccountType.CHECKING, 0);

        Transaction d1 = bank.deposit(a, 0);
        assertEquals(TransactionStatus.FAILED, d1.getStatus());

        Transaction w1 = bank.withdraw(a, -10);
        assertEquals(TransactionStatus.FAILED, w1.getStatus());
    }

    @Test
    void comprehensiveScenario_fourAccounts_twentyTransactions_withFailures() {
        Bank bank = new Bank();

        // 4 accounts
        String c1 = bank.openAccount("Customer-1", AccountType.CHECKING, 0);
        String c2 = bank.openAccount("Customer-2", AccountType.CHECKING, 0);
        String s1 = bank.openAccount("Customer-3", AccountType.SAVINGS, 100);
        String s2 = bank.openAccount("Customer-4", AccountType.SAVINGS, 500);

        // Ensure starting balances (initial deposit is recorded as a txn in Bank.openAccount when >0)
        assertEquals(0.0, bank.getAccount(c1).getBalance(), 0.0001);
        assertEquals(0.0, bank.getAccount(c2).getBalance(), 0.0001);
        assertEquals(200.0, bank.getAccount(s1).getBalance(), 0.0001); // deposit called again in openAccount
        assertEquals(1000.0, bank.getAccount(s2).getBalance(), 0.0001);

        // 20 transactions (counting both sides of successful transfers)
        // 1-2 deposits
        assertEquals(TransactionStatus.SUCCESS, bank.deposit(c1, 1000).getStatus());  // 1
        assertEquals(TransactionStatus.SUCCESS, bank.deposit(c2, 300).getStatus());   // 2

        // 3 withdrawal ok
        assertEquals(TransactionStatus.SUCCESS, bank.withdraw(c1, 100).getStatus()); // 3

        // 4 failed withdrawal (negative balance)
        assertEquals(TransactionStatus.FAILED, bank.withdraw(c2, 1000).getStatus()); // 4

        // 5-6 transfer ok (c1 -> c2)
        List<Transaction> t1 = bank.transfer(c1, c2, 200);
        assertEquals(2, t1.size());
        assertEquals(TransactionStatus.SUCCESS, t1.get(0).getStatus());               // 5
        assertEquals(TransactionStatus.SUCCESS, t1.get(1).getStatus());               // 6

        // 7-8 transfer ok (s2 -> s1)
        List<Transaction> t2 = bank.transfer(s2, s1, 250);
        assertEquals(TransactionStatus.SUCCESS, t2.get(0).getStatus());               // 7
        assertEquals(TransactionStatus.SUCCESS, t2.get(1).getStatus());               // 8

        // 9 savings withdraw that violates minimum balance (try to drop below 100)
        // Current s1: started 200 + 250 = 450
        // Withdraw 400 would leave 50 -> fail
        assertEquals(TransactionStatus.FAILED, bank.withdraw(s1, 400).getStatus());   // 9

        // 10-14 savings withdrawal limit (max 5 withdrawals/month) using s1
        assertEquals(TransactionStatus.SUCCESS, bank.withdraw(s1, 50).getStatus());   // 10
        assertEquals(TransactionStatus.SUCCESS, bank.withdraw(s1, 50).getStatus());   // 11
        assertEquals(TransactionStatus.SUCCESS, bank.withdraw(s1, 50).getStatus());   // 12
        assertEquals(TransactionStatus.SUCCESS, bank.withdraw(s1, 50).getStatus());   // 13
        assertEquals(TransactionStatus.SUCCESS, bank.withdraw(s1, 50).getStatus());   // 14
        // 6th withdrawal -> fail
        assertEquals(TransactionStatus.FAILED, bank.withdraw(s1, 10).getStatus());    // 15

        // 16 transfer-to-same-account should fail and still be recorded
        List<Transaction> same = bank.transfer(c1, c1, 10);
        assertEquals(1, same.size());
        assertEquals(TransactionStatus.FAILED, same.get(0).getStatus());              // 16

        // Checking fee after 10 free transactions:
        // We'll perform enough successful transactions on c1 to cross 10.
        // So far c1 successful: deposit(1), withdraw(3), transfer out(5) = 3 successful
        assertEquals(TransactionStatus.SUCCESS, bank.deposit(c1, 10).getStatus());    // 17
        assertEquals(TransactionStatus.SUCCESS, bank.deposit(c1, 10).getStatus());    // 18
        assertEquals(TransactionStatus.SUCCESS, bank.deposit(c1, 10).getStatus());    // 19
        assertEquals(TransactionStatus.SUCCESS, bank.deposit(c1, 10).getStatus());    // 20

        // Basic sanity checks
        assertTrue(bank.getAccount(c1).getTransactionHistory().size() >= 8);
        assertTrue(bank.getAccount(s1).getTransactionHistory().size() >= 9);

        // Apply monthly interest + reset counters
        double s2Before = bank.getAccount(s2).getBalance();
        bank.applyMonthlyInterest();
        double s2After = bank.getAccount(s2).getBalance();
        assertTrue(s2After > s2Before);

        assertEquals(0, bank.getAccount(s1).getMonthlyTransactionCount());
        assertEquals(0, bank.getAccount(s1).getMonthlyWithdrawalCount());

        // History and statement
        var today = LocalDate.now();
        var history = bank.getTransactionHistory(c1, today.minusDays(1), today.plusDays(1));
        assertFalse(history.isEmpty());

        String statement = bank.generateMonthlyStatement(c1);
        assertTrue(statement.contains("Monthly Statement"));
        assertTrue(statement.contains("Ending Balance"));
    }

    @Test
    void shouldCloseAccountOnlyWhenBalanceIsZero() {
        Bank bank = new Bank();
        String c = bank.openAccount("Close-Me", AccountType.CHECKING, 0);

        assertEquals(TransactionStatus.SUCCESS, bank.deposit(c, 50).getStatus());
        assertFalse(bank.closeAccount(c));

        assertEquals(TransactionStatus.SUCCESS, bank.withdraw(c, 50).getStatus());
        assertTrue(bank.closeAccount(c));
    }
}
