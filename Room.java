/**
 * Room.java
 * Represents a single room/location on the space station.
 * Each room has an enemy and an item the player can interact with.
 */
public class Room {
    private String name;
    private Enemy enemy;
    private Item item;
    private boolean visited;

    public Room(String name, Enemy enemy, Item item) {
        this.name = name;
        this.enemy = enemy;
        this.item = item;
        this.visited = false;
    }

    // Returns true if room is "cleared" (enemy defeated or no enemy)
    public boolean isCleared() {
        return enemy == null || enemy.isDefeated();
    }

    public String getName()        { return name; }
    public Enemy getEnemy()        { return enemy; }
    public Item getItem()          { return item; }
    public boolean isVisited()     { return visited; }
    public void markVisited()      { this.visited = true; }
    public void removeItem()       { this.item = null; }

    @Override
    public String toString() {
        String enemyStatus = (enemy == null || enemy.isDefeated())
            ? "  [No threats detected]"
            : "  [THREAT] " + enemy.getName() + " — HP: " + enemy.getHealth();
        String itemStatus = (item == null)
            ? "  [No items]"
            : "  [ITEM] " + item.getName();
        return "=== " + name.toUpperCase() + " ===" + "\n" + enemyStatus + "\n" + itemStatus;
    }
}
