package model.Lobby;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Exceptions.LobbyNotFoundException;

public final class InMemoryLobbyRepository implements LobbyRepository {

    private final Map<String, Lobby> lobbiesById = new LinkedHashMap<>();

    @Override
    public void save(Lobby lobby) {
        lobbiesById.put(lobby.id(), lobby);
    }

    @Override
    public Lobby get(String lobbyId) {
        Lobby lobby = lobbyId == null ? null : lobbiesById.get(lobbyId);
        if (lobby == null) {
            throw new LobbyNotFoundException(lobbyId);
        }
        return lobby;
    }

    @Override
    public List<Lobby> findAll() {
        return List.copyOf(lobbiesById.values());
    }

    @Override
    public void delete(String lobbyId) {
        lobbiesById.remove(lobbyId);
    }
}
