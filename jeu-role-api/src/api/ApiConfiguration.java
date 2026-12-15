package api;

import application.GameService;
import application.LobbyService;
import application.PlayerService;
import model.Bestiary.Bestiary;
import model.Bestiary.InMemoryBestiary;
import model.Dice.DiceRoller;
import model.Dice.RandomDiceRoller;
import model.Encounter.EncounterBoard;
import model.Encounter.EncounterCatalog;
import model.Encounter.InMemoryEncounterCatalog;
import model.Game.GameRepository;
import model.Game.InMemoryGameRepository;
import model.Hero.HeroService;
import model.Lobby.InMemoryLobbyRepository;
import model.Lobby.LobbyRepository;
import model.Player.InMemoryPlayerRepository;
import model.Player.PlayerRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Assemble le domaine pour l'API. Le domaine (model, application) ne dépend pas de Spring :
 * c'est ici seulement qu'on choisit les implémentations, par exemple les dépôts en mémoire (§17).
 * Remplacer un dépôt par une base de données ne changerait que cette classe.
 */
@Configuration
public class ApiConfiguration {

    @Bean
    public DiceRoller diceRoller() {
        return new RandomDiceRoller();
    }

    @Bean
    public HeroService heroService() {
        return new HeroService();
    }

    @Bean
    public PlayerRepository playerRepository() {
        return new InMemoryPlayerRepository();
    }

    @Bean
    public LobbyRepository lobbyRepository() {
        return new InMemoryLobbyRepository();
    }

    @Bean
    public GameRepository gameRepository() {
        return new InMemoryGameRepository();
    }

    @Bean
    public Bestiary bestiary() {
        return new InMemoryBestiary();
    }

    @Bean
    public EncounterCatalog encounterCatalog() {
        return new InMemoryEncounterCatalog();
    }

    @Bean
    public PlayerService playerService(PlayerRepository players, HeroService heroes, GameRepository games) {
        return new PlayerService(players, heroes, games);
    }

    @Bean
    public LobbyService lobbyService(
            LobbyRepository lobbies,
            PlayerRepository players,
            HeroService heroes,
            GameRepository games,
            EncounterCatalog catalog,
            Bestiary bestiary
    ) {
        return new LobbyService(lobbies, players, heroes, games, () -> new EncounterBoard(catalog, bestiary));
    }

    @Bean
    public GameService gameService(GameRepository games, DiceRoller dice) {
        return new GameService(games, dice);
    }
}
