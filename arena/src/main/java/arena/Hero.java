package arena;

public abstract class Hero {
    private static final int MIN_STAT_VALUE = 1;

    private final String name;
    private final int maxHealth;
    private final int baseAttack;
    private int health;

    protected Hero(String name, int maxHealth, int baseAttack) {
        this.name = name == null || name.isBlank() ? "Безымянный" : name;
        this.maxHealth = positiveStat(maxHealth);
        this.baseAttack = positiveStat(baseAttack);
        this.health = this.maxHealth;
    }

    protected static int positiveStat(int value) {
        return Math.max(MIN_STAT_VALUE, value);
    }

    public String getName() {
        return name;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getBaseAttack() {
        return baseAttack;
    }

    public int getHealth() {
        return health;
    }

    public abstract void attack(Hero target);

    public abstract ActionType makeTurn(Hero target);

    public void takeDamage(int damage) {
        takeDamage((long) damage);
    }

    protected void takeDamage(long damage) {
        takeDirectDamage(damage);
    }

    protected final void takeDirectDamage(long damage) {
        if (damage <= 0 || !isAlive()) {
            return;
        }
        health -= (int) Math.min(health, damage);
        if (health == 0) {
            System.out.println(name + " пал в бою!");
        }
    }

    public void heal(int amount) {
        if (amount > 0) {
            health += Math.min(amount, maxHealth - health);
        }
    }

    public boolean isAlive() {
        return health > 0;
    }

    @Override
    public String toString() {
        return name + " — здоровье " + health + "/" + maxHealth;
    }
}
