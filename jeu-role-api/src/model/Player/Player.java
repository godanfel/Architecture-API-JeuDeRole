package model.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import model.Exceptions.PlayerNameInvalidException;
import model.Hero.HeroName;

/**
 * Un joueur et les héros qu'il a créés (§2). Le joueur ne garde que les noms de ses héros :
 * les héros eux-mêmes sont conservés par HeroService.
 */
public final class Player {

    public static final int MAX_NAME_LENGTH = 30;

    private final String id;
    private final String name;
    private final List<HeroName> heroNames = new ArrayList<>();

    public Player(String name) {
        this(UUID.randomUUID().toString(), name);
    }

    Player(String id, String name) {
        if (name == null || name.isBlank()) {
            throw new PlayerNameInvalidException("le nom est obligatoire.");
        }
        String trimmed = name.trim();
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new PlayerNameInvalidException(MAX_NAME_LENGTH + " caractères maximum.");
        }
        this.id = id;
        this.name = trimmed;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public List<HeroName> heroNames() {
        return List.copyOf(heroNames);
    }

    public void addHero(HeroName heroName) {
        if (!heroNames.contains(heroName)) {
            heroNames.add(heroName);
        }
    }

    public boolean owns(HeroName heroName) {
        return heroNames.contains(heroName);
    }
}
