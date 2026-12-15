package model.Inventory;

import model.Exceptions.DomainException;

public class ItemInvalidException extends DomainException {
    public ItemInvalidException(String s) { super(s);
    }
}
