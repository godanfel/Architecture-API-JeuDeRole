package model.Bestiary;

import model.Combat.CreatureBehavior;
import model.Exceptions.CreatureDefinitionInvalidException;

/** Fiche d'une créature du catalogue (valeurs de l'énoncé, §9). */
public record CreatureDefinition(
        String name,
        int maxHealth,
        int armorClass,
        int initiativeBonus,
        int experienceReward,
        int attackBonus,
        DamageRoll damage,
        CreatureBehavior behavior
) {

    public CreatureDefinition {
        if (name == null || name.isBlank()) {
            throw new CreatureDefinitionInvalidException("Une créature doit avoir un nom.");
        }
        if (maxHealth < 1) {
            throw new CreatureDefinitionInvalidException("Une créature doit avoir au moins 1 PV.");
        }
        if (experienceReward < 0) {
            throw new CreatureDefinitionInvalidException("L'expérience ne peut pas être négative.");
        }
        if (damage == null || behavior == null) {
            throw new CreatureDefinitionInvalidException("Dégâts et comportement sont obligatoires.");
        }
    }

    /** Crée une nouvelle créature de ce type, avec le nom du catalogue. */
    public Creature spawn() {
        return new Creature(this, name);
    }

    /** Crée une créature avec un nom d'affichage, par exemple « Gobelin A ». */
    public Creature spawn(String displayName) {
        return new Creature(this, displayName);
    }
}
