package model.Combat;

/** Un participant que les sorts de soutien peuvent viser : soin et Bénédiction (§12). */
public interface Ally extends Fighter {

    void heal(int amount);

    /** Bénédiction : +1 CA jusqu'à la fin de son prochain tour (§12, §13). */
    void bless();
}
