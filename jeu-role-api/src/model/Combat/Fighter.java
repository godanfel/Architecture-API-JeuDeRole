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

    /** Début de son tour : la défense prend fin (§11). */
    default void startTurn() {
        removeDefenseBonus();
    }

    /** Fin de son tour : les effets qui durent « jusqu'à la fin du prochain tour » prennent fin. */
    default void endTurn() {
    }
}