package model.Combat;

public class AttackService {

    private static final int PROFICIENCY_BONUS = 2;

    private final DiceRoller dice;

    public AttackService(DiceRoller dice) {
        this.dice = dice;
    }

    public AttackResult attack(
            Fighter attacker,
            Fighter target,
            Weapon weapon
    ) {

        if (attacker.isOutOfCombat()) {
            throw new IllegalStateException(
                    "Un participant hors combat ne peut pas attaquer."
            );
        }

        if (target.isOutOfCombat()) {
            throw new IllegalStateException(
                    "La cible est déjà hors combat."
            );
        }

        int naturalRoll = dice.roll(20);

        int modifier = attacker.abilityModifier(
                weapon.ability()
        );

        int attackTotal =
                naturalRoll + modifier + PROFICIENCY_BONUS;

        boolean critical = naturalRoll == 20;

        boolean hit =
                naturalRoll == 20
                || (naturalRoll != 1
                && attackTotal >= target.armorClass());

        int damage = 0;

        if (hit) {

            int numberOfDice = weapon.numberOfDice();

            if (critical) {
                numberOfDice *= 2;
            }

            int diceDamage = dice.roll(
                    numberOfDice,
                    weapon.diceSides()
            );

            int damageModifier = modifier;

            damage = Math.max(
                    0,
                    diceDamage + damageModifier
            );

            target.takeDamage(damage);
        }

        return new AttackResult(
                attackTotal,
                target.armorClass(),
                damage,
                hit,
                critical
        );
    }
}