
package semester1.practice13.homework;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

abstract class Account {
    private String iban;
    private String owner;
    protected double balance;

    public Account(String iban, String owner, double initialBalance) {
        this.iban = iban;
        this.owner = owner;
        this.balance = initialBalance;
    }

    public String getIban() {
        return iban;
    }

    public String getOwner() {
        return owner;
    }

    public double getBalance() {
        return balance;
    }

    public boolean deposit(double amount) {
        if (amount <= 0) {
            return false;
        }

        balance += amount;
        return true;
    }

    public abstract boolean withdraw(double amount);

    public abstract String getAccountType();
}

class StandardAccount extends Account {
    public StandardAccount(String iban, String owner, double balance) {
        super(iban, owner, balance);
    }

    @Override
    public boolean withdraw(double amount) {
        double total = amount * 1.01;

        if (amount > 0 && balance >= total) {
            balance -= total;
            return true;
        }

        return false;
    }

    @Override
    public String getAccountType() {
        return "Standard";
    }
}

class SavingsAccount extends Account {
    public SavingsAccount(String iban, String owner, double balance) {
        super(iban, owner, balance);
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount > 0 && balance - amount >= 1000.0) {
            balance -= amount;
            return true;
        }

        return false;
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }
}

class Bank {
    private HashMap<String, Account> accounts = new HashMap<>();
    private HashMap<String, Integer> txCountByIban = new HashMap<>();

    public boolean openAccount(Account acc) {
        if (acc == null || accounts.containsKey(acc.getIban())) {
            return false;
        }

        accounts.put(acc.getIban(), acc);
        txCountByIban.put(acc.getIban(), 0);

        return true;
    }

    public boolean transfer(String fromIban, String toIban, double amount) {
        if (!accounts.containsKey(fromIban)
                || !accounts.containsKey(toIban)
                || fromIban.equals(toIban)) {
            return false;
        }

        Account from = accounts.get(fromIban);
        Account to = accounts.get(toIban);

        if (from.withdraw(amount)) {
            to.deposit(amount);

            txCountByIban.put(fromIban,
                    txCountByIban.getOrDefault(fromIban, 0) + 1);

            txCountByIban.put(toIban,
                    txCountByIban.getOrDefault(toIban, 0) + 1);

            return true;
        }

        return false;
    }

    public int closeZeroBalanceAccounts() {
        Iterator<Map.Entry<String, Account>> it =
                accounts.entrySet().iterator();

        int removed = 0;

        while (it.hasNext()) {
            Map.Entry<String, Account> entry = it.next();

            if (entry.getValue().getBalance() == 0.0) {
                txCountByIban.remove(entry.getKey());
                it.remove();
                removed++;
            }
        }

        return removed;
    }

    public HashMap<String, Double> getBalanceByOwner() {
        HashMap<String, Double> result = new HashMap<>();

        for (Account account : accounts.values()) {
            String owner = account.getOwner();
            double balance = account.getBalance();

            result.put(owner,
                    result.getOrDefault(owner, 0.0) + balance);
        }

        return result;
    }

    public HashMap<String, Integer> getTxCountsCopy() {
        return new HashMap<>(txCountByIban);
    }

    public void printAccounts() {
        for (Map.Entry<String, Account> entry : accounts.entrySet()) {
            Account account = entry.getValue();

            System.out.println("  " + account.getIban() +
                    " [" + account.getAccountType() +
                    " | " + account.getOwner() + "]: " +
                    account.getBalance() + " грн | Операцій: " +
                    txCountByIban.getOrDefault(account.getIban(), 0));
        }
    }

    public double getTotalBalance() {
        double total = 0;

        for (Account account : accounts.values()) {
            total += account.getBalance();
        }

        return total;
    }
}

public class Task4BankAccountHub {
    public static void main(String[] args) {
        Bank bank = new Bank();

        bank.openAccount(
                new StandardAccount("UA-01", "Ірина", 5050.0));

        bank.openAccount(
                new SavingsAccount("UA-02", "Ірина", 3000.0));

        bank.openAccount(
                new StandardAccount("UA-03", "Богдан", 2000.0));

        bank.openAccount(
                new StandardAccount("UA-04", "Олег", 0.0));

        System.out.println("================ БАНКІВСЬКА СИСТЕМА ================");

        System.out.println("\n--- Виконання переказів ---");

        if (bank.transfer("UA-01", "UA-03", 1000.0)) {
            System.out.println("Переказ UA-01 -> UA-03 на 1000.00 грн виконано.");
        }

        if (!bank.transfer("UA-02", "UA-03", 2500.0)) {
            System.out.println("Відхилено переказ UA-02 -> UA-03: " +
                    "порушення мінімального залишку 1000.00 грн.");
        }

        if (bank.transfer("UA-02", "UA-01", 1500.0)) {
            System.out.println("Переказ UA-02 -> UA-01 на 1500.00 грн виконано.");
        }

        System.out.println("\n--- Закриття порожніх рахунків ---");

        int closed = bank.closeZeroBalanceAccounts();

        System.out.println("Закрито рахунків: " + closed);

        System.out.println("\n--- Активні рахунки ---");

        bank.printAccounts();

        System.out.println("\n--- Сумарний капітал по власниках ---");

        HashMap<String, Double> balances = bank.getBalanceByOwner();

        for (Map.Entry<String, Double> entry : balances.entrySet()) {
            System.out.println(entry.getKey() + ": " +
                    entry.getValue() + " грн");
        }

        System.out.println("Загальний фонд банку: " +
                bank.getTotalBalance() + " грн");

        System.out.println("\n--- Лічильники операцій ---");
        System.out.println(bank.getTxCountsCopy());

        System.out.println("=====================================================");
    }
}

