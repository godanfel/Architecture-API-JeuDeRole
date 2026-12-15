package model.Exceptions;

public class PlayerNotFoundException extends DomainException {

    public PlayerNotFoundException(String playerId) {
        super("Joueur introuvable : " + playerId);
    }
}
