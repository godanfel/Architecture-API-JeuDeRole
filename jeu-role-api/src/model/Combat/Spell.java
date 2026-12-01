package model.Combat;

public enum Spell {

    MAGIC_MISSILE(2),
    FIREBALL(4),
    HEAL(3),
    BLESSING(4);

    private final int magicCost;

    Spell(int magicCost) {
        this.magicCost = magicCost;
    }

    public int magicCost() {
        return magicCost;
    }
}