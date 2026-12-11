package arena;

public class Warrior extends Hero implements Castable, Restable {
    private final int armor;

    public Warrior(String name, int maxHealth, int baseAttack, int armor) {
        super(name, maxHealth, baseAttack);
        this.armor = positiveStat(armor);
    }

    @Override
    public void takeDamage(int damage) {
        takeDamage((long) damage);
    }

    @Override
    protected void takeDamage(long damage) {
        if (damage > 0) {
            super.takeDamage(Math.max(1, damage - armor));
        }
    }

    @Override
    public void attack(Hero target) {
        if (target == null) {
            return;
        }
        System.out.println(getName() + " атакует мечом: " + getBaseAttack() + " урона до учёта брони.");
        target.takeDamage(getBaseAttack());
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
        return getHealth() * 2L < getMaxHealth();
    }

    @Override
    public void castSpecialSkill(Hero target) {
        if (!canCast()) {
            System.out.println("Воин попытался ударить щитом, но потерял равновесие!");
            return;
        }
        if (target == null) {
            return;
        }
        long damage = getBaseAttack() + armor * 2L;
        System.out.println(getName() + " бьёт щитом: " + damage + " чистого урона.");
        target.takeDirectDamage(damage);
    }

    @Override
    public boolean needsRest() {
        return getHealth() * 100L < getMaxHealth() * 15L;
    }

    @Override
    public void rest() {
        int previousHealth = getHealth();
        heal((int) Math.min(armor * 2L, getMaxHealth() - previousHealth));
        System.out.println(getName() + " использует второе дыхание и восстанавливает "
                + (getHealth() - previousHealth) + " здоровья.");
    }

    @Override
    public String toString() {
        return super.toString() + ", броня " + armor;
    }
}
