/**
 * Item.java
 * Represents a collectible item found in a room.
 * Items can heal the player, boost damage, or provide a shield.
 */
public class Item {
    public enum Effect { HEAL, DAMAGE_BOOST, SHIELD }

    private String name;
    private Effect effect;
    private int value;

    public Item(String name, Effect effect, int value) {
        this.name   = name;
        this.effect = effect;
        this.value  = value;
    }

    public String getName()  { return name; }
    public Effect getEffect(){ return effect; }
    public int getValue()    { return value; }

    public String getEffectDescription() {
        switch (effect) {
            case HEAL:         return "Restores " + value + " HP";
            case DAMAGE_BOOST: return "+" + value + " damage per attack";
            case SHIELD:       return "Absorbs " + value + " damage";
            default:           return "Unknown effect";
        }
    }

    @Override
    public String toString() {
        return name + " (" + getEffectDescription() + ")";
    }
}
