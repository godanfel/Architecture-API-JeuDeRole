package model.Inventory.fixtures;

import model.Hero.Hero;
import model.Inventory.Item;

public final class FakeItem implements Item {

    private final boolean consumedOnUse;
    private Hero usedBy;

    public FakeItem(boolean consumedOnUse) {
        this.consumedOnUse = consumedOnUse;
    }

    @Override
    public void use(Hero hero) {
        this.usedBy = hero;
    }

    @Override
    public boolean isConsumedOnUse() {
        return consumedOnUse;
    }

    public Hero usedBy() {
        return usedBy;
    }
}
