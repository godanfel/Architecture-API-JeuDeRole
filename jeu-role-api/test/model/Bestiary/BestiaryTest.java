package model.Bestiary;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import model.Combat.CreatureBehavior;
import model.Exceptions.CreatureDefinitionInvalidException;
import model.Exceptions.CreatureNotFoundException;
import org.junit.jupiter.api.Test;

class BestiaryTest {

    private final Bestiary bestiary = new InMemoryBestiary();

    @Test
    void find_gobelin_hasValuesFromTheSpec() {
        CreatureDefinition gobelin = bestiary.find(InMemoryBestiary.GOBELIN);

        assertThat(gobelin.maxHealth()).isEqualTo(7);
        assertThat(gobelin.armorClass()).isEqualTo(12);
        assertThat(gobelin.initiativeBonus()).isEqualTo(2);
        assertThat(gobelin.experienceReward()).isEqualTo(50);
        assertThat(gobelin.attackBonus()).isEqualTo(3);
        assertThat(gobelin.damage()).isEqualTo(new DamageRoll(1, 6, 1));
        assertThat(gobelin.behavior()).isEqualTo(CreatureBehavior.WEAKEST_TARGET);
    }

    @Test
    void find_orc_hasValuesFromTheSpec() {
        CreatureDefinition orc = bestiary.find(InMemoryBestiary.ORC);

        assertThat(orc.maxHealth()).isEqualTo(15);
        assertThat(orc.armorClass()).isEqualTo(13);
        assertThat(orc.experienceReward()).isEqualTo(100);
        assertThat(orc.damage()).isEqualTo(new DamageRoll(1, 8, 2));
        assertThat(orc.behavior()).isEqualTo(CreatureBehavior.STRONGEST_TARGET);
    }

    @Test
    void find_troll_hasValuesFromTheSpec() {
        CreatureDefinition troll = bestiary.find(InMemoryBestiary.TROLL);

        assertThat(troll.maxHealth()).isEqualTo(35);
        assertThat(troll.armorClass()).isEqualTo(15);
        assertThat(troll.initiativeBonus()).isEqualTo(0);
        assertThat(troll.experienceReward()).isEqualTo(300);
        assertThat(troll.damage()).isEqualTo(new DamageRoll(2, 6, 3));
        assertThat(troll.behavior()).isEqualTo(CreatureBehavior.RANDOM_TARGET);
    }

    @Test
    void find_unknownCreature_throwsCreatureNotFound() {
        assertThrows(CreatureNotFoundException.class, () -> bestiary.find("Dragon"));
    }

    @Test
    void findAll_returnsTheCreaturesOfTheRulesAndOfStory3() {
        // Gobelin, Orc et Troll (§9), plus le Gobelin rouge (Story 3).
        assertThat(bestiary.findAll()).hasSize(4);
    }

    @Test
    void spawn_createsCreatureAtFullHealth() {
        Creature goblin = bestiary.find(InMemoryBestiary.GOBELIN).spawn("Gobelin A");

        assertThat(goblin.name()).isEqualTo("Gobelin A");
        assertThat(goblin.currentHealth()).isEqualTo(7);
        assertThat(goblin.isOutOfCombat()).isFalse();
    }

    @Test
    void takeDamage_neverGoesBelowZero() {
        Creature goblin = bestiary.find(InMemoryBestiary.GOBELIN).spawn();

        goblin.takeDamage(100);

        assertThat(goblin.currentHealth()).isEqualTo(0);
        assertThat(goblin.isOutOfCombat()).isTrue();
    }

    @Test
    void spawn_twoCreatures_haveIndependentHealth() {
        CreatureDefinition definition = bestiary.find(InMemoryBestiary.ORC);
        Creature first = definition.spawn("Orc A");
        Creature second = definition.spawn("Orc B");

        first.takeDamage(5);

        assertThat(first.currentHealth()).isEqualTo(10);
        assertThat(second.currentHealth()).isEqualTo(15);
    }

    @Test
    void damageRoll_usesInjectedDice() {
        DamageRoll troll = new DamageRoll(2, 6, 3);

        int damage = troll.roll(sides -> 4);

        assertThat(damage).isEqualTo(11);
    }

    @Test
    void definition_withoutHealth_isRefused() {
        assertThrows(CreatureDefinitionInvalidException.class, () -> new CreatureDefinition(
                "Rat", 0, 10, 0, 10, 1, new DamageRoll(1, 4, 0), CreatureBehavior.WEAKEST_TARGET));
    }
}
