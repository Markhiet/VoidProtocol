import java.util.ArrayList;

/**
 * Player.java
 * Represents the player character. Tracks health, score,
 * inventory (ArrayList of Items), damage bonus, and shield.
 */
public class Player {
    private String name;
    private int health;
    private int maxHealth;
    private int score;
    private int damageBonus;
    private int shield;
    private int roomsExplored;
    private int enemiesDefeated;
    private ArrayList<Item> inventory;

    private static final int BASE_MIN_DAMAGE = 10;
    private static final int BASE_MAX_DAMAGE = 25;

    public Player(String name) {
        this.name            = name;
        this.health          = 100;
        this.maxHealth       = 100;
        this.score           = 0;
        this.damageBonus     = 0;
        this.shield          = 0;
        this.roomsExplored   = 0;
        this.enemiesDefeated = 0;
        this.inventory       = new ArrayList<>();
    }

    // Returns damage dealt this turn (base random + any damage bonus from items)
    public int attack() {
        int base = BASE_MIN_DAMAGE + (int)(Math.random() * (BASE_MAX_DAMAGE - BASE_MIN_DAMAGE + 1));
        return base + damageBonus;
    }

    // Takes damage, reduced by shield if active
    public void takeDamage(int damage) {
        int absorbed = Math.min(shield, damage);
        shield -= absorbed;
        damage -= absorbed;
        health -= damage;
        if (health < 0) health = 0;
    }

    // Applies an item's effect to the player
    public void applyItem(Item item) {
        switch (item.getEffect()) {
            case HEAL:
                int healed = Math.min(item.getValue(), maxHealth - health);
                health += healed;
                System.out.println("  >> Restored " + healed + " HP. Current HP: " + health);
                break;
            case DAMAGE_BOOST:
                damageBonus += item.getValue();
                System.out.println("  >> Damage increased by " + item.getValue()
                    + ". Total bonus: +" + damageBonus);
                break;
            case SHIELD:
                shield += item.getValue();
                System.out.println("  >> Shield charged to " + shield + " HP.");
                break;
        }
        inventory.add(item);
        score += 50;
    }

    public boolean isAlive()            { return health > 0; }
    public void addScore(int points)    { score += points; }
    public void incrementRooms()        { roomsExplored++; }
    public void incrementEnemies()      { enemiesDefeated++; }

    // Getters
    public String getName()             { return name; }
    public int getHealth()              { return health; }
    public int getMaxHealth()           { return maxHealth; }
    public int getScore()               { return score; }
    public int getDamageBonus()         { return damageBonus; }
    public int getShield()              { return shield; }
    public int getRoomsExplored()       { return roomsExplored; }
    public int getEnemiesDefeated()     { return enemiesDefeated; }
    public ArrayList<Item> getInventory() { return inventory; }

    public String getStatusBar() {
        String inv = inventory.isEmpty() ? "Empty" : "";
        for (int i = 0; i < inventory.size(); i++) {
            inv += inventory.get(i).getName();
            if (i < inventory.size() - 1) inv += ", ";
        }
        return String.format(
            "[ %s | HP: %d/%d | Shield: %d | DMG Bonus: +%d | Score: %d | Inventory: %s ]",
            name, health, maxHealth, shield, damageBonus, score, inv
        );
    }
}
