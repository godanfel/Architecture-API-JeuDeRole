package model.Resources;

import model.Exceptions.DomainException;

public class HealthInvalidException extends DomainException {
    public HealthInvalidException(String s) {
        super(s);
    }
}
