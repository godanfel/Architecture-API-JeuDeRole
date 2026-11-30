
package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class HeroService {

    private final List<Hero> heroes = new ArrayList<>();

    public Hero createHero(
            String name,
            Species species,
            HeroClass heroClass,
            Map<HeroCaracteristic, Integer> rawCharacteristics
    ) {

        HeroName heroName = new HeroName(name);

        if (nameAlreadyExists(heroName)) {
            throw new IllegalArgumentException(
                    "Un héros portant ce nom existe déjà."
            );
        }

        Hero hero = new Hero(
                heroName,
                species,
                heroClass,
                rawCharacteristics
        );

        heroes.add(hero);

        return hero;
    }

    private boolean nameAlreadyExists(HeroName name) {

        return heroes.stream()
                .anyMatch(hero -> hero.getName().equals(name));
    }

    public List<Hero> findAll() {
        return List.copyOf(heroes);
    }
}
