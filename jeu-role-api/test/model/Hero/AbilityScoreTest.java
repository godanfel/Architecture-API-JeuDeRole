package model.Hero;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import model.Hero.fixtures.AbilityScoreFixture;
import org.junit.jupiter.api.Test;

class AbilityScoreTest {

    @Test
    void score_belowMinimum_isRefused() {
        int belowMinimum = AbilityScoreFixture.BELOW_MINIMUM;

        assertThrows(AbilityScoreInvalidException.class, () -> new AbilityScore(belowMinimum));
    }

    @Test
    void score_atMinimum_isAccepted() {
        AbilityScore abilityScore = new AbilityScore(AbilityScoreFixture.MINIMUM);

        assertThat(abilityScore.score()).isEqualTo(AbilityScoreFixture.MINIMUM);
    }

    @Test
    void score_atMaximum_isAccepted() {
        AbilityScore abilityScore = new AbilityScore(AbilityScoreFixture.MAXIMUM);

        assertThat(abilityScore.score()).isEqualTo(AbilityScoreFixture.MAXIMUM);
    }

    @Test
    void score_aboveMaximum_isRefused() {
        int aboveMaximum = AbilityScoreFixture.ABOVE_MAXIMUM;

        assertThrows(AbilityScoreInvalidException.class, () -> new AbilityScore(aboveMaximum));
    }

    @Test
    void getModifier_atTen_isZero() {
        AbilityScore abilityScore = new AbilityScore(AbilityScoreFixture.NEUTRAL_SCORE);

        assertThat(abilityScore.getModifier()).isEqualTo(AbilityScoreFixture.NEUTRAL_MODIFIER);
    }

    @Test
    void getModifier_oddAboveTen_roundsDown() {
        AbilityScore abilityScore = new AbilityScore(AbilityScoreFixture.ODD_ABOVE_NEUTRAL_SCORE);

        assertThat(abilityScore.getModifier()).isEqualTo(AbilityScoreFixture.ODD_ABOVE_NEUTRAL_MODIFIER);
    }

    @Test
    void getModifier_oddBelowTen_roundsTowardNegative() {
        AbilityScore abilityScore = new AbilityScore(AbilityScoreFixture.ODD_BELOW_NEUTRAL_SCORE);

        assertThat(abilityScore.getModifier()).isEqualTo(AbilityScoreFixture.ODD_BELOW_NEUTRAL_MODIFIER);
    }

    @Test
    void getModifier_atMaximum_isFive() {
        AbilityScore abilityScore = new AbilityScore(AbilityScoreFixture.MAXIMUM);

        assertThat(abilityScore.getModifier()).isEqualTo(AbilityScoreFixture.MAXIMUM_MODIFIER);
    }

    @Test
    void getModifier_atMinimum_isMinusFive() {
        AbilityScore abilityScore = new AbilityScore(AbilityScoreFixture.MINIMUM);

        assertThat(abilityScore.getModifier()).isEqualTo(AbilityScoreFixture.MINIMUM_MODIFIER);
    }
}
