package model.Bestiary;

import model.Combat.Ability;
import model.Combat.CreatureAttack;
import model.Combat.CreatureBehavior;
import model.Combat.CreatureWithExperience;
import model.Combat.DiceRoller;
import model.Combat.Fighter;

/** Une créature en jeu : une instance créée à partir d'une {@link CreatureDefinition}. */
public final class Creature implements Fighter, CreatureWithExperience, CreatureAttack {

    private final CreatureDefinition definition;
    private final String displayName;
    private int currentHealth;

    Creature(CreatureDefinition definition, String displayName) {
        this.definition = definition;
        this.displayName = displayName;
        this.currentHealth = definition.maxHealth();
    }

    @Override
    public String name() {
        return displayName;
    }

    @Override
    public int currentHealth() {
        return currentHealth;
    }

    public int maxHealth() {
        return definition.maxHealth();
    }

    @Override
    public int armorClass() {
        return definition.armorClass();
    }

    @Override
    public int initiativeBonus() {
        return definition.initiativeBonus();
    }

    @Override
    public int attackBonus() {
        return definition.attackBonus();
    }

    public DamageRoll damage() {
        return definition.damage();
    }

    @Override
    public int rollDamage(DiceRoller dice, boolean critical) {
        return definition.damage().roll(dice, critical);
    }

    public CreatureBehavior behavior() {
        return definition.behavior();
    }

    @Override
    public boolean isOutOfCombat() {
        return currentHealth == 0;
    }

    @Override
    public void takeDamage(int damage) {
        currentHealth = Math.max(0, currentHealth - Math.max(0, damage));
    }

    @Override
    public int experienceReward() {
        return definition.experienceReward();
    }

    /** Les créatures n'ont pas les six caractéristiques des héros (§9). */
    @Override
    public int abilityModifier(Ability ability) {
        return 0;
    }

    /** Les créatures ne peuvent pas se défendre : sans effet. */
    @Override
    public void defend() {
    }

    @Override
    public void removeDefenseBonus() {
    }
}
