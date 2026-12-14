package model.Exceptions;

public class EncounterAlreadyWonException extends DomainException {

    public EncounterAlreadyWonException(String name) {
        super("La rencontre « " + name + " » a déjà été remportée et ne peut pas être recommencée.");
    }
}
