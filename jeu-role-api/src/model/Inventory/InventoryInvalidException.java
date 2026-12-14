package model.Inventory;

import model.Exceptions.DomainException;

public class InventoryInvalidException extends DomainException {
    public InventoryInvalidException(String s) { super(s);
    }
}
