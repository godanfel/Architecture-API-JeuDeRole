package model.Combat;

import model.Exceptions.CombatInvalidException;

public class TemporaryEffect {

    private final EffectType type;
    private int remainingTurns;
    private final int armorBonus;

    public TemporaryEffect(
            EffectType type,
            int remainingTurns,
            int armorBonus
    ) {
        if (remainingTurns < 1) {
            throw new CombatInvalidException(
                    "La durée doit être positive."
            );
        }

        this.type = type;
        this.remainingTurns = remainingTurns;
        this.armorBonus = armorBonus;
    }

    public EffectType type() {
        return type;
    }

    public int remainingTurns() {
        return remainingTurns;
    }

    public int armorBonus() {
        return armorBonus;
    }

    public void consumeTurn() {
        remainingTurns--;
    }

    public boolean expired() {
        return remainingTurns <= 0;
    }
}