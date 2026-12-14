package model.Combat;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import model.Bestiary.Creature;
import model.Bestiary.InMemoryBestiary;
import model.Exceptions.CombatEndedException;
import model.Exceptions.CombatInvalidException;
import model.Hero.Hero;
import model.Hero.HeroCaracteristic;
import model.Hero.HeroClassCategory;
import model.Hero.HeroName;
import model.Hero.Species;
import org.junit.jupiter.api.Test;

class CombatTest {

    @Test
    void constructor_withAnEmptyCamp_isRefused() {
        Hero hero = aHero();
        Creature goblin = aGoblin("Gobelin A");

        assertThrows(CombatInvalidException.class,
                () -> new Combat(List.<Fighter>of(), List.<Fighter>of(goblin), new SequenceDice()));
        assertThrows(CombatInvalidException.class,
                () -> new Combat(List.<Fighter>of(hero), List.<Fighter>of(), new SequenceDice()));
    }

    @Test
    void start_rollsInitiativeOncePerParticipant() {
        Hero hero = aHero();
        Creature goblin = aGoblin("Gobelin A");
        // Exactement deux jets : un par participant. Un troisième jet ferait échouer le test.
        Combat combat = new Combat(List.<Fighter>of(hero), List.<Fighter>of(goblin), new SequenceDice(5, 15));

        combat.start();

        assertThat(combat.initiativeOrder()).containsExactly(goblin, hero).inOrder();
    }

    @Test
    void start_sortsFromTheHighestInitiativeToTheLowest() {
        Hero hero = aHero();
        Creature goblin = aGoblin("Gobelin A");
        // héros : 20 + 0 = 20 ; gobelin : 10 + 2 = 12
        Combat combat = new Combat(List.<Fighter>of(hero), List.<Fighter>of(goblin), new SequenceDice(20, 10));

        combat.start();

        assertThat(combat.initiativeOrder()).containsExactly(hero, goblin).inOrder();
    }

    @Test
    void currentParticipant_beforeStart_isRefused() {
        Combat combat = new Combat(List.<Fighter>of(aHero()), List.<Fighter>of(aGoblin("Gobelin A")), new SequenceDice());

        assertThrows(CombatInvalidException.class, combat::currentParticipant);
    }

    @Test
    void endTurn_afterTheLastParticipant_startsTheNextRound() {
        Hero hero = aHero();
        Creature goblin = aGoblin("Gobelin A");
        Combat combat = new Combat(List.<Fighter>of(hero), List.<Fighter>of(goblin), new SequenceDice(5, 15));
        combat.start();

        assertThat(combat.currentRound()).isEqualTo(1);
        assertThat(combat.currentParticipant()).isSameInstanceAs(goblin);

        combat.endTurn();
        assertThat(combat.currentParticipant()).isSameInstanceAs(hero);
        assertThat(combat.currentRound()).isEqualTo(1);

        combat.endTurn();
        assertThat(combat.currentParticipant()).isSameInstanceAs(goblin);
        assertThat(combat.currentRound()).isEqualTo(2);
    }

    @Test
    void endTurn_skipsParticipantsWhoAreOutOfCombat() {
        Hero hero = aHero();
        Creature first = aGoblin("Gobelin A");
        Creature second = aGoblin("Gobelin B");
        // héros 1, Gobelin A 20, Gobelin B 10 : ordre = A (22), B (12), héros (1)
        Combat combat = new Combat(List.<Fighter>of(hero), List.<Fighter>of(first, second), new SequenceDice(1, 20, 10));
        combat.start();
        second.takeDamage(100);

        combat.endTurn();

        assertThat(combat.currentParticipant()).isSameInstanceAs(hero);
    }

    @Test
    void checkEndOfCombat_whenAllCreaturesAreDefeated_isAHeroVictory() {
        Creature goblin = aGoblin("Gobelin A");
        Combat combat = new Combat(List.<Fighter>of(aHero()), List.<Fighter>of(goblin), new SequenceDice());

        goblin.takeDamage(100);
        combat.checkEndOfCombat();

        assertThat(combat.result()).isEqualTo(CombatResult.HEROES_VICTORY);
    }

    @Test
    void checkEndOfCombat_whenAllHeroesAreDefeated_isACreatureVictory() {
        Hero hero = aHero();
        Combat combat = new Combat(List.<Fighter>of(hero), List.<Fighter>of(aGoblin("Gobelin A")), new SequenceDice());

        hero.takeDamage(100);
        combat.checkEndOfCombat();

        assertThat(combat.result()).isEqualTo(CombatResult.CREATURES_VICTORY);
    }

    @Test
    void afterTheEnd_noMoreTurnsCanBePlayed() {
        Creature goblin = aGoblin("Gobelin A");
        Combat combat = new Combat(List.<Fighter>of(aHero()), List.<Fighter>of(goblin), new SequenceDice(5, 15));
        combat.start();
        goblin.takeDamage(100);
        combat.checkEndOfCombat();

        assertThrows(CombatEndedException.class, combat::endTurn);
        assertThrows(CombatEndedException.class, combat::currentParticipant);
    }

    private static Hero aHero() {
        Map<HeroCaracteristic, Integer> raw = new EnumMap<>(HeroCaracteristic.class);
        for (HeroCaracteristic characteristic : HeroCaracteristic.values()) {
            raw.put(characteristic, 10);
        }
        return new Hero(new HeroName("Aldric"), Species.HUMAIN, HeroClassCategory.GUERRIER, raw);
    }

    private static Creature aGoblin(String name) {
        return new InMemoryBestiary().find(InMemoryBestiary.GOBELIN).spawn(name);
    }
}
