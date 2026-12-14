package model.Bestiary;

import model.Combat.DiceRoller;
import model.Exceptions.CreatureDefinitionInvalidException;

/** Dégâts d'une créature : {@code numberOfDice}d{@code sides} + {@code bonus}. Ex. 1d6 + 1. */
public record DamageRoll(int numberOfDice, int sides, int bonus) {

    public DamageRoll {
        if (numberOfDice < 1 || sides < 2) {
            throw new CreatureDefinitionInvalidException(
                    "Les dégâts doivent avoir au moins 1 dé de 2 faces.");
        }
    }

    public int roll(DiceRoller dice) {
        return roll(dice, false);
    }

    /** Un coup critique double le nombre de dés ; le bonus fixe ne change pas (§11). */
    public int roll(DiceRoller dice, boolean critical) {
        int dicesToRoll = critical ? numberOfDice * 2 : numberOfDice;
        return dice.roll(dicesToRoll, sides) + bonus;
    }
}
