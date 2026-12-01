package model.Combat;

public enum Weapon {

    LONG_SWORD(1, 8, Ability.FORCE),
    AXE(1, 10, Ability.FORCE),
    MACE(1, 6, Ability.FORCE),
    DAGGER(1, 4, Ability.DEXTERITE),
    BOW(1, 8, Ability.DEXTERITE),
    STAFF(1, 6, Ability.FORCE);

    private final int numberOfDice;
    private final int diceSides;
    private final Ability ability;

    Weapon(int numberOfDice, int diceSides, Ability ability) {
        this.numberOfDice = numberOfDice;
        this.diceSides = diceSides;
        this.ability = ability;
    }

    public int numberOfDice() {
        return numberOfDice;
    }

    public int diceSides() {
        return diceSides;
    }

    public Ability ability() {
        return ability;
    }
}