package model.Combat;

import model.Dice.DiceRoller;

import model.Exceptions.SpellInvalidException;

import java.util.List;

public class SpellService {

    private final DiceRoller dice;

    public SpellService(DiceRoller dice) {
        this.dice = dice;
    }

    public int castDamageSpell(
            Spell spell,
            Fighter caster,
            List<Fighter> targets
    ) {

        if (spell != Spell.MAGIC_MISSILE
                && spell != Spell.FIREBALL) {
            throw new SpellInvalidException(
                    "Ce sort ne cause pas de dégâts."
            );
        }

        int cost = spell.magicCost();

        if (targets == null || targets.isEmpty()) {
            throw new SpellInvalidException(
                    "Le sort doit avoir au moins une cible."
            );
        }

        // La vérification et la consommation de magie
        // doivent être déléguées à Hero.
        if (!(caster instanceof SpellCaster spellCaster)) {
            throw new SpellInvalidException(
                    "Ce participant ne peut pas lancer de sorts."
            );
        }

        spellCaster.spendMagic(cost);

        int totalDamage = 0;

        for (Fighter target : targets) {

            if (target.isOutOfCombat()) {
                continue;
            }

            int numberOfDice =
                    spell == Spell.MAGIC_MISSILE ? 1 : 2;

            int damage = dice.roll(numberOfDice, 6)
                    + caster.abilityModifier(Ability.INTELLIGENCE);

            damage = Math.max(0, damage);

            target.takeDamage(damage);

            totalDamage += damage;
        }

        return totalDamage;
    }
}