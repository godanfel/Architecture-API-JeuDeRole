package model.Hero;

import static com.google.common.truth.Truth.assertThat;

import java.util.EnumMap;
import java.util.Map;
import model.Combat.Spell;
import model.Hero.fixtures.HeroFixture;
import org.junit.jupiter.api.Test;

/**
 * Héros de test : Guerrier humain, Constitution 11 (modificateur 0), 12 PV au niveau 1.
 * Chaque niveau ajoute 12 / 2 + 0 = 6 PV maximum.
 */
class HeroProgressionTest {

    private final Hero hero = HeroFixture.aHero();

    @Test
    void level_thresholdsMatchTheRules() {
        assertThat(new Level(1).requiredExperience()).isEqualTo(0);
        assertThat(new Level(2).requiredExperience()).isEqualTo(300);
        assertThat(new Level(3).requiredExperience()).isEqualTo(900);
        assertThat(new Level(4).requiredExperience()).isEqualTo(2700);
        assertThat(new Level(5).requiredExperience()).isEqualTo(6500);
    }

    @Test
    void gain_belowTheThreshold_keepsTheLevel() {
        hero.gain(299);

        assertThat(hero.getLevel().value()).isEqualTo(1);
        assertThat(hero.getMaxHP()).isEqualTo(12);
    }

    @Test
    void gain_reachingTheThreshold_levelsUpAndRaisesMaxHp() {
        hero.takeDamage(5);

        hero.gain(300);

        assertThat(hero.getLevel().value()).isEqualTo(2);
        assertThat(hero.getMaxHP()).isEqualTo(18);
        assertThat(hero.getCurrentHP()).isEqualTo(13);
    }

    @Test
    void gain_enoughForTwoLevels_levelsUpTwice() {
        hero.gain(900);

        assertThat(hero.getLevel().value()).isEqualTo(3);
        assertThat(hero.getMaxHP()).isEqualTo(24);
    }

    @Test
    void gain_pastTheLastThreshold_stopsAtLevelFive() {
        hero.gain(20000);

        assertThat(hero.getLevel().value()).isEqualTo(5);
        assertThat(hero.getXp().value()).isEqualTo(20000);
    }

    @Test
    void levelUp_alwaysAddsAtLeastOneHp() {
        // Mage (6 PV de base) avec Constitution 3 + 1 (humain) = 4 : 6 / 2 - 3 = 0, donc 1 PV.
        Map<HeroCaracteristic, Integer> scores = new EnumMap<>(HeroFixture.someCharacteristics());
        scores.put(HeroCaracteristic.CONSTITUTION, 3);
        Hero mage = new Hero(new HeroName("Eldrin"), Species.HUMAIN, HeroClassCategory.MAGE, scores);
        int maxBefore = mage.getMaxHP();

        mage.gain(300);

        assertThat(mage.getMaxHP()).isEqualTo(maxBefore + 1);
    }

    @Test
    void rest_restoresHpAndMagicAndRemovesDefense() {
        Hero mage = new Hero(new HeroName("Eldrin"), Species.HUMAIN, HeroClassCategory.MAGE,
                HeroFixture.someCharacteristics());
        mage.takeDamage(3);
        mage.spendMagic(Spell.FIREBALL.magicCost());
        mage.defend();

        mage.rest();

        assertThat(mage.getCurrentHP()).isEqualTo(mage.getMaxHP());
        assertThat(mage.getCurrentMagicPoints()).isEqualTo(10);
        assertThat(mage.armorClass()).isEqualTo(10);
    }

    @Test
    void rest_bringsBackAHeroAtZeroHp() {
        hero.takeDamage(12);

        hero.rest();

        assertThat(hero.isOutOfCombat()).isFalse();
        assertThat(hero.getCurrentHP()).isEqualTo(12);
    }
}
