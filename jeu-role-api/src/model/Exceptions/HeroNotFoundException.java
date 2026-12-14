package model.Exceptions;

public class HeroNotFoundException extends DomainException {

    public HeroNotFoundException(String heroName) {
        super("Héros introuvable : " + heroName);
    }
}
