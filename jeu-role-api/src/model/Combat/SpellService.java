package model.Combat;

import java.util.List;
import model.Dice.DiceRoller;
import model.Exceptions.SpellInvalidException;

/** Applique les règles des sorts (§12). Le choix des cibles est fait par la partie. */
public class SpellService {

    private final DiceRoller dice;

    public SpellService(DiceRoller dice) {
        this.dice = dice;
    }

    /**
     * Projectile magique (1d6 + Int, touche automatiquement) ou Boule de feu
     * (2d6 + Int à chaque cible, coût payé une fois).
     *
     * @return les dégâts totaux
     */
    public int castDamageSpell(Spell spell, Fighter caster, List<Fighter> targets) {
        if (spell != Spell.MAGIC_MISSILE && spell != Spell.FIREBALL) {
            throw new SpellInvalidException("Ce sort ne cause pas de dégâts.");
        }
        if (targets == null || targets.isEmpty()) {
            throw new SpellInvalidException("Le sort doit avoir au moins une cible.");
        }
        pay(spell, caster);

        int numberOfDice = spell == Spell.MAGIC_MISSILE ? 1 : 2;
        int totalDamage = 0;
        for (Fighter target : targets) {
            if (target.isOutOfCombat()) {
                continue;
            }
            int damage = Math.max(0, dice.roll(numberOfDice, 6) + caster.abilityModifier(Ability.INTELLIGENCE));
            target.takeDamage(damage);
            totalDamage += damage;
        }
        return totalDamage;
    }

    /**
     * Soin : 1d8 + mod. Sagesse PV, sans dépasser le maximum ; peut viser un héros à 0 PV,
     * qui peut de nouveau agir (§6, §12).
     *
     * @return les PV réellement récupérés
     */
    public int castHeal(Fighter caster, Ally target) {
        pay(Spell.HEAL, caster);

        int before = target.currentHealth();
        target.heal(Math.max(0, dice.roll(8) + caster.abilityModifier(Ability.SAGESSE)));
        return target.currentHealth() - before;
    }

    /** Bénédiction : +1 CA aux héros encore présents, jusqu'à la fin de leur prochain tour (§12). */
    public void castBlessing(Fighter caster, List<? extends Ally> allies) {
        pay(Spell.BLESSING, caster);
        allies.stream().filter(ally -> !ally.isOutOfCombat()).forEach(Ally::bless);
    }

    /** Vérifie que le lanceur connaît le sort, puis dépense la magie (refusé si elle manque). */
    private static void pay(Spell spell, Fighter caster) {
        if (!(caster instanceof SpellCaster spellCaster)) {
            throw new SpellInvalidException("Ce participant ne peut pas lancer de sorts.");
        }
        if (!spellCaster.knows(spell)) {
            throw new SpellInvalidException(caster.name() + " ne connaît pas ce sort : " + spell + ".");
        }
        spellCaster.spendMagic(spell.magicCost());
    }
}
