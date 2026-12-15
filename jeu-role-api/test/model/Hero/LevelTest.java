package model.Hero;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import model.Exceptions.LevelInvalidException;
import model.Hero.fixtures.LevelFixture;
import org.junit.jupiter.api.Test;

class LevelTest {

    @Test
    void value_belowMinimum_isRefused() {
        int belowMinimum = LevelFixture.BELOW_MINIMUM;

        assertThrows(LevelInvalidException.class, () -> new Level(belowMinimum));
    }

    @Test
    void value_atMinimum_isAccepted() {
        Level level = new Level(LevelFixture.MINIMUM);

        assertThat(level.value()).isEqualTo(LevelFixture.MINIMUM);
    }

    @Test
    void value_atMaximum_isAccepted() {
        Level level = new Level(LevelFixture.MAXIMUM);

        assertThat(level.value()).isEqualTo(LevelFixture.MAXIMUM);
    }

    @Test
    void value_aboveMaximum_isRefused() {
        int aboveMaximum = LevelFixture.ABOVE_MAXIMUM;

        assertThrows(LevelInvalidException.class, () -> new Level(aboveMaximum));
    }

    @Test
    void initial_always_isLevelOne() {
        Level level = Level.initial();

        assertThat(level.value()).isEqualTo(LevelFixture.MINIMUM);
    }

    @Test
    void isMax_atMaximum_isTrue() {
        Level level = new Level(LevelFixture.MAXIMUM);

        assertThat(level.isMax()).isTrue();
    }

    @Test
    void isMax_belowMaximum_isFalse() {
        Level level = new Level(LevelFixture.BELOW_MAXIMUM);

        assertThat(level.isMax()).isFalse();
    }

    @Test
    void next_belowMaximum_givesFollowingLevel() {
        Level level = new Level(LevelFixture.MINIMUM);

        Level next = level.next();

        assertThat(next.value()).isEqualTo(LevelFixture.SECOND);
    }

    @Test
    void next_atMaximum_isRefused() {
        Level level = new Level(LevelFixture.MAXIMUM);

        assertThrows(LevelInvalidException.class, level::next);
    }
}
