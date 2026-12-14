package model.Player;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import model.Exceptions.PlayerNameInvalidException;
import model.Exceptions.PlayerNotFoundException;
import model.Hero.HeroName;
import org.junit.jupiter.api.Test;

class PlayerTest {

    @Test
    void new_player_hasTrimmedNameAndNoHero() {
        Player player = new Player("  Adam  ");

        assertThat(player.name()).isEqualTo("Adam");
        assertThat(player.heroNames()).isEmpty();
    }

    @Test
    void new_player_withBlankName_isRefused() {
        assertThrows(PlayerNameInvalidException.class, () -> new Player("  "));
    }

    @Test
    void new_player_withTooLongName_isRefused() {
        assertThrows(PlayerNameInvalidException.class, () -> new Player("x".repeat(31)));
    }

    @Test
    void addHero_makesThePlayerOwnIt() {
        Player player = new Player("Adam");

        player.addHero(new HeroName("Thorin"));

        assertThat(player.owns(new HeroName("Thorin"))).isTrue();
        assertThat(player.owns(new HeroName("Eldrin"))).isFalse();
    }

    @Test
    void repository_get_unknownId_throwsPlayerNotFound() {
        InMemoryPlayerRepository repository = new InMemoryPlayerRepository();

        assertThrows(PlayerNotFoundException.class, () -> repository.get("inconnu"));
    }
}
