package model.Inventory.fixtures;

import model.Hero.Hero;
import model.Hero.HeroClassCategory;
import model.Hero.Species;
import model.Hero.fixtures.HeroFixture;

public final class HealingSpyHero extends Hero {

    private int healedAmount;

    public HealingSpyHero() {
        super(HeroFixture.aName(), Species.HUMAIN, HeroClassCategory.GUERRIER,
                HeroFixture.someCharacteristics());
    }

    @Override
    public void heal(int amount) {
        this.healedAmount = amount;
    }

    public int healedAmount() {
        return healedAmount;
    }
}
