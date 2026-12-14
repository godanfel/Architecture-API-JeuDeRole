package model.Exceptions;

public class CreatureNotFoundException extends DomainException {

    public CreatureNotFoundException(String name) {
        super("Créature introuvable dans le bestiaire : " + name);
    }
}
