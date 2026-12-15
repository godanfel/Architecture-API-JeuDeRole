package model.Combat;

import model.Dice.DiceRoller;

/** Dés à résultats connus d'avance (§13) : renvoie les valeurs dans l'ordre. */
public final class SequenceDice implements DiceRoller {

    private final int[] values;
    private int next;

    public SequenceDice(int... values) {
        this.values = values;
    }

    @Override
    public int roll(int sides) {
        return values[next++];
    }
}
