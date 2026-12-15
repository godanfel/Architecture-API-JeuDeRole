package application;

import java.util.List;
import java.util.function.Supplier;
import model.Encounter.EncounterBoard;
import model.Exceptions.HeroNotOwnedException;
import model.Game.Game;
import model.Game.GameRepository;
import model.Hero.Hero;
import model.Hero.HeroName;
import model.Hero.HeroService;
import model.Lobby.Lobby;
import model.Lobby.LobbyRepository;
import model.Player.PlayerRepository;

/** Cas d'utilisation du lobby : créer, rejoindre, quitter, choisir un héros, lancer la partie (§2, §18). */
public final class LobbyService {

    private final LobbyRepository lobbies;
    private final PlayerRepository players;
    private final HeroService heroes;
    private final GameRepository games;
    private final Supplier<EncounterBoard> newEncounterBoard;

    /**
     * @param newEncounterBoard fabrique les rencontres d'une nouvelle partie : chaque partie
     *                          a les siennes, puisqu'une rencontre remportée ne l'est que
     *                          dans sa partie (§8)
     */
    public LobbyService(
            LobbyRepository lobbies,
            PlayerRepository players,
            HeroService heroes,
            GameRepository games,
            Supplier<EncounterBoard> newEncounterBoard
    ) {
        this.lobbies = lobbies;
        this.players = players;
        this.heroes = heroes;
        this.games = games;
        this.newEncounterBoard = newEncounterBoard;
    }

    public Lobby createLobby(String creatorId, String lobbyName) {
        players.get(creatorId);
        Lobby lobby = new Lobby(lobbyName, creatorId);
        lobbies.save(lobby);
        return lobby;
    }

    public Lobby getLobby(String lobbyId) {
        return lobbies.get(lobbyId);
    }

    public List<Lobby> findAll() {
        return lobbies.findAll();
    }

    public Lobby join(String lobbyId, String playerId) {
        players.get(playerId);
        Lobby lobby = lobbies.get(lobbyId);
        lobby.join(playerId);
        lobbies.save(lobby);
        return lobby;
    }

    /** Le dernier joueur qui quitte un lobby le supprime. */
    public void leave(String lobbyId, String playerId) {
        Lobby lobby = lobbies.get(lobbyId);
        lobby.leave(playerId);
        if (lobby.isEmpty()) {
            lobbies.delete(lobbyId);
        } else {
            lobbies.save(lobby);
        }
    }

    /** @throws HeroNotOwnedException si le héros n'appartient pas au joueur */
    public Lobby selectHero(String lobbyId, String playerId, String heroName) {
        HeroName name = new HeroName(heroName);
        if (!players.get(playerId).owns(name)) {
            throw new HeroNotOwnedException(name.value());
        }
        Lobby lobby = lobbies.get(lobbyId);
        lobby.selectHero(playerId, name);
        lobbies.save(lobby);
        return lobby;
    }

    /** Lance la partie : les héros choisis forment le groupe (§2). */
    public Game startGame(String lobbyId) {
        Lobby lobby = lobbies.get(lobbyId);
        List<Hero> party = lobby.start().stream()
                .map(heroes::get)
                .toList();
        lobbies.save(lobby);

        Game game = new Game(lobby.id(), party, newEncounterBoard.get());
        games.save(game);
        return game;
    }
}
