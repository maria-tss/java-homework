package arena;

public class Arena {
    private static final int MAX_ROUNDS_WITHOUT_PROGRESS = 100;

    private final Hero fighter1;
    private final Hero fighter2;
    private int roundCounter;

    public Arena(Hero fighter1, Hero fighter2) {
        this.fighter1 = fighter1;
        this.fighter2 = fighter2;
    }

    public void startTournament() {
        if (fighter1 == null || fighter2 == null || fighter1 == fighter2) {
            System.out.println("Для боя нужны два бойца.");
            return;
        }

        int lowestHealth1 = fighter1.getHealth();
        int lowestHealth2 = fighter2.getHealth();
        int roundsWithoutProgress = 0;

        while (fighter1.isAlive() && fighter2.isAlive()) {
            roundCounter++;
            System.out.println("\nРаунд " + roundCounter);

            boolean fighter1Starts = Math.random() < 0.5;
            Hero attacker = fighter1Starts ? fighter1 : fighter2;
            Hero defender = fighter1Starts ? fighter2 : fighter1;

            playTurn(attacker, defender);
            if (!defender.isAlive()) {
                break;
            }

            playTurn(defender, attacker);
            System.out.println(fighter1);
            System.out.println(fighter2);

            if (fighter1.getHealth() < lowestHealth1 || fighter2.getHealth() < lowestHealth2) {
                lowestHealth1 = Math.min(lowestHealth1, fighter1.getHealth());
                lowestHealth2 = Math.min(lowestHealth2, fighter2.getHealth());
                roundsWithoutProgress = 0;
            } else if (++roundsWithoutProgress == MAX_ROUNDS_WITHOUT_PROGRESS) {
                System.out.println("Ничья: " + MAX_ROUNDS_WITHOUT_PROGRESS
                        + " раундов без нового минимума здоровья у обоих бойцов.");
                return;
            }
        }

        if (fighter1.isAlive()) {
            System.out.println("Победитель: " + fighter1.getName() + "!");
        } else if (fighter2.isAlive()) {
            System.out.println("Победитель: " + fighter2.getName() + "!");
        } else {
            System.out.println("Оба бойца пали.");
        }
    }

    private void playTurn(Hero attacker, Hero defender) {
        ActionType action = attacker.makeTurn(defender);
        System.out.println("Игрок " + attacker.getName() + " совершил действие: " + action.getDescription());
    }
}
