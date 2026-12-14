package model.Exceptions;

public class HeroNotOwnedException extends DomainException {

    public HeroNotOwnedException(String heroName) {
        super("Ce héros n'appartient pas au joueur : " + heroName);
    }
}
