package model.Hero;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import model.Exceptions.ExperienceInvalidException;
import model.Hero.fixtures.ExperienceFixture;
import org.junit.jupiter.api.Test;

class ExperienceTest {

    @Test
    void value_belowZero_isRefused() {
        int belowMinimum = ExperienceFixture.BELOW_MINIMUM;

        assertThrows(ExperienceInvalidException.class, () -> new Experience(belowMinimum));
    }

    @Test
    void value_atZero_isAccepted() {
        Experience experience = new Experience(ExperienceFixture.MINIMUM);

        assertThat(experience.value()).isEqualTo(ExperienceFixture.MINIMUM);
    }

    @Test
    void initial_always_isZero() {
        Experience experience = Experience.initial();

        assertThat(experience.value()).isEqualTo(ExperienceFixture.MINIMUM);
    }

    @Test
    void add_positiveAmount_increasesValue() {
        Experience experience = new Experience(ExperienceFixture.SOME_VALUE);

        Experience result = experience.add(ExperienceFixture.SOME_AMOUNT);

        assertThat(result.value()).isEqualTo(ExperienceFixture.SOME_VALUE_PLUS_SOME_AMOUNT);
    }

    @Test
    void add_zero_keepsValue() {
        Experience experience = new Experience(ExperienceFixture.SOME_VALUE);

        Experience result = experience.add(ExperienceFixture.NO_AMOUNT);

        assertThat(result.value()).isEqualTo(ExperienceFixture.SOME_VALUE);
    }

    @Test
    void add_negativeAmount_isRefused() {
        Experience experience = new Experience(ExperienceFixture.SOME_VALUE);

        assertThrows(ExperienceInvalidException.class,
                () -> experience.add(ExperienceFixture.NEGATIVE_AMOUNT));
    }
}
