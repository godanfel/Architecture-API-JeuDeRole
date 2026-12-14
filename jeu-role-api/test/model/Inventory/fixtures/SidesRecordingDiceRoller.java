package model.Inventory.fixtures;

import java.util.ArrayList;
import java.util.List;
import model.Dice.DiceRoller;

public final class SidesRecordingDiceRoller implements DiceRoller {

    private final List<Integer> rolledSides = new ArrayList<>();

    @Override
    public int roll(int sides) {
        rolledSides.add(sides);
        return PotionFixture.LOWEST_ROLL;
    }

    public List<Integer> rolledSides() {
        return rolledSides;
    }
}
