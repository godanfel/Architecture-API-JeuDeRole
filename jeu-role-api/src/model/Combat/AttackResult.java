package model.Combat;

public class AttackResult {

    private final int attackRoll;
    private final int armorClass;
    private final int damage;
    private final boolean hit;
    private final boolean critical;

    public AttackResult(
            int attackRoll,
            int armorClass,
            int damage,
            boolean hit,
            boolean critical
    ) {
        this.attackRoll = attackRoll;
        this.armorClass = armorClass;
        this.damage = damage;
        this.hit = hit;
        this.critical = critical;
    }

    public int attackRoll() {
        return attackRoll;
    }

    public int armorClass() {
        return armorClass;
    }

    public int damage() {
        return damage;
    }

    public boolean hit() {
        return hit;
    }

    public boolean critical() {
        return critical;
    }
}