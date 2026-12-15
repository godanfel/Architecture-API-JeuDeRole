package model.Game;

import static com.google.common.truth.Truth.assertThat;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import model.Bestiary.Creature;
import model.Bestiary.InMemoryBestiary;
import model.Combat.AttackResult;
import model.Combat.AttackService;
import model.Combat.CreatureBehavior;
import model.Combat.Fighter;
import model.Combat.SequenceDice;
import model.Dice.FixedDiceRoller;
import model.Encounter.EncounterBoard;
import model.Encounter.InMemoryEncounterCatalog;
import model.Hero.Hero;
import model.Hero.HeroCaracteristic;
import model.Hero.HeroClassCategory;
import model.Hero.HeroName;
import model.Hero.Species;
import model.Hero.fixtures.HeroFixture;
import org.junit.jupiter.api.Test;

/** Story 3 (issue #24) : le Gobelin rouge enrage ses alliés. Un test par critère d'acceptation. */
class RedGoblinStoryTest {

    private final InMemoryBestiary bestiary = new InMemoryBestiary();
    private final Hero hero = HeroFixture.aHero();
    private final Game game = new Game("lobby-1", List.of(hero),
            new EncounterBoard(new InMemoryEncounterCatalog(), bestiary));

    /**
     * Initiative : Aldric 1, Gobelin A 1 (+2), Gobelin B 1 (+2), Gobelin rouge 20 (+1).
     * Le Gobelin rouge joue en premier, puis les deux Gobelins ratent (1 naturel).
     */
    private Game startHordeWithRedGoblinFirst() {
        game.startEncounter(InMemoryEncounterCatalog.HORDE_ENRAGEE, new SequenceDice(1, 1, 1, 20, 1, 1));
        return game;
    }

    private Creature creature(String name) {
        return game.activeCombat().creatures().stream()
                .filter(creature -> creature.name().equals(name))
                .map(Creature.class::cast)
                .findFirst()
                .orElseThrow();
    }

    private Creature newGoblin() {
        return bestiary.find(InMemoryBestiary.GOBELIN).spawn("Gobelin A");
    }

    @Test
    void criterion1_redGoblinEnragesTheTwoGoblinsInsteadOfAttacking() {
        startHordeWithRedGoblinFirst();

        assertThat(creature("Gobelin A").isEnraged()).isTrue();
        assertThat(creature("Gobelin B").isEnraged()).isTrue();
        assertThat(creature("Gobelin rouge").isEnraged()).isFalse();
        assertThat(hero.getCurrentHP()).isEqualTo(12);
        assertThat(game.eventLog()).contains("Gobelin rouge enrage Gobelin A et Gobelin B.");
        assertThat(game.eventLog()).doesNotContain("Gobelin rouge attaque Aldric.");
    }

    @Test
    void criterion2_rageAddsTwoToTheAttackRoll() {
        Fighter rangerWithArmorClass12 = rangerWithArmorClass12();
        Creature enraged = newGoblin();
        enraged.enrage();

        AttackResult withRage = new AttackService(new FixedDiceRoller(8)).attackAsCreature(enraged, rangerWithArmorClass12);
        AttackResult withoutRage = new AttackService(new FixedDiceRoller(8)).attackAsCreature(newGoblin(), rangerWithArmorClass12());

        assertThat(withRage.attackRoll()).isEqualTo(13);
        assertThat(withRage.hit()).isTrue();
        assertThat(withoutRage.attackRoll()).isEqualTo(11);
        assertThat(withoutRage.hit()).isFalse();
    }

    @Test
    void criterion3_aNaturalOneStillMisses() {
        Creature enraged = newGoblin();
        enraged.enrage();

        AttackResult result = new AttackService(new FixedDiceRoller(1)).attackAsCreature(enraged, rangerWithArmorClass12());

        assertThat(result.hit()).isFalse();
    }

    @Test
    void criterion4_whenEveryAllyIsEnraged_redGoblinAttacksTheWeakestHero() {
        Creature red = bestiary.find(InMemoryBestiary.GOBELIN_ROUGE).spawn("Gobelin rouge");
        Creature ally = newGoblin();
        ally.enrage();
        Hero weak = HeroFixture.aHero();
        Hero strong = new Hero(new HeroName("Thorin"), Species.HUMAIN, HeroClassCategory.GUERRIER,
                HeroFixture.someCharacteristics());
        weak.takeDamage(5);

        assertThat(CreatureBehavior.ENRAGE_ALLIES.alliesToEnrage(red, List.of(red, ally))).isEmpty();
        assertThat(CreatureBehavior.ENRAGE_ALLIES.chooseTarget(List.of(strong, weak), new FixedDiceRoller(1)))
                .isSameInstanceAs(weak);
    }

    @Test
    void criterion5_rageEndsAfterThreeOfTheCreaturesTurns() {
        Creature goblin = newGoblin();
        goblin.enrage();

        goblin.endTurn();
        goblin.endTurn();
        assertThat(goblin.attackBonus()).isEqualTo(5);

        goblin.endTurn();
        assertThat(goblin.isEnraged()).isFalse();
        assertThat(goblin.attackBonus()).isEqualTo(3);
    }

    @Test
    void rageDoesNotStack() {
        Creature goblin = newGoblin();
        goblin.enrage();
        goblin.endTurn();
        goblin.endTurn();

        goblin.enrage();
        goblin.endTurn();

        assertThat(goblin.isEnraged()).isFalse();
    }

    @Test
    void criteria7and8_rageDisappearsAtTheEndAndVictoryGives175Experience() {
        startHordeWithRedGoblinFirst();
        Creature goblinA = creature("Gobelin A");
        game.activeCombat().creatures().forEach(creature -> creature.takeDamage(creature.currentHealth()));

        game.resolveCombatIfOver();

        assertThat(goblinA.isEnraged()).isFalse();
        assertThat(hero.getXp().value()).isEqualTo(175);
    }

    /** Rôdeur, armure de cuir (11) + Dextérité 12 (11 + 1 humain, mod. +1) = CA 12. */
    private static Hero rangerWithArmorClass12() {
        Map<HeroCaracteristic, Integer> scores = new EnumMap<>(HeroFixture.someCharacteristics());
        scores.put(HeroCaracteristic.DEXTERITE, 11);
        return new Hero(new HeroName("Aria"), Species.HUMAIN, HeroClassCategory.RODEUR, scores);
    }
}
