package model.Progression;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import model.Bestiary.Creature;
import model.Bestiary.InMemoryBestiary;
import model.Combat.Ability;
import model.Combat.Combat;
import model.Combat.Fighter;
import model.Combat.SequenceDice;
import model.Exceptions.CombatInvalidException;
import model.Hero.Hero;
import model.Hero.HeroCaracteristic;
import model.Hero.HeroClassCategory;
import model.Hero.HeroName;
import model.Hero.Species;
import org.junit.jupiter.api.Test;

class ExperienceDistributorTest {

    @Test
    void distribute_sharesTheTotalExperienceEquallyAmongHeroes() {
        Hero first = aHero("Aldric");
        Hero second = aHero("Borin");
        Combat combat = wonCombat(List.of(first, second), creature(InMemoryBestiary.GOBELIN), creature(InMemoryBestiary.ORC));

        new ExperienceDistributor().distribute(combat);

        // 50 + 100 = 150 XP, divisés entre 2 héros
        assertThat(first.getXp().value()).isEqualTo(75);
        assertThat(second.getXp().value()).isEqualTo(75);
    }

    @Test
    void distribute_keepsOnlyTheWholePartOfTheDivision() {
        Hero first = aHero("Aldric");
        Hero second = aHero("Borin");
        Hero third = aHero("Caelan");
        Combat combat = wonCombat(List.of(first, second, third), creature(InMemoryBestiary.ORC));

        new ExperienceDistributor().distribute(combat);

        // 100 XP / 3 héros = 33 XP chacun
        assertThat(first.getXp().value()).isEqualTo(33);
        assertThat(second.getXp().value()).isEqualTo(33);
        assertThat(third.getXp().value()).isEqualTo(33);
    }

    @Test
    void distribute_afterACreatureVictory_isRefused() {
        Hero hero = aHero("Aldric");
        Combat combat = new Combat(List.<Fighter>of(hero), List.<Fighter>of(creature(InMemoryBestiary.GOBELIN)), new SequenceDice());
        hero.takeDamage(100);
        combat.checkEndOfCombat();

        assertThrows(CombatInvalidException.class, () -> new ExperienceDistributor().distribute(combat));
    }

    @Test
    void distribute_withoutAnyHeroToReward_isRefusedInsteadOfDividingByZero() {
        Creature goblin = creature(InMemoryBestiary.GOBELIN);
        Combat combat = new Combat(List.<Fighter>of(new NotAHero()), List.<Fighter>of(goblin), new SequenceDice());
        goblin.takeDamage(100);
        combat.checkEndOfCombat();

        assertThrows(CombatInvalidException.class, () -> new ExperienceDistributor().distribute(combat));
    }

    private static Combat wonCombat(List<Hero> heroes, Creature... creatures) {
        Combat combat = new Combat(List.<Fighter>copyOf(heroes), List.<Fighter>of(creatures), new SequenceDice());
        for (Creature creature : creatures) {
            creature.takeDamage(100);
        }
        combat.checkEndOfCombat();
        return combat;
    }

    private static Creature creature(String name) {
        return new InMemoryBestiary().find(name).spawn();
    }

    private static Hero aHero(String name) {
        Map<HeroCaracteristic, Integer> raw = new EnumMap<>(HeroCaracteristic.class);
        for (HeroCaracteristic characteristic : HeroCaracteristic.values()) {
            raw.put(characteristic, 10);
        }
        return new Hero(new HeroName(name), Species.HUMAIN, HeroClassCategory.GUERRIER, raw);
    }

    /** Un combattant qui n'est pas un héros : il ne reçoit pas d'expérience. */
    private static final class NotAHero implements Fighter {
        @Override public String name() { return "Fantôme"; }
        @Override public int currentHealth() { return 1; }
        @Override public int armorClass() { return 10; }
        @Override public int initiativeBonus() { return 0; }
        @Override public int attackBonus() { return 0; }
        @Override public boolean isOutOfCombat() { return false; }
        @Override public void takeDamage(int damage) { }
        @Override public int abilityModifier(Ability ability) { return 0; }
        @Override public void defend() { }
        @Override public void removeDefenseBonus() { }
    }
}
