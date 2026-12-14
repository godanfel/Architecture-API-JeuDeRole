package model.Lobby;

import java.util.List;
import model.Exceptions.LobbyNotFoundException;

public interface LobbyRepository {

    void save(Lobby lobby);

    /** @throws LobbyNotFoundException si aucun lobby ne porte cet identifiant */
    Lobby get(String lobbyId);

    List<Lobby> findAll();

    void delete(String lobbyId);
}
