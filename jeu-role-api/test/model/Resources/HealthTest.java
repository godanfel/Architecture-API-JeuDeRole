package model.Resources;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import model.Resources.fixtures.HealthFixture;
import org.junit.jupiter.api.Test;

class HealthTest {

    @Test
    void maximum_belowMinimum_isRefused() {
        int belowMinimum = HealthFixture.BELOW_MINIMUM_MAXIMUM_HP;

        assertThrows(HealthInvalidException.class, () -> Health.startingAt(belowMinimum));
    }

    @Test
    void maximum_atMinimum_isAccepted() {
        Health health = Health.startingAt(HealthFixture.MINIMUM_MAXIMUM_HP);

        assertThat(health.getMaximumHp()).isEqualTo(HealthFixture.MINIMUM_MAXIMUM_HP);
    }

    @Test
    void startingAt_always_beginsAtMaximum() {
        Health health = Health.startingAt(HealthFixture.SOME_MAXIMUM_HP);

        assertThat(health.getCurrentHp()).isEqualTo(HealthFixture.SOME_MAXIMUM_HP);
    }

    @Test
    void takeDamage_negativeAmount_isRefused() {
        Health health = Health.startingAt(HealthFixture.SOME_MAXIMUM_HP);

        assertThrows(HealthInvalidException.class,
                () -> health.takeDamage(HealthFixture.NEGATIVE_AMOUNT));
    }

    @Test
    void takeDamage_zero_keepsCurrent() {
        Health health = Health.startingAt(HealthFixture.SOME_MAXIMUM_HP);

        health.takeDamage(HealthFixture.NO_AMOUNT);

        assertThat(health.getCurrentHp()).isEqualTo(HealthFixture.SOME_MAXIMUM_HP);
    }

    @Test
    void takeDamage_belowCurrent_reducesCurrent() {
        Health health = Health.startingAt(HealthFixture.SOME_MAXIMUM_HP);

        health.takeDamage(HealthFixture.SOME_DAMAGE);

        assertThat(health.getCurrentHp()).isEqualTo(HealthFixture.HP_AFTER_SOME_DAMAGE);
    }

    @Test
    void takeDamage_exceedingCurrent_stopsAtZero() {
        Health health = Health.startingAt(HealthFixture.SOME_MAXIMUM_HP);

        health.takeDamage(HealthFixture.DAMAGE_EXCEEDING_MAXIMUM_HP);

        assertThat(health.getCurrentHp()).isEqualTo(HealthFixture.NO_HP);
    }

    @Test
    void heal_negativeAmount_isRefused() {
        Health health = Health.startingAt(HealthFixture.SOME_MAXIMUM_HP);

        assertThrows(HealthInvalidException.class,
                () -> health.heal(HealthFixture.NEGATIVE_AMOUNT));
    }

    @Test
    void heal_belowMissing_increasesCurrent() {
        Health health = Health.startingAt(HealthFixture.SOME_MAXIMUM_HP);
        health.takeDamage(HealthFixture.SOME_DAMAGE);

        health.heal(HealthFixture.SOME_HEAL);

        assertThat(health.getCurrentHp())
                .isEqualTo(HealthFixture.HP_AFTER_SOME_DAMAGE_AND_SOME_HEAL);
    }

    @Test
    void heal_exceedingMissing_stopsAtMaximum() {
        Health health = Health.startingAt(HealthFixture.SOME_MAXIMUM_HP);
        health.takeDamage(HealthFixture.SOME_DAMAGE);

        health.heal(HealthFixture.HEAL_EXCEEDING_MISSING_HP);

        assertThat(health.getCurrentHp()).isEqualTo(HealthFixture.SOME_MAXIMUM_HP);
    }

    @Test
    void isOutOfCombat_atZero_isTrue() {
        Health health = Health.startingAt(HealthFixture.SOME_MAXIMUM_HP);

        health.takeDamage(HealthFixture.DAMAGE_REACHING_ZERO);

        assertThat(health.isOutOfCombat()).isTrue();
    }

    @Test
    void isOutOfCombat_aboveZero_isFalse() {
        Health health = Health.startingAt(HealthFixture.SOME_MAXIMUM_HP);

        health.takeDamage(HealthFixture.DAMAGE_LEAVING_ONE_HP);

        assertThat(health.isOutOfCombat()).isFalse();
    }
}
