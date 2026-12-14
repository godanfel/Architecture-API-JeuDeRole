package model.Hero;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Exceptions.HeroNameAlreadyUsedException;

public final class HeroService {

    private final Map<HeroName, Hero> heroesByName = new LinkedHashMap<>();

    public Hero createHero(
            String name,
            Species species,
            HeroClass heroClass,
            Map<HeroCaracteristic, Integer> rawCharacteristics
    ) {
        HeroName heroName = new HeroName(name);

        if (heroesByName.containsKey(heroName)) {
            throw new HeroNameAlreadyUsedException(heroName.value());
        }

        Hero hero = new Hero(heroName, species, heroClass, rawCharacteristics);
        heroesByName.put(heroName, hero);
        return hero;
    }

    public List<Hero> findAll() {
        return List.copyOf(heroesByName.values());
    }
}
