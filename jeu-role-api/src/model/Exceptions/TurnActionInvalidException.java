package model.Exceptions;

/** Action refusée à cause du tour : pas le tour de ce héros, ou action principale déjà utilisée (§10). */
public class TurnActionInvalidException extends DomainException {

    public TurnActionInvalidException(String reason) {
        super(reason);
    }
}
