package model.Combat;

/**
 * Un participant qui peut être enragé (Story 3) : +2 à ses jets d'attaque pendant
 * 3 de ses tours. Le bonus ne s'applique pas aux dégâts et ne se cumule pas.
 */
public interface Enrageable extends Fighter {

    int RAGE_ATTACK_BONUS = 2;
    int RAGE_DURATION_IN_TURNS = 3;

    boolean isEnraged();

    void enrage();

    /** Retire l'enragement, par exemple à la fin du combat. */
    void calmDown();
}
