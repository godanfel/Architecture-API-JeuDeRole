package model.Exceptions;

public class LobbyNotFoundException extends DomainException {

    public LobbyNotFoundException(String lobbyId) {
        super("Lobby introuvable : " + lobbyId);
    }
}
