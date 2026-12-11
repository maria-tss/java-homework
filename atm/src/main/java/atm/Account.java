package atm;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Account {
    public final int cardNumber;
    public final int pin;
    public BigDecimal balance;
    public final BankType bankType;

    public Account(int cardNumber, int pin, BigDecimal balance, BankType bankType) {
        this.cardNumber = cardNumber >= 10000 && cardNumber <= 99999 ? cardNumber : 10000;
        this.pin = pin >= 100 && pin <= 999 ? pin : 100;
        this.balance = balance == null || balance.signum() < 0
                ? new BigDecimal("0.00")
                : balance.setScale(2, RoundingMode.HALF_UP);
        this.bankType = bankType == null ? BankType.NEO : bankType;
    }

    public int getCardNumber() {
        return cardNumber;
    }

    public int getPin() {
        return pin;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public BankType getBankType() {
        return bankType;
    }

    @Override
    public String toString() {
        return bankType.getName() + " Карта: " + cardNumber
                + ", Баланс: " + balance.toPlainString() + " руб.";
    }
}
