package model.Hero;

import model.Exceptions.DomainException;

public class HeroNameInvalidException extends DomainException {
    public HeroNameInvalidException(String s) { super(s);
    }
}
