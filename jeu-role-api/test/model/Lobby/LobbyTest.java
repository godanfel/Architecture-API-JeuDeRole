package model.Lobby;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import model.Exceptions.LobbyActionInvalidException;
import model.Exceptions.LobbyFullException;
import model.Hero.HeroName;
import org.junit.jupiter.api.Test;

class LobbyTest {

    private final Lobby lobby = new Lobby("Taverne", "p1");

    @Test
    void new_lobby_containsItsCreatorAndWaits() {
        assertThat(lobby.playerIds()).containsExactly("p1");
        assertThat(lobby.status()).isEqualTo(LobbyStatus.WAITING);
    }

    @Test
    void join_upToFourPlayers_isAccepted() {
        lobby.join("p2");
        lobby.join("p3");
        lobby.join("p4");

        assertThat(lobby.playerCount()).isEqualTo(4);
    }

    @Test
    void join_fifthPlayer_throwsLobbyFull() {
        lobby.join("p2");
        lobby.join("p3");
        lobby.join("p4");

        assertThrows(LobbyFullException.class, () -> lobby.join("p5"));
    }

    @Test
    void join_samePlayerTwice_isRefused() {
        assertThrows(LobbyActionInvalidException.class, () -> lobby.join("p1"));
    }

    @Test
    void leave_removesThePlayer() {
        lobby.join("p2");

        lobby.leave("p2");

        assertThat(lobby.playerIds()).containsExactly("p1");
    }

    @Test
    void selectHero_byOutsider_isRefused() {
        assertThrows(LobbyActionInvalidException.class,
                () -> lobby.selectHero("inconnu", new HeroName("Thorin")));
    }

    @Test
    void start_whenAPlayerHasNoHero_isRefused() {
        lobby.join("p2");
        lobby.selectHero("p1", new HeroName("Thorin"));

        assertThat(lobby.isReady()).isFalse();
        assertThrows(LobbyActionInvalidException.class, lobby::start);
    }

    @Test
    void start_whenEveryoneHasAHero_returnsThePartyInJoinOrder() {
        lobby.join("p2");
        lobby.selectHero("p2", new HeroName("Eldrin"));
        lobby.selectHero("p1", new HeroName("Thorin"));

        assertThat(lobby.start())
                .containsExactly(new HeroName("Thorin"), new HeroName("Eldrin")).inOrder();
        assertThat(lobby.status()).isEqualTo(LobbyStatus.IN_GAME);
    }

    @Test
    void join_afterStart_isRefused() {
        lobby.selectHero("p1", new HeroName("Thorin"));
        lobby.start();

        assertThrows(LobbyActionInvalidException.class, () -> lobby.join("p2"));
    }
}
