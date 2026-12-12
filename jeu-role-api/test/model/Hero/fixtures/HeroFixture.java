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
        Map<HeroCaracteristic, Integer> characteristics = new EnumMap<>(HeroCaracteristic.class);
        for (HeroCaracteristic characteristic : HeroCaracteristic.values()) {
            characteristics.put(characteristic, SOME_CHARACTERISTIC);
        }
        return new Hero(new HeroName(SOME_NAME), Species.HUMAIN,
                HeroClassCategory.GUERRIER, characteristics);
    }

    private HeroFixture() {
    }
}
