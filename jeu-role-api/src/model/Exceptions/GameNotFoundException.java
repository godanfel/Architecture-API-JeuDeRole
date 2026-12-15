package model.Exceptions;

public class GameNotFoundException extends DomainException {

    public GameNotFoundException(String gameId) {
        super("Partie introuvable : " + gameId);
    }
}
