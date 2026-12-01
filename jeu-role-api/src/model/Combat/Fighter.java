package model.Combat;

public interface Fighter {

    String name();

    int currentHealth();

    int armorClass();

    int initiativeBonus();

    int attackBonus();

    boolean isOutOfCombat();

    void takeDamage(int damage);

    int abilityModifier(Ability ability);

    void defend();

    void removeDefenseBonus();
}