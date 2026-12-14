package model.Hero;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import model.Bestiary.Creature;
import model.Bestiary.InMemoryBestiary;
import model.Combat.Ability;
import model.Combat.AttackResult;
import model.Combat.AttackService;
import model.Combat.Combat;
import model.Combat.CombatResult;
import model.Combat.DiceRoller;
import model.Combat.Fighter;
import model.Combat.Spell;
import model.Combat.SpellService;
import model.Combat.Weapon;
import model.Progression.ExperienceDistributor;
import org.junit.jupiter.api.Test;

class HeroFighterTest {

    private static final int RAW_BASE = 10;

    // ---------- classe d'armure (§7) ----------

    @Test
    void armorClass_warriorWithChainMail_is16WhateverTheDexterity() {
        Hero warrior = hero(HeroClassCategory.GUERRIER, Map.of(HeroCaracteristic.DEXTERITE, 13));

        assertThat(warrior.armorClass()).isEqualTo(16);
    }

    @Test
    void armorClass_mageWithoutArmour_is10PlusDexterityModifier() {
        Hero mage = hero(HeroClassCategory.MAGE, Map.of(HeroCaracteristic.DEXTERITE, 13));

        assertThat(mage.armorClass()).isEqualTo(12);
    }

    @Test
    void armorClass_rangerWithLeather_is11PlusDexterityModifier() {
        Hero ranger = hero(HeroClassCategory.RODEUR, Map.of(HeroCaracteristic.DEXTERITE, 13));

        assertThat(ranger.armorClass()).isEqualTo(13);
    }

    @Test
    void defend_adds2ToArmorClass_untilBonusIsRemoved() {
        Hero warrior = hero(HeroClassCategory.GUERRIER, Map.of());

        warrior.defend();
        assertThat(warrior.armorClass()).isEqualTo(18);

        warrior.removeDefenseBonus();
        assertThat(warrior.armorClass()).isEqualTo(16);
    }

    @Test
    void defend_twice_doesNotStackTheBonus() {
        Hero warrior = hero(HeroClassCategory.GUERRIER, Map.of());

        warrior.defend();
        warrior.defend();

        assertThat(warrior.armorClass()).isEqualTo(18);
    }

    // ---------- initiative et attaque (§10, §11) ----------

    @Test
    void initiativeBonus_isTheDexterityModifier() {
        Hero ranger = hero(HeroClassCategory.RODEUR, Map.of(HeroCaracteristic.DEXTERITE, 13));

        assertThat(ranger.initiativeBonus()).isEqualTo(2);
    }

    @Test
    void abilityModifier_readsTheRequestedAbility() {
        Hero warrior = hero(HeroClassCategory.GUERRIER, Map.of(HeroCaracteristic.FORCE, 15));

        assertThat(warrior.abilityModifier(Ability.FORCE)).isEqualTo(3);
        assertThat(warrior.abilityModifier(Ability.CHARISME)).isEqualTo(0);
    }

    @Test
    void attackBonus_isWeaponAbilityModifierPlusProficiency() {
        Hero warrior = hero(HeroClassCategory.GUERRIER, Map.of(HeroCaracteristic.FORCE, 15));

        assertThat(warrior.attackBonus()).isEqualTo(5);
    }

    @Test
    void combatWeapon_matchesTheStartingWeaponOfEachClass() {
        assertThat(hero(HeroClassCategory.GUERRIER, Map.of()).combatWeapon()).isEqualTo(Weapon.LONG_SWORD);
        assertThat(hero(HeroClassCategory.RODEUR, Map.of()).combatWeapon()).isEqualTo(Weapon.BOW);
        assertThat(hero(HeroClassCategory.MAGE, Map.of()).combatWeapon()).isEqualTo(Weapon.STAFF);
        assertThat(hero(HeroClassCategory.CLERC, Map.of()).combatWeapon()).isEqualTo(Weapon.MACE);
    }

    // ---------- points de vie (§6) ----------

    @Test
    void takeDamage_reducesCurrentHealth() {
        Hero warrior = hero(HeroClassCategory.GUERRIER, Map.of());
        int before = warrior.currentHealth();

        warrior.takeDamage(5);

        assertThat(warrior.currentHealth()).isEqualTo(before - 5);
        assertThat(warrior.isOutOfCombat()).isFalse();
    }

    @Test
    void takeDamage_neverGoesBelowZero_andPutsTheHeroOutOfCombat() {
        Hero warrior = hero(HeroClassCategory.GUERRIER, Map.of());

        warrior.takeDamage(1000);

        assertThat(warrior.currentHealth()).isEqualTo(0);
        assertThat(warrior.isOutOfCombat()).isTrue();
    }

    @Test
    void heal_onAHeroAtZero_letsHimActAgain() {
        Hero warrior = hero(HeroClassCategory.GUERRIER, Map.of());
        warrior.takeDamage(1000);

        warrior.heal(1);

        assertThat(warrior.currentHealth()).isEqualTo(1);
        assertThat(warrior.isOutOfCombat()).isFalse();
    }

    // ---------- magie (§6) ----------

    @Test
    void spendMagic_removesTheCostFromTheMagicPoints() {
        Hero mage = hero(HeroClassCategory.MAGE, Map.of());

        mage.spendMagic(2);

        assertThat(mage.getCurrentMagicPoints()).isEqualTo(8);
    }

    @Test
    void spendMagic_withNotEnoughMagic_isRefused() {
        Hero cleric = hero(HeroClassCategory.CLERC, Map.of());

        assertThrows(RuntimeException.class, () -> cleric.spendMagic(9));
        assertThat(cleric.getCurrentMagicPoints()).isEqualTo(8);
    }

    @Test
    void spendMagic_forAWarriorWithoutMagic_isRefused() {
        Hero warrior = hero(HeroClassCategory.GUERRIER, Map.of());

        assertThrows(RuntimeException.class, () -> warrior.spendMagic(1));
    }

    // ---------- avec le moteur de combat ----------

    @Test
    void attackService_warriorHitsAGoblin_withKnownDice() {
        Hero warrior = hero(HeroClassCategory.GUERRIER, Map.of(HeroCaracteristic.FORCE, 15));
        Creature goblin = new InMemoryBestiary().find(InMemoryBestiary.GOBELIN).spawn("Gobelin A");
        // d20 = 10 -> 10 + 3 + 2 = 15 contre CA 12 : touche ; d8 = 6 -> 6 + 3 = 9 dégâts
        AttackService attacks = new AttackService(new SequenceDice(10, 6));

        AttackResult result = attacks.attack(warrior, goblin, warrior.combatWeapon());

        assertThat(result.hit()).isTrue();
        assertThat(result.damage()).isEqualTo(9);
        assertThat(goblin.isOutOfCombat()).isTrue();
    }

    @Test
    void attackService_anOutOfCombatHeroCannotAttack() {
        Hero warrior = hero(HeroClassCategory.GUERRIER, Map.of());
        warrior.takeDamage(1000);
        Creature goblin = new InMemoryBestiary().find(InMemoryBestiary.GOBELIN).spawn();
        AttackService attacks = new AttackService(new SequenceDice(10, 6));

        assertThrows(RuntimeException.class, () -> attacks.attack(warrior, goblin, warrior.combatWeapon()));
    }

    @Test
    void spellService_fireballHitsAllGoblins_andCostsFourMagic() {
        Hero mage = hero(HeroClassCategory.MAGE, Map.of(HeroCaracteristic.INTELLIGENCE, 16));
        InMemoryBestiary bestiary = new InMemoryBestiary();
        Creature first = bestiary.find(InMemoryBestiary.GOBELIN).spawn("Gobelin A");
        Creature second = bestiary.find(InMemoryBestiary.GOBELIN).spawn("Gobelin B");
        // 2d6 = 3 + 3, plus le modificateur d'Intelligence +3 = 9 dégâts à chaque cible
        SpellService spells = new SpellService(new SequenceDice(3, 3, 3, 3));

        int total = spells.castDamageSpell(Spell.FIREBALL, mage, List.of(first, second));

        assertThat(total).isEqualTo(18);
        assertThat(first.isOutOfCombat()).isTrue();
        assertThat(second.isOutOfCombat()).isTrue();
        assertThat(mage.getCurrentMagicPoints()).isEqualTo(6);
    }

    @Test
    void victory_distributesTheCreatureExperienceToTheHero() {
        Hero warrior = hero(HeroClassCategory.GUERRIER, Map.of(HeroCaracteristic.FORCE, 15));
        Creature goblin = new InMemoryBestiary().find(InMemoryBestiary.GOBELIN).spawn("Gobelin A");
        List<Fighter> heroes = List.of(warrior);
        Combat combat = new Combat(heroes, List.of(goblin), new SequenceDice(10, 6));
        new AttackService(new SequenceDice(10, 6)).attack(warrior, goblin, warrior.combatWeapon());

        combat.checkEndOfCombat();
        new ExperienceDistributor().distribute(combat);

        assertThat(combat.result()).isEqualTo(CombatResult.HEROES_VICTORY);
        assertThat(warrior.getXp().value()).isEqualTo(50);
    }

    // ---------- outils de test ----------

    /** Un héros humain : toutes les valeurs valent 10 (11 avec le bonus), sauf celles données. */
    private static Hero hero(HeroClass heroClass, Map<HeroCaracteristic, Integer> overrides) {
        Map<HeroCaracteristic, Integer> raw = new EnumMap<>(HeroCaracteristic.class);
        for (HeroCaracteristic characteristic : HeroCaracteristic.values()) {
            raw.put(characteristic, overrides.getOrDefault(characteristic, RAW_BASE));
        }
        return new Hero(new HeroName("Aldric"), Species.HUMAIN, heroClass, raw);
    }

    /** Dés à résultats connus d'avance (§13) : renvoie les valeurs dans l'ordre. */
    private static final class SequenceDice implements DiceRoller {
        private final int[] values;
        private int next;

        SequenceDice(int... values) {
            this.values = values;
        }

        @Override
        public int roll(int sides) {
            return values[next++];
        }
    }
}
