package model.Exceptions;

public class EncounterNotFoundException extends DomainException {

    public EncounterNotFoundException(String name) {
        super("Rencontre introuvable : " + name);
    }
}
