package arena;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Hero fighter1 = readHero(scanner, 1);
        if (fighter1 == null) {
            System.out.println("Ввод завершён.");
            return;
        }
        Hero fighter2 = readHero(scanner, 2);
        if (fighter2 == null) {
            System.out.println("Ввод завершён.");
            return;
        }

        Arena arena = new Arena(fighter1, fighter2);
        arena.startTournament();
    }

    private static Hero readHero(Scanner scanner, int number) {
        System.out.println("Боец " + number);
        int type = readNumber(scanner, "Введите тип (1 — воин, 2 — маг):", 2);
        if (type == 0) {
            return null;
        }
        System.out.println("Введите имя:");
        if (!scanner.hasNextLine()) {
            return null;
        }
        String name = scanner.nextLine().trim();
        int health = readNumber(scanner, "Введите максимальное здоровье:", Integer.MAX_VALUE);
        if (health == 0) {
            return null;
        }
        int attack = readNumber(scanner, "Введите базовую атаку:", Integer.MAX_VALUE);
        if (attack == 0) {
            return null;
        }

        if (type == 1) {
            int armor = readNumber(scanner, "Введите броню:", Integer.MAX_VALUE);
            return armor == 0 ? null : new Warrior(name, health, attack, armor);
        }
        int mana = readNumber(scanner, "Введите максимальный запас маны:", Integer.MAX_VALUE);
        return mana == 0 ? null : new Mage(name, health, attack, mana);
    }

    private static int readNumber(Scanner scanner, String prompt, int max) {
        System.out.println(prompt);
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= 1 && value <= max) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // Просим повторить ввод ниже.
            }
            System.out.println("Введите целое число от 1 до " + max + ".");
        }
        return 0;
    }
}
