package atm;

import java.math.BigDecimal;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Account account = new Account(12345, 999, new BigDecimal("10000.00"), BankType.AUM);
        Scanner scanner = new Scanner(System.in);
        System.out.println("Добро пожаловать!");
        System.out.println("Введите номер карты:");
        if (!scanner.hasNextInt()) {
            System.out.println("Ошибка доступа.");
            return;
        }
        int cardNumber = scanner.nextInt();

        System.out.println("Введите ПИН-код:");
        if (!scanner.hasNextInt()) {
            System.out.println("Ошибка доступа.");
            return;
        }
        int pin = scanner.nextInt();
        if (cardNumber != account.getCardNumber() || pin != account.getPin()) {
            System.out.println("Ошибка доступа.");
            return;
        }

        CashMachine cashMachine = new CashMachine();
        System.out.println("Введите сумму внесения:");
        BigDecimal depositAmount = readAmount(scanner);
        account.balance = cashMachine.deposit(account.getBalance(), depositAmount);
        System.out.println(account);

        System.out.println("Введите сумму снятия:");
        BigDecimal withdrawalAmount = readAmount(scanner);
        account.balance = cashMachine.withdraw(
                account.getBalance(), withdrawalAmount, account.getBankType());
        System.out.println(account);
    }

    private static BigDecimal readAmount(Scanner scanner) {
        if (!scanner.hasNext()) {
            return null;
        }
        String input = scanner.next();
        if (!input.matches("[+-]?[0-9]++([.,][0-9]++)?")) {
            System.out.println("Некорректная сумма.");
            return null;
        }
        return new BigDecimal(input.replace(',', '.'));
    }
}
