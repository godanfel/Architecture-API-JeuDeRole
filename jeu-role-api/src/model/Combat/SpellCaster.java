package model.Combat;

public interface SpellCaster {

    void spendMagic(int amount);

    /** Vrai si la classe du lanceur donne accès à ce sort (§12). */
    boolean knows(Spell spell);
}
