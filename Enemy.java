/**
 * Enemy.java
 * Represents a hostile entity the player can fight.
 * Enemies deal random damage within a range each turn.
 */
public class Enemy {
    private String name;
    private int health;
    private int maxHealth;
    private int minDamage;
    private int maxDamage;

    public Enemy(String name, int health) {
        this.name = name;
        this.health = health;
        this.maxHealth = health;
        // Damage scales with enemy's max health (tougher enemies hit harder)
        this.minDamage = Math.max(5, health / 10);
        this.maxDamage = Math.max(15, health / 4);
    }

    // Returns damage dealt this turn (random within range)
    public int attack() {
        return minDamage + (int)(Math.random() * (maxDamage - minDamage + 1));
    }

    public void takeDamage(int damage) {
        health -= damage;
        if (health < 0) health = 0;
    }

    public boolean isDefeated() { return health <= 0; }

    public String getName()     { return name; }
    public int getHealth()      { return health; }
    public int getMaxHealth()   { return maxHealth; }

    @Override
    public String toString() {
        return name + " [HP: " + health + "/" + maxHealth + "]";
    }
}
