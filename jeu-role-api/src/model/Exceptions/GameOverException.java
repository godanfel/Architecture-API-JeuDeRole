package model.Exceptions;

public class GameOverException extends DomainException {

    public GameOverException(String gameId) {
        super("La partie est terminée : " + gameId);
    }
}
