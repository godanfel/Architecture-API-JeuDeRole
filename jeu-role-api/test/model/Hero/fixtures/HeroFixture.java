package model.Hero.fixtures;

import java.util.EnumMap;
import java.util.Map;
import model.Hero.Hero;
import model.Hero.HeroCaracteristic;
import model.Hero.HeroClassCategory;
import model.Hero.HeroName;
import model.Hero.Species;

public final class HeroFixture {

    private static final String SOME_NAME = "Aldric";
    private static final int SOME_CHARACTERISTIC = 10;

    public static Hero aHero() {
        return new Hero(aName(), Species.HUMAIN, HeroClassCategory.GUERRIER, someCharacteristics());
    }

    public static HeroName aName() {
        return new HeroName(SOME_NAME);
    }

    public static Map<HeroCaracteristic, Integer> someCharacteristics() {
        Map<HeroCaracteristic, Integer> characteristics = new EnumMap<>(HeroCaracteristic.class);
        for (HeroCaracteristic characteristic : HeroCaracteristic.values()) {
            characteristics.put(characteristic, SOME_CHARACTERISTIC);
        }
        return characteristics;
    }

    private HeroFixture() {
    }
}
