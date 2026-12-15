package model.Combat;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.EnumMap;
import java.util.Map;
import model.Bestiary.Creature;
import model.Bestiary.InMemoryBestiary;
import model.Exceptions.CombatInvalidException;
import model.Exceptions.ParticipantOutOfCombatException;
import model.Hero.Hero;
import model.Hero.HeroCaracteristic;
import model.Hero.HeroClassCategory;
import model.Hero.HeroName;
import model.Hero.Species;
import org.junit.jupiter.api.Test;

/** Une créature attaque avec son bonus d'attaque et des dégâts fixes (§9 et §11). */
class CreatureAttackTest {

    // Guerrier humain, CA 16 (cotte de mailles).

    @Test
    void goblin_hitsWhenTotalReachesTheArmorClass_andDealsItsFixedDamage() {
        Hero hero = aWarrior();
        int before = hero.currentHealth();
        Creature goblin = aGoblin();
        // d20 = 13 -> 13 + 3 = 16 contre CA 16 : touche ; d6 = 4 -> 4 + 1 = 5 dégâts
        AttackService attacks = new AttackService(new SequenceDice(13, 4));

        AttackResult result = attacks.attackAsCreature(goblin, hero);

        assertThat(result.hit()).isTrue();
        assertThat(result.damage()).isEqualTo(5);
        assertThat(hero.currentHealth()).isEqualTo(before - 5);
    }

    @Test
    void goblin_doesNotGetTheProficiencyBonus() {
        Hero hero = aWarrior();
        int before = hero.currentHealth();
        // d20 = 12 -> 12 + 3 = 15 contre CA 16 : rate (avec un bonus de maîtrise de +2, il toucherait)
        AttackService attacks = new AttackService(new SequenceDice(12));

        AttackResult result = attacks.attackAsCreature(aGoblin(), hero);

        assertThat(result.hit()).isFalse();
        assertThat(hero.currentHealth()).isEqualTo(before);
    }

    @Test
    void naturalTwenty_alwaysHits_andDoublesTheNumberOfDiceButNotTheBonus() {
        Hero hero = aWarrior();
        int before = hero.currentHealth();
        // d20 = 20 ; critique : 2d6 au lieu de 1d6 -> 4 + 4 + 1 = 9
        AttackService attacks = new AttackService(new SequenceDice(20, 4, 4));

        AttackResult result = attacks.attackAsCreature(aGoblin(), hero);

        assertThat(result.hit()).isTrue();
        assertThat(result.critical()).isTrue();
        assertThat(result.damage()).isEqualTo(9);
    }

    @Test
    void naturalOne_alwaysMisses() {
        Hero hero = aWarrior();
        int before = hero.currentHealth();
        AttackService attacks = new AttackService(new SequenceDice(1));
        Creature troll = new InMemoryBestiary().find(InMemoryBestiary.TROLL).spawn();

        AttackResult result = attacks.attackAsCreature(troll, hero);

        assertThat(result.hit()).isFalse();
        assertThat(hero.currentHealth()).isEqualTo(before);
    }

    @Test
    void troll_dealsTwoD6PlusThree() {
        Hero hero = aWarrior();
        int before = hero.currentHealth();
        Creature troll = new InMemoryBestiary().find(InMemoryBestiary.TROLL).spawn();
        // d20 = 10 -> 10 + 6 = 16 : touche ; 2d6 = 3 + 5, plus 3 = 11 dégâts, PV jamais sous 0
        AttackService attacks = new AttackService(new SequenceDice(10, 3, 5));

        AttackResult result = attacks.attackAsCreature(troll, hero);

        assertThat(result.damage()).isEqualTo(11);
        assertThat(hero.currentHealth()).isEqualTo(Math.max(0, before - 11));
    }

    @Test
    void attackAsCreature_byAHero_isRefused() {
        Hero hero = aWarrior();
        int before = hero.currentHealth();

        assertThrows(CombatInvalidException.class,
                () -> new AttackService(new SequenceDice(10)).attackAsCreature(hero, aGoblin()));
    }

    @Test
    void attackAsCreature_againstAnOutOfCombatHero_isRefused() {
        Hero hero = aWarrior();
        int before = hero.currentHealth();
        hero.takeDamage(100);

        assertThrows(ParticipantOutOfCombatException.class,
                () -> new AttackService(new SequenceDice(10)).attackAsCreature(aGoblin(), hero));
    }

    @Test
    void attackAsCreature_byAnOutOfCombatCreature_isRefused() {
        Creature goblin = aGoblin();
        goblin.takeDamage(100);

        assertThrows(ParticipantOutOfCombatException.class,
                () -> new AttackService(new SequenceDice(10)).attackAsCreature(goblin, aWarrior()));
    }

    private static Hero aWarrior() {
        Map<HeroCaracteristic, Integer> raw = new EnumMap<>(HeroCaracteristic.class);
        for (HeroCaracteristic characteristic : HeroCaracteristic.values()) {
            raw.put(characteristic, 10);
        }
        return new Hero(new HeroName("Aldric"), Species.HUMAIN, HeroClassCategory.GUERRIER, raw);
    }

    private static Creature aGoblin() {
        return new InMemoryBestiary().find(InMemoryBestiary.GOBELIN).spawn("Gobelin A");
    }
}
