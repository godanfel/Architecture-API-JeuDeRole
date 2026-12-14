package model.Exceptions;

public class LobbyActionInvalidException extends DomainException {

    public LobbyActionInvalidException(String reason) {
        super(reason);
    }
}
