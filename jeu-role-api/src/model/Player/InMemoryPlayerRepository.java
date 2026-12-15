package model.Player;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Exceptions.PlayerNotFoundException;

/** Joueurs conservés en mémoire tant que le serveur tourne (§17). */
public final class InMemoryPlayerRepository implements PlayerRepository {

    private final Map<String, Player> playersById = new LinkedHashMap<>();

    @Override
    public void save(Player player) {
        playersById.put(player.id(), player);
    }

    @Override
    public Player get(String playerId) {
        Player player = playerId == null ? null : playersById.get(playerId);
        if (player == null) {
            throw new PlayerNotFoundException(playerId);
        }
        return player;
    }

    @Override
    public List<Player> findAll() {
        return List.copyOf(playersById.values());
    }
}
