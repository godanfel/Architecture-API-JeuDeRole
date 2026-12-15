package model.Hero;

import model.Combat.Spell;
import model.Inventory.ArmourCategory;
import model.Inventory.WeaponCategory;

import java.util.Set;

public interface HeroClass {
    String getName();

    int getBaseHp();

    int getBaseMagic();

    Set<WeaponCategory> getAllowedWeaponCategories();

    default boolean canUseWeapon(WeaponCategory category) {
        return getAllowedWeaponCategories().contains(category);
    }

    Set<ArmourCategory> getAllowedArmourCategories();

    default boolean canUseArmour(ArmourCategory category) {
        return getAllowedArmourCategories().contains(category);
    }

    WeaponCategory startingWeapon();

    /** Sorts que la classe peut lancer (§12) ; aucun par défaut. */
    default Set<Spell> getSpells() {
        return Set.of();
    }

    ArmourCategory startingArmour();
}