package application;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import model.Bestiary.InMemoryBestiary;
import model.Dice.FixedDiceRoller;
import model.Encounter.EncounterBoard;
import model.Encounter.InMemoryEncounterCatalog;
import model.Exceptions.HeroNotOwnedException;
import model.Exceptions.LobbyNotFoundException;
import model.Exceptions.PlayerNotFoundException;
import model.Game.Game;
import model.Game.InMemoryGameRepository;
import model.Hero.HeroClassCategory;
import model.Hero.HeroService;
import model.Hero.Species;
import model.Hero.fixtures.HeroFixture;
import model.Lobby.InMemoryLobbyRepository;
import model.Lobby.Lobby;
import model.Player.InMemoryPlayerRepository;
import model.Player.Player;
import org.junit.jupiter.api.Test;

class LobbyServiceTest {

    private final InMemoryPlayerRepository players = new InMemoryPlayerRepository();
    private final HeroService heroes = new HeroService();
    private final InMemoryGameRepository games = new InMemoryGameRepository();
    private final PlayerService playerService = new PlayerService(players, heroes, games);
    private final LobbyService lobbyService = new LobbyService(
            new InMemoryLobbyRepository(), players, heroes, games,
            () -> new EncounterBoard(new InMemoryEncounterCatalog(), new InMemoryBestiary()));
    private final GameService gameService = new GameService(games, new FixedDiceRoller(10));

    @Test
    void fullFlow_createPlayersHeroesLobbyAndStartGame() {
        Player adam = playerService.createPlayer("Adam");
        Player carl = playerService.createPlayer("Carl");
        playerService.createHero(adam.id(), "Thorin", Species.NAIN, HeroClassCategory.GUERRIER,
                HeroFixture.someCharacteristics());
        playerService.createHero(carl.id(), "Eldrin", Species.ELFE, HeroClassCategory.MAGE,
                HeroFixture.someCharacteristics());

        Lobby lobby = lobbyService.createLobby(adam.id(), "Taverne");
        lobbyService.join(lobby.id(), carl.id());
        lobbyService.selectHero(lobby.id(), adam.id(), "Thorin");
        lobbyService.selectHero(lobby.id(), carl.id(), "Eldrin");
        Game game = lobbyService.startGame(lobby.id());

        assertThat(game.party().stream().map(hero -> hero.getName().value()).toList())
                .containsExactly("Thorin", "Eldrin").inOrder();
        assertThat(gameService.getGame(game.id())).isSameInstanceAs(game);
        assertThat(gameService.availableEncounters(game.id())).hasSize(4);
    }

    @Test
    void heroesOf_returnsOnlyThePlayersHeroes() {
        Player adam = playerService.createPlayer("Adam");
        Player carl = playerService.createPlayer("Carl");
        playerService.createHero(adam.id(), "Thorin", Species.NAIN, HeroClassCategory.GUERRIER,
                HeroFixture.someCharacteristics());
        playerService.createHero(carl.id(), "Eldrin", Species.ELFE, HeroClassCategory.MAGE,
                HeroFixture.someCharacteristics());

        assertThat(playerService.heroesOf(adam.id()).stream().map(hero -> hero.getName().value()).toList())
                .containsExactly("Thorin");
    }

    @Test
    void selectHero_ofAnotherPlayer_isRefused() {
        Player adam = playerService.createPlayer("Adam");
        Player carl = playerService.createPlayer("Carl");
        playerService.createHero(carl.id(), "Eldrin", Species.ELFE, HeroClassCategory.MAGE,
                HeroFixture.someCharacteristics());
        Lobby lobby = lobbyService.createLobby(adam.id(), "Taverne");

        assertThrows(HeroNotOwnedException.class,
                () -> lobbyService.selectHero(lobby.id(), adam.id(), "Eldrin"));
    }

    @Test
    void createLobby_byUnknownPlayer_isRefused() {
        assertThrows(PlayerNotFoundException.class, () -> lobbyService.createLobby("inconnu", "Taverne"));
    }

    @Test
    void leave_byLastPlayer_deletesTheLobby() {
        Player adam = playerService.createPlayer("Adam");
        Lobby lobby = lobbyService.createLobby(adam.id(), "Taverne");

        lobbyService.leave(lobby.id(), adam.id());

        assertThrows(LobbyNotFoundException.class, () -> lobbyService.getLobby(lobby.id()));
    }
}
