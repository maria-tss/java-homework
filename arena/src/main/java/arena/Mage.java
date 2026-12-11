package arena;

public class Mage extends Hero implements Castable, Restable {
    private static final int SHOT_COST = 10;
    private static final int FIREBALL_COST = 25;

    private final int maxMana;
    private int mana;

    public Mage(String name, int maxHealth, int baseAttack, int maxMana) {
        super(name, maxHealth, baseAttack);
        this.maxMana = positiveStat(maxMana);
        this.mana = this.maxMana;
    }

    @Override
    public void attack(Hero target) {
        if (target == null) {
            return;
        }
        if (mana >= SHOT_COST) {
            mana -= SHOT_COST;
            long damage = getBaseAttack() * 2L;
            System.out.println(getName() + " делает магический выстрел: " + damage + " урона до учёта брони.");
            target.takeDamage(damage);
        } else {
            int damage = getBaseAttack() / 2;
            int previousMana = mana;
            mana = Math.min(maxMana, mana + 5);
            System.out.println(getName() + " бьёт посохом: " + damage + " урона до учёта брони, "
                    + (mana - previousMana) + " маны восстановлено.");
            target.takeDamage(damage);
        }
    }

    @Override
    public ActionType makeTurn(Hero target) {
        if (canCast()) {
            castSpecialSkill(target);
            return ActionType.SPECIAL_SKILL;
        }
        if (needsRest()) {
            rest();
            return ActionType.REST;
        }
        attack(target);
        return ActionType.BASE_ATTACK;
    }

    @Override
    public boolean canCast() {
        return mana >= FIREBALL_COST;
    }

    @Override
    public void castSpecialSkill(Hero target) {
        if (!canCast()) {
            System.out.println("Заклинание сорвалось: не хватает маны.");
            return;
        }
        if (target == null) {
            return;
        }
        mana -= FIREBALL_COST;
        long damage = getBaseAttack() * 3L;
        System.out.println(getName() + " запускает огненную глыбу: " + damage + " урона до учёта брони.");
        target.takeDamage(damage);
    }

    @Override
    public boolean needsRest() {
        return mana == 0 || getHealth() * 100L < getMaxHealth() * 30L;
    }

    @Override
    public void rest() {
        int previousHealth = getHealth();
        mana = maxMana;
        heal(getBaseAttack());
        System.out.println(getName() + " медитирует, полностью восстанавливает ману и получает "
                + (getHealth() - previousHealth) + " здоровья.");
    }

    @Override
    public String toString() {
        return super.toString() + ", мана " + mana + "/" + maxMana;
    }
}
