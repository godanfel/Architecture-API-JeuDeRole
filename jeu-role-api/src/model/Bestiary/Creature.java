package model.Bestiary;

import model.Combat.Ability;
import model.Combat.CreatureAttack;
import model.Combat.CreatureBehavior;
import model.Combat.CreatureWithExperience;
import model.Combat.Enrageable;
import model.Dice.DiceRoller;
import model.Combat.Fighter;

/** Une créature en jeu : une instance créée à partir d'une {@link CreatureDefinition}. */
public final class Creature implements Enrageable, CreatureWithExperience, CreatureAttack {

    private final CreatureDefinition definition;
    private final String displayName;
    private int currentHealth;
    /** Tours restants d'enragement ; 0 quand la créature n'est pas enragée (Story 3). */
    private int rageTurnsLeft;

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

    /** Bonus d'attaque de la définition, + 2 tant que la créature est enragée (Story 3). */
    @Override
    public int attackBonus() {
        return definition.attackBonus() + (isEnraged() ? RAGE_ATTACK_BONUS : 0);
    }

    @Override
    public boolean isEnraged() {
        return rageTurnsLeft > 0;
    }

    /** Ne se cumule pas : une créature déjà enragée n'est pas affectée de nouveau. */
    @Override
    public void enrage() {
        if (!isEnraged()) {
            rageTurnsLeft = RAGE_DURATION_IN_TURNS;
        }
    }

    @Override
    public void calmDown() {
        rageTurnsLeft = 0;
    }

    /** Chaque tour joué par la créature compte pour la durée de l'enragement. */
    @Override
    public void endTurn() {
        if (rageTurnsLeft > 0) {
            rageTurnsLeft--;
        }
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
