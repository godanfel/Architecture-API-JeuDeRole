package model.Combat;

import model.Dice.DiceRoller;

/** Ce que sait faire une créature qui attaque : des dégâts fixes, sans caractéristiques (§9 et §11). */
public interface CreatureAttack {

    /** Dégâts de l'attaque ; un coup critique double le nombre de dés mais pas le bonus fixe. */
    int rollDamage(DiceRoller dice, boolean critical);
}
