package atm;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CashMachine implements WithdrawalOperations, DepositOperations {
    @Override
    public BigDecimal deposit(BigDecimal balance, BigDecimal amount) {
        if (balance == null) {
            balance = new BigDecimal("0.00");
        }
        if (amount == null || amount.signum() <= 0) {
            return balance;
        }
        return balance.add(amount).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal withdraw(BigDecimal balance, BigDecimal amount, BankType bankType) {
        if (balance == null) {
            balance = new BigDecimal("0.00");
        }
        if (amount == null || amount.signum() <= 0) {
            return balance;
        }
        BigDecimal total = amount.add(applyCommission(amount, bankType));
        if (total.compareTo(balance) > 0) {
            System.out.println("Недостаточно средств.");
            return balance;
        }
        return balance.subtract(total).setScale(2, RoundingMode.HALF_UP);
    }
}
