package model.Hero;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import model.Hero.fixtures.HeroNameFixture;
import org.junit.jupiter.api.Test;

class HeroNameTest {

    @Test
    void value_null_isRefused() {
        assertThrows(HeroNameInvalidException.class, () -> new HeroName(null));
    }

    @Test
    void value_belowMinimumLength_isRefused() {
        String belowMinimumLength = HeroNameFixture.BELOW_MINIMUM_LENGTH;

        assertThrows(HeroNameInvalidException.class, () -> new HeroName(belowMinimumLength));
    }

    @Test
    void value_aboveMaximumLength_isRefused() {
        String aboveMaximumLength = HeroNameFixture.ABOVE_MAXIMUM_LENGTH;

        assertThrows(HeroNameInvalidException.class, () -> new HeroName(aboveMaximumLength));
    }

    @Test
    void value_atMinimumLength_isAccepted() {
        HeroName name = new HeroName(HeroNameFixture.AT_MINIMUM_LENGTH);

        assertThat(name.value()).isEqualTo(HeroNameFixture.AT_MINIMUM_LENGTH);
    }

    @Test
    void value_atMaximumLength_isAccepted() {
        HeroName name = new HeroName(HeroNameFixture.AT_MAXIMUM_LENGTH);

        assertThat(name.value()).isEqualTo(HeroNameFixture.AT_MAXIMUM_LENGTH);
    }

    @Test
    void value_withLeadingSpace_isRefused() {
        String withLeadingSpace = HeroNameFixture.WITH_LEADING_SPACE;

        assertThrows(HeroNameInvalidException.class, () -> new HeroName(withLeadingSpace));
    }

    @Test
    void value_withTrailingSpace_isRefused() {
        String withTrailingSpace = HeroNameFixture.WITH_TRAILING_SPACE;

        assertThrows(HeroNameInvalidException.class, () -> new HeroName(withTrailingSpace));
    }

    @Test
    void value_withDigit_isRefused() {
        String withDigit = HeroNameFixture.WITH_DIGIT;

        assertThrows(HeroNameInvalidException.class, () -> new HeroName(withDigit));
    }

    @Test
    void value_lettersAccentsAndInnerSpace_isAccepted() {
        HeroName name = new HeroName(HeroNameFixture.WITH_ACCENTS_AND_INNER_SPACE);

        assertThat(name.value()).isEqualTo(HeroNameFixture.WITH_ACCENTS_AND_INNER_SPACE);
    }
}
