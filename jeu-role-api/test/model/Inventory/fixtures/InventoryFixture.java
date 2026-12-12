package model.Inventory.fixtures;

import model.Inventory.Inventory;

public final class InventoryFixture {

    public static final int MAXIMUM_ITEMS = 10;
    public static final int ONE_SLOT_LEFT = MAXIMUM_ITEMS - 1;

    public static FakeItem aConsumableItem() {
        return new FakeItem(true);
    }

    public static FakeItem aNonConsumableItem() {
        return new FakeItem(false);
    }

    public static Inventory anInventoryWith(int itemCount) {
        Inventory inventory = new Inventory();
        for (int i = 0; i < itemCount; i++) {
            inventory.addItem(aNonConsumableItem());
        }
        return inventory;
    }

    private InventoryFixture() {
    }
}
