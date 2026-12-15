package model.Bestiary;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Combat.CreatureBehavior;
import model.Exceptions.CreatureNotFoundException;

public final class InMemoryBestiary implements Bestiary {

    public static final String GOBELIN = "Gobelin";
    public static final String ORC = "Orc";
    public static final String TROLL = "Troll";
    public static final String GOBELIN_ROUGE = "Gobelin rouge";

    private final Map<String, CreatureDefinition> definitions = new LinkedHashMap<>();

    public InMemoryBestiary() {
        add(new CreatureDefinition(GOBELIN, 7, 12, 2, 50, 3,
                new DamageRoll(1, 6, 1), CreatureBehavior.WEAKEST_TARGET));
        add(new CreatureDefinition(ORC, 15, 13, 1, 100, 4,
                new DamageRoll(1, 8, 2), CreatureBehavior.STRONGEST_TARGET));
        add(new CreatureDefinition(TROLL, 35, 15, 0, 300, 6,
                new DamageRoll(2, 6, 3), CreatureBehavior.RANDOM_TARGET));
        // Story 3 : valeurs proposées au client, à confirmer.
        add(new CreatureDefinition(GOBELIN_ROUGE, 10, 12, 1, 75, 3,
                new DamageRoll(1, 4, 1), CreatureBehavior.ENRAGE_ALLIES));
    }

    private void add(CreatureDefinition definition) {
        definitions.put(definition.name(), definition);
    }

    @Override
    public CreatureDefinition find(String name) {
        CreatureDefinition definition = definitions.get(name);
        if (definition == null) {
            throw new CreatureNotFoundException(name);
        }
        return definition;
    }

    @Override
    public List<CreatureDefinition> findAll() {
        return List.copyOf(definitions.values());
    }
}
