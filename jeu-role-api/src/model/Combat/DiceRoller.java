package model.Combat;

public interface DiceRoller {

    int roll(int sides);

    default int roll(int numberOfDice, int sides) {

        int total = 0;

        for (int i = 0; i < numberOfDice; i++) {
            total += roll(sides);
        }

        return total;
    }
}