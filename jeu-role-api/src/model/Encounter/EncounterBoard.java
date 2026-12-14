package model.Encounter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import model.Bestiary.Bestiary;
import model.Bestiary.Creature;
import model.Exceptions.EncounterAlreadyWonException;

/**
 * Les rencontres d'une partie : lesquelles sont disponibles, lesquelles sont remportées.
 * Une rencontre remportée ne peut pas être recommencée dans la même partie (§8).
 */
public final class EncounterBoard {

    private final EncounterCatalog catalog;
    private final Bestiary bestiary;
    private final Set<String> wonEncounters = new LinkedHashSet<>();

    public EncounterBoard(EncounterCatalog catalog, Bestiary bestiary) {
        this.catalog = catalog;
        this.bestiary = bestiary;
    }

    /** Rencontres pas encore remportées. */
    public List<EncounterDefinition> availableEncounters() {
        return catalog.findAll().stream()
                .filter(encounter -> !wonEncounters.contains(encounter.name()))
                .toList();
    }

    public Set<String> wonEncounters() {
        return Collections.unmodifiableSet(wonEncounters);
    }

    public boolean isWon(String encounterName) {
        catalog.find(encounterName);
        return wonEncounters.contains(encounterName);
    }

    /**
     * Crée des créatures neuves pour la rencontre. Les créatures du même type sont
     * nommées « Gobelin A », « Gobelin B », etc.
     *
     * @throws model.Exceptions.EncounterNotFoundException si la rencontre n'existe pas
     * @throws EncounterAlreadyWonException si elle a déjà été remportée
     */
    public List<Creature> spawnCreatures(String encounterName) {
        EncounterDefinition encounter = catalog.find(encounterName);
        ensureNotWon(encounter.name());

        Map<String, Integer> totals = new HashMap<>();
        for (String creatureName : encounter.creatureNames()) {
            totals.merge(creatureName, 1, Integer::sum);
        }

        Map<String, Integer> seen = new HashMap<>();
        List<Creature> creatures = new ArrayList<>();
        for (String creatureName : encounter.creatureNames()) {
            int index = seen.merge(creatureName, 1, Integer::sum);
            String displayName = totals.get(creatureName) > 1
                    ? creatureName + " " + (char) ('A' + index - 1)
                    : creatureName;
            creatures.add(bestiary.find(creatureName).spawn(displayName));
        }
        return creatures;
    }

    /** À appeler quand les héros remportent le combat de cette rencontre. */
    public void markWon(String encounterName) {
        EncounterDefinition encounter = catalog.find(encounterName);
        ensureNotWon(encounter.name());
        wonEncounters.add(encounter.name());
    }

    private void ensureNotWon(String encounterName) {
        if (wonEncounters.contains(encounterName)) {
            throw new EncounterAlreadyWonException(encounterName);
        }
    }
}
