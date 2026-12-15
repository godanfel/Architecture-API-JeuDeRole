package model.Inventory.fixtures;

import java.util.List;
import model.Dice.FixedDiceRoller;
import model.Inventory.Potion;

public final class PotionFixture {

    public static final int NUMBER_OF_DICE = 2;
    public static final int DICE_SIDES = 4;
    public static final int FLAT_BONUS = 2;

    public static final int LOWEST_ROLL = 1;
    public static final int HIGHEST_ROLL = DICE_SIDES;

    public static final int MINIMUM_HEAL = NUMBER_OF_DICE * LOWEST_ROLL + FLAT_BONUS;
    public static final int MAXIMUM_HEAL = NUMBER_OF_DICE * HIGHEST_ROLL + FLAT_BONUS;

    public static final List<Integer> EXPECTED_ROLLED_SIDES = List.of(DICE_SIDES, DICE_SIDES);

    public static Potion aPotionRollingLowest() {
        return new Potion(new FixedDiceRoller(LOWEST_ROLL));
    }

    public static Potion aPotionRollingHighest() {
        return new Potion(new FixedDiceRoller(HIGHEST_ROLL));
    }

    private PotionFixture() {
    }
}
