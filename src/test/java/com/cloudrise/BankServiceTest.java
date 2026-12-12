package com.cloudrise;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class BankServiceTest {
    private final BankService bank = new BankService();
    @Test void deposit() { assertEquals(125000, bank.deposit(100000,25000)); }
    @Test void invalidDeposit() { assertThrows(IllegalArgumentException.class, () -> bank.deposit(100,0)); }
    @Test void withdraw() { assertEquals(120000, bank.withdraw(125000,5000)); }
    @Test void invalidWithdrawal() { assertThrows(IllegalArgumentException.class, () -> bank.withdraw(100,0)); }
    @Test void insufficientFunds() { assertThrows(IllegalArgumentException.class, () -> bank.withdraw(100,101)); }
}
