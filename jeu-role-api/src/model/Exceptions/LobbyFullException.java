package model.Exceptions;

public class LobbyFullException extends DomainException {

    public LobbyFullException(int maxPlayers) {
        super("Le lobby est plein (" + maxPlayers + " joueurs maximum).");
    }
}
