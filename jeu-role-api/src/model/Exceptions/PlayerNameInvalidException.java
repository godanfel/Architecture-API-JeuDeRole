package model.Exceptions;

public class PlayerNameInvalidException extends DomainException {

    public PlayerNameInvalidException(String reason) {
        super("Nom de joueur invalide : " + reason);
    }
}
