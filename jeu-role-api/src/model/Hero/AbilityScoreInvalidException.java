package model.Hero;

import model.Exceptions.DomainException;

public class AbilityScoreInvalidException extends DomainException {
    public AbilityScoreInvalidException(String s) {
        super(s);
    }
}
