package api;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import api.dto.Requests;
import api.dto.Responses.ActionView;
import api.dto.Responses.CombatView;
import api.dto.Responses.GameView;
import api.dto.Responses.HeroView;
import api.dto.Responses.LobbyView;
import api.dto.Responses.PlayerView;
import application.GameService;
import application.LobbyService;
import application.PlayerService;
import model.Bestiary.InMemoryBestiary;
import model.Dice.FixedDiceRoller;
import model.Encounter.EncounterBoard;
import model.Encounter.InMemoryEncounterCatalog;
import model.Exceptions.HeroNotOwnedException;
import model.Exceptions.LobbyFullException;
import model.Exceptions.PlayerNotFoundException;
import model.Exceptions.TurnActionInvalidException;
import model.Game.InMemoryGameRepository;
import model.Hero.HeroNameInvalidException;
import model.Hero.HeroService;
import model.Hero.fixtures.HeroFixture;
import model.Lobby.InMemoryLobbyRepository;
import model.Player.InMemoryPlayerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

/**
 * Parcours complet à travers les contrôleurs, sans démarrer de serveur.
 * Les dés donnent toujours 1 : les Gobelins (+2 d'initiative) jouent avant Thorin
 * et toutes les attaques ratent (1 naturel).
 */
class ApiScenarioTest {

    private final InMemoryPlayerRepository playerRepository = new InMemoryPlayerRepository();
    private final HeroService heroService = new HeroService();
    private final InMemoryGameRepository gameRepository = new InMemoryGameRepository();

    private final PlayerController players =
            new PlayerController(new PlayerService(playerRepository, heroService, gameRepository));
    private final LobbyController lobbies = new LobbyController(new LobbyService(
            new InMemoryLobbyRepository(), playerRepository, heroService, gameRepository,
            () -> new EncounterBoard(new InMemoryEncounterCatalog(), new InMemoryBestiary())));
    private final GameController games =
            new GameController(new GameService(gameRepository, new FixedDiceRoller(1)));

    @Test
    void aPlayerCreatesAHeroStartsAGameAndFights() {
        PlayerView adam = players.createPlayer(new Requests.CreatePlayer("Adam"));
        HeroView thorin = players.createHero(adam.id(), new Requests.CreateHero(
                "Thorin", "nain", "guerrier", HeroFixture.someCharacteristics()));
        assertThat(thorin.heroClass()).isEqualTo("Guerrier");
        assertThat(players.heroesOf(adam.id())).hasSize(1);

        LobbyView lobby = lobbies.create(new Requests.CreateLobby(adam.id(), "Taverne"));
        lobbies.selectHero(lobby.id(), adam.id(), new Requests.SelectHero("Thorin"));
        GameView game = lobbies.startGame(lobby.id());
        assertThat(game.status()).isEqualTo("IN_PROGRESS");
        assertThat(game.availableEncounters()).hasSize(4);

        CombatView combat = games.startEncounter(game.id(),
                new Requests.StartEncounter(InMemoryEncounterCatalog.PATROUILLE_GOBELINE));
        assertThat(combat.initiativeOrder()).hasSize(4);
        assertThat(combat.activeParticipant()).isEqualTo("Thorin");

        ActionView attack = games.attack(game.id(), new Requests.Attack("Thorin", "Gobelin A"));
        assertThat(attack.attack().hit()).isFalse();
        assertThrows(TurnActionInvalidException.class,
                () -> games.attack(game.id(), new Requests.Attack("Thorin", "Gobelin A")));

        ActionView endTurn = games.endTurn(game.id(), new Requests.HeroAction("Thorin"));
        assertThat(endTurn.creatureTurns()).hasSize(3);
        assertThat(endTurn.combat().round()).isEqualTo(2);
        assertThat(endTurn.combat().activeParticipant()).isEqualTo("Thorin");
    }

    @Test
    void createHero_withUnknownSpecies_isAClearBadRequest() {
        PlayerView adam = players.createPlayer(new Requests.CreatePlayer("Adam"));

        InvalidRequestException error = assertThrows(InvalidRequestException.class,
                () -> players.createHero(adam.id(), new Requests.CreateHero(
                        "Thorin", "dragon", "guerrier", HeroFixture.someCharacteristics())));
        assertThat(error.getMessage()).contains("species");
    }

    @Test
    void lobby_withFivePlayers_refusesTheFifth() {
        LobbyView lobby = lobbies.create(new Requests.CreateLobby(
                players.createPlayer(new Requests.CreatePlayer("J1")).id(), "Taverne"));
        for (String name : new String[] {"J2", "J3", "J4"}) {
            lobbies.join(lobby.id(), new Requests.JoinLobby(players.createPlayer(new Requests.CreatePlayer(name)).id()));
        }
        String fifth = players.createPlayer(new Requests.CreatePlayer("J5")).id();

        assertThrows(LobbyFullException.class, () -> lobbies.join(lobby.id(), new Requests.JoinLobby(fifth)));
    }

    @Test
    void domainErrors_areTranslatedToHttpStatuses() {
        assertThat(ApiExceptionHandler.statusOf(new PlayerNotFoundException("x"))).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(ApiExceptionHandler.statusOf(new HeroNotOwnedException("x"))).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(ApiExceptionHandler.statusOf(new LobbyFullException(4))).isEqualTo(HttpStatus.CONFLICT);
        assertThat(ApiExceptionHandler.statusOf(new TurnActionInvalidException("x"))).isEqualTo(HttpStatus.CONFLICT);
        assertThat(ApiExceptionHandler.statusOf(new HeroNameInvalidException("x"))).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
