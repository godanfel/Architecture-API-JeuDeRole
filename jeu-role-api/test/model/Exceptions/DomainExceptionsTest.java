package model.Exceptions;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import model.Hero.AbilityScoreInvalidException;
import model.Hero.HeroNameInvalidException;
import model.Inventory.InventoryInvalidException;
import model.Inventory.ItemInvalidException;
import model.Resources.HealthInvalidException;
import model.Resources.MagicPoints;
import model.Resources.MagicPointsInvalidException;
import org.junit.jupiter.api.Test;

/** Toutes les erreurs de règles du jeu héritent de DomainException (issue #13). */
class DomainExceptionsTest {

    @Test
    void everyRuleViolationIsADomainException() {
        assertThat(new HeroNameInvalidException("x")).isInstanceOf(DomainException.class);
        assertThat(new AbilityScoreInvalidException("x")).isInstanceOf(DomainException.class);
        assertThat(new HealthInvalidException("x")).isInstanceOf(DomainException.class);
        assertThat(new MagicPointsInvalidException("x")).isInstanceOf(DomainException.class);
        assertThat(new InventoryInvalidException("x")).isInstanceOf(DomainException.class);
        assertThat(new ItemInvalidException("x")).isInstanceOf(DomainException.class);
        assertThat(new ExperienceInvalidException("x")).isInstanceOf(DomainException.class);
        assertThat(new LevelInvalidException("x")).isInstanceOf(DomainException.class);
        assertThat(new CombatInvalidException("x")).isInstanceOf(DomainException.class);
        assertThat(new CombatEndedException("x")).isInstanceOf(DomainException.class);
        assertThat(new ParticipantOutOfCombatException("x")).isInstanceOf(DomainException.class);
        assertThat(new NoValidTargetException("x")).isInstanceOf(DomainException.class);
        assertThat(new SpellInvalidException("x")).isInstanceOf(DomainException.class);
        assertThat(new InsufficientMagicException("x")).isInstanceOf(DomainException.class);
        assertThat(new EncounterInvalidException("x")).isInstanceOf(DomainException.class);
    }

    @Test
    void spendingMoreMagicThanAvailable_throwsInsufficientMagic() {
        MagicPoints magic = MagicPoints.startingAt(3);

        assertThrows(InsufficientMagicException.class, () -> magic.spend(4));
        assertThat(magic.getCurrentMagicPoints()).isEqualTo(3);
    }

    @Test
    void negativeMagicAmounts_throwMagicPointsInvalid() {
        MagicPoints magic = MagicPoints.startingAt(3);

        assertThrows(MagicPointsInvalidException.class, () -> magic.spend(-1));
        assertThrows(MagicPointsInvalidException.class, () -> magic.restore(-1));
        assertThrows(MagicPointsInvalidException.class, () -> MagicPoints.startingAt(-1));
    }
}
