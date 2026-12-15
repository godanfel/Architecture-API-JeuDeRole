package model.Inventory;

import static com.google.common.truth.Truth.assertThat;

import model.Inventory.fixtures.HealingSpyHero;
import model.Inventory.fixtures.PotionFixture;
import model.Inventory.fixtures.SidesRecordingDiceRoller;
import org.junit.jupiter.api.Test;

class PotionTest {

    @Test
    void use_withLowestRolls_healsMinimum() {
        Potion potion = PotionFixture.aPotionRollingLowest();
        HealingSpyHero hero = new HealingSpyHero();

        potion.use(hero);

        assertThat(hero.healedAmount()).isEqualTo(PotionFixture.MINIMUM_HEAL);
    }

    @Test
    void use_withHighestRolls_healsMaximum() {
        Potion potion = PotionFixture.aPotionRollingHighest();
        HealingSpyHero hero = new HealingSpyHero();

        potion.use(hero);

        assertThat(hero.healedAmount()).isEqualTo(PotionFixture.MAXIMUM_HEAL);
    }

    @Test
    void use_always_rollsTwoFourSidedDice() {
        SidesRecordingDiceRoller diceRoller = new SidesRecordingDiceRoller();
        Potion potion = new Potion(diceRoller);

        potion.use(new HealingSpyHero());

        assertThat(diceRoller.rolledSides()).isEqualTo(PotionFixture.EXPECTED_ROLLED_SIDES);
    }

    @Test
    void isConsumedOnUse_always_isTrue() {
        Potion potion = PotionFixture.aPotionRollingLowest();

        assertThat(potion.isConsumedOnUse()).isTrue();
    }
}
