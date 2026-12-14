package model.Hero;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import model.Dice.FixedDiceRoller;
import model.Exceptions.ParticipantOutOfCombatException;
import model.Hero.fixtures.HeroFixture;
import model.Inventory.InventoryInvalidException;
import model.Inventory.Potion;
import org.junit.jupiter.api.Test;

/** Héros de test : 12 PV maximum. Avec des d4 qui donnent 3, une potion rend 3 + 3 + 2 = 8 PV. */
class HeroPotionTest {

    private final Hero hero = HeroFixture.aHero();
    private final FixedDiceRoller threes = new FixedDiceRoller(3);

    @Test
    void drinkPotion_heals2d4Plus2_andRemovesThePotion() {
        Potion potion = new Potion();
        hero.getInventory().addItem(potion);
        hero.takeDamage(10);

        int healed = hero.drinkPotion(threes);

        assertThat(healed).isEqualTo(8);
        assertThat(hero.getCurrentHP()).isEqualTo(10);
        assertThat(hero.getInventory().contains(potion)).isFalse();
    }

    @Test
    void drinkPotion_neverHealsAboveMaximum() {
        hero.getInventory().addItem(new Potion());
        hero.takeDamage(3);

        int healed = hero.drinkPotion(threes);

        assertThat(healed).isEqualTo(3);
        assertThat(hero.getCurrentHP()).isEqualTo(12);
    }

    @Test
    void drinkPotion_withoutPotion_isRefused() {
        assertThrows(InventoryInvalidException.class, () -> hero.drinkPotion(threes));
    }

    @Test
    void drinkPotion_atZeroHp_isRefusedAndKeepsThePotion() {
        Potion potion = new Potion();
        hero.getInventory().addItem(potion);
        hero.takeDamage(12);

        assertThrows(ParticipantOutOfCombatException.class, () -> hero.drinkPotion(threes));
        assertThat(hero.getInventory().contains(potion)).isTrue();
    }
}
