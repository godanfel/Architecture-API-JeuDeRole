package model.Exceptions;

public class HeroNameAlreadyUsedException extends DomainException {

    public HeroNameAlreadyUsedException(String name) {
        super("Un héros nommé « " + name + " » existe déjà.");
    }
}
