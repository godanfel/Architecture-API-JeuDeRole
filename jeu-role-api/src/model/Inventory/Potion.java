package model.Inventory;

import model.Dice.DiceRoller;
import model.Dice.RandomDiceRoller;
import model.Hero.Hero;

/**
 * Potion de soin (§7) : rend 2d4 + 2 PV, sans dépasser le maximum, puis disparaît.
 * Les dés sont fournis au moment où la potion est bue : c'est la partie qui les choisit,
 * ce qui permet de vérifier un soin précis avec des dés à valeur connue (§13).
 */
public class Potion implements Item {

    private final static int NUMBER_OF_DICE = 2;
    private final static int SIDES_OF_DICE = 4;
    private final static int DICE_FLAT_BONUS = 2;

    /** Dés fixés à la création ; null quand les dés sont fournis au moment de boire. */
    private final DiceRoller diceRoll;

    public Potion() {
        this(null);
    }

    public Potion(DiceRoller diceRoll) {
        this.diceRoll = diceRoll;
    }

    /** Points de vie rendus par cette potion : 2d4 + 2. */
    public int rollHealing(DiceRoller dice) {
        return dice.roll(NUMBER_OF_DICE, SIDES_OF_DICE) + DICE_FLAT_BONUS;
    }

    @Override
    public void use(Hero hero) {
        hero.heal(rollHealing(diceRoll != null ? diceRoll : new RandomDiceRoller()));
    }

    @Override
    public boolean isConsumedOnUse() {
        return true;
    }
}
