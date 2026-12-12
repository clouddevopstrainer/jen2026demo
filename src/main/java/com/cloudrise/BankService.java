package com.cloudrise;
public class BankService {
    public long deposit(long balance, long amount) {
        if (amount <= 0) throw new IllegalArgumentException("Invalid amount");
        return Math.addExact(balance, amount);
    }
    public long withdraw(long balance, long amount) {
        if (amount <= 0 || amount > balance) throw new IllegalArgumentException("Invalid withdrawal");
        return balance - amount;
    }
}
