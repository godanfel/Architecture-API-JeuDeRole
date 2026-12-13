
package model.Lobby;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LobbyManager {

    // Un seul lobby peut exister à la fois
    private Lobby lobby;

    // Constructeur
    public LobbyManager() {
        this.lobby = null;
    }

    // Créer un lobby
    public Lobby createLobby(String name, String creatorId) {

        if (lobby != null) {
            throw new IllegalStateException(
                    "Un lobby existe déjà."
            );
        }

        if (name == null || name.isBlank()
                || creatorId == null || creatorId.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom et le créateur sont obligatoires."
            );
        }

        lobby = new Lobby(name, creatorId);

        return lobby;
    }

    // Consulter tous les lobbies
    public List<Lobby> getAllLobbies() {

        List<Lobby> lobbies = new ArrayList<>();

        if (lobby != null) {
            lobbies.add(lobby);
        }

        return lobbies;
    }

    // Consulter un lobby par son identifiant
    public Optional<Lobby> getLobbyById(String lobbyId) {

        if (lobby == null || lobbyId == null) {
            return Optional.empty();
        }

        if (lobby.getId().equals(lobbyId)) {
            return Optional.of(lobby);
        }

        return Optional.empty();
    }

    // Rejoindre un lobby
    public boolean joinLobby(String lobbyId, String playerId) {

        if (lobby == null) {
            return false;
        }

        if (!lobby.getId().equals(lobbyId)) {
            return false;
        }

        if (lobby.getStatus() != LobbyStatus.WAITING) {
            return false;
        }

        return lobby.addPlayer(playerId);
    }

    // Quitter un lobby
    public boolean leaveLobby(String lobbyId, String playerId) {

        if (lobby == null || !lobby.getId().equals(lobbyId)) {
            return false;
        }

        return lobby.removePlayer(playerId);
    }

    // Lancer la partie
    public boolean launchGame(String lobbyId) {

        if (lobby == null || !lobby.getId().equals(lobbyId)) {
            return false;
        }

        if (lobby.getStatus() != LobbyStatus.WAITING) {
            return false;
        }

        if (lobby.getPlayerCount() < 2) {
            return false;
        }

        lobby.setStatus(LobbyStatus.IN_GAME);

        return true;
    }

    // Supprimer le lobby
    public boolean deleteLobby(String lobbyId) {

        if (lobby == null || !lobby.getId().equals(lobbyId)) {
            return false;
        }

        lobby = null;

        return true;
    }

    // Vérifier si un lobby existe
    public boolean hasLobby() {
        return lobby != null;
    }
}
