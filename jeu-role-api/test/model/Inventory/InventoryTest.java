package model.Inventory;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import model.Hero.Hero;
import model.Hero.fixtures.HeroFixture;
import model.Inventory.fixtures.FakeItem;
import model.Inventory.fixtures.InventoryFixture;
import org.junit.jupiter.api.Test;

class InventoryTest {

    @Test
    void new_always_isEmpty() {
        Inventory inventory = new Inventory();

        assertThat(inventory.getItemList()).isEmpty();
    }

    @Test
    void addItem_belowCapacity_addsItem() {
        Inventory inventory = new Inventory();
        FakeItem item = InventoryFixture.aNonConsumableItem();

        inventory.addItem(item);

        assertThat(inventory.contains(item)).isTrue();
    }

    @Test
    void addItem_atLastFreeSlot_isAccepted() {
        Inventory inventory = InventoryFixture.anInventoryWith(InventoryFixture.ONE_SLOT_LEFT);

        inventory.addItem(InventoryFixture.aNonConsumableItem());

        assertThat(inventory.getItemList()).hasSize(InventoryFixture.MAXIMUM_ITEMS);
    }

    @Test
    void addItem_beyondCapacity_isRefused() {
        Inventory inventory = InventoryFixture.anInventoryWith(InventoryFixture.MAXIMUM_ITEMS);
        FakeItem extraItem = InventoryFixture.aNonConsumableItem();

        assertThrows(InventoryInvalidException.class, () -> inventory.addItem(extraItem));
    }

    @Test
    void useItem_notOwned_isRefused() {
        Inventory inventory = new Inventory();
        FakeItem notOwnedItem = InventoryFixture.aNonConsumableItem();
        Hero hero = HeroFixture.aHero();

        assertThrows(InventoryInvalidException.class, () -> inventory.useItem(notOwnedItem, hero));
    }

    @Test
    void useItem_ownedItem_usesItOnHero() {
        Inventory inventory = new Inventory();
        FakeItem item = InventoryFixture.aNonConsumableItem();
        inventory.addItem(item);
        Hero hero = HeroFixture.aHero();

        inventory.useItem(item, hero);

        assertThat(item.usedBy()).isSameInstanceAs(hero);
    }

    @Test
    void useItem_consumable_isRemoved() {
        Inventory inventory = new Inventory();
        FakeItem item = InventoryFixture.aConsumableItem();
        inventory.addItem(item);

        inventory.useItem(item, HeroFixture.aHero());

        assertThat(inventory.contains(item)).isFalse();
    }

    @Test
    void useItem_nonConsumable_isKept() {
        Inventory inventory = new Inventory();
        FakeItem item = InventoryFixture.aNonConsumableItem();
        inventory.addItem(item);

        inventory.useItem(item, HeroFixture.aHero());

        assertThat(inventory.contains(item)).isTrue();
    }

    @Test
    void getItemList_always_isUnmodifiable() {
        Inventory inventory = new Inventory();
        FakeItem item = InventoryFixture.aNonConsumableItem();

        assertThrows(UnsupportedOperationException.class,
                () -> inventory.getItemList().add(item));
    }
}
