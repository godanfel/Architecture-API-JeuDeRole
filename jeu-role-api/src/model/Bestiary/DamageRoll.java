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
        return dice.roll(numberOfDice, sides) + bonus;
    }
}
