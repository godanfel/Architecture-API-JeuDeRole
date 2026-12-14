package model.Combat;

import model.Dice.DiceRoller;

import model.Exceptions.CombatInvalidException;
import model.Exceptions.ParticipantOutOfCombatException;

public class AttackService {

    private static final int PROFICIENCY_BONUS = 2;

    private final DiceRoller dice;

    public AttackService(DiceRoller dice) {
        this.dice = dice;
    }

    /**
     * Attaque d'un héros : 1d20 + modificateur de la caractéristique de l'arme + bonus de maîtrise ;
     * dégâts = dés de l'arme + ce même modificateur (§11).
     */
    public AttackResult attack(
            Fighter attacker,
            Fighter target,
            Weapon weapon
    ) {

        ensureCanAttack(attacker, target);

        int naturalRoll = dice.roll(20);

        int modifier = attacker.abilityModifier(
                weapon.ability()
        );

        int attackTotal =
                naturalRoll + modifier + PROFICIENCY_BONUS;

        boolean critical = naturalRoll == 20;
        boolean hit = isHit(naturalRoll, attackTotal, target);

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

            damage = Math.max(0, diceDamage + modifier);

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

    /**
     * Attaque d'une créature : 1d20 + son bonus d'attaque (sans bonus de maîtrise) ;
     * ses dégâts sont fixes et viennent de sa définition, sans modificateur (§9 et §11).
     */
    public AttackResult attackAsCreature(
            Fighter attacker,
            Fighter target
    ) {

        if (!(attacker instanceof CreatureAttack creature)) {
            throw new CombatInvalidException(
                    "Ce participant n'est pas une créature."
            );
        }

        ensureCanAttack(attacker, target);

        int naturalRoll = dice.roll(20);

        int attackTotal = naturalRoll + attacker.attackBonus();

        boolean critical = naturalRoll == 20;
        boolean hit = isHit(naturalRoll, attackTotal, target);

        int damage = 0;

        if (hit) {
            damage = Math.max(0, creature.rollDamage(dice, critical));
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

    private static boolean isHit(int naturalRoll, int attackTotal, Fighter target) {
        // 20 naturel touche toujours, 1 naturel rate toujours, sinon on compare à la CA.
        return naturalRoll == 20
                || (naturalRoll != 1 && attackTotal >= target.armorClass());
    }

    private static void ensureCanAttack(Fighter attacker, Fighter target) {

        if (attacker.isOutOfCombat()) {
            throw new ParticipantOutOfCombatException(
                    "Un participant hors combat ne peut pas attaquer."
            );
        }

        if (target.isOutOfCombat()) {
            throw new ParticipantOutOfCombatException(
                    "La cible est déjà hors combat."
            );
        }
    }
}
