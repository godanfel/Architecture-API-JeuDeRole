package model.Game;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Exceptions.GameNotFoundException;

public final class InMemoryGameRepository implements GameRepository {

    private final Map<String, Game> gamesById = new LinkedHashMap<>();

    @Override
    public void save(Game game) {
        gamesById.put(game.id(), game);
    }

    @Override
    public Game get(String gameId) {
        Game game = gameId == null ? null : gamesById.get(gameId);
        if (game == null) {
            throw new GameNotFoundException(gameId);
        }
        return game;
    }

    @Override
    public List<Game> findAll() {
        return List.copyOf(gamesById.values());
    }
}
