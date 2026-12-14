package model.Exceptions;

public class GameInvalidException extends DomainException {

    public GameInvalidException(String reason) {
        super(reason);
    }
}
