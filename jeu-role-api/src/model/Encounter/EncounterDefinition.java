package model.Encounter;

import java.util.List;

/** Une rencontre du catalogue : un nom et les créatures à affronter (§8). */
public record EncounterDefinition(String name, List<String> creatureNames) {

    public EncounterDefinition {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Une rencontre doit avoir un nom.");
        }
        if (creatureNames == null || creatureNames.isEmpty()) {
            throw new IllegalArgumentException("Une rencontre doit contenir au moins une créature.");
        }
        creatureNames = List.copyOf(creatureNames);
    }
}
