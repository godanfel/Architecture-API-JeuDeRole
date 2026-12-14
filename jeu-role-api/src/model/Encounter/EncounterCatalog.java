package model.Encounter;

import java.util.List;

/** Catalogue des rencontres. Les données pourront venir d'une autre source plus tard. */
public interface EncounterCatalog {

    /** @throws model.Exceptions.EncounterNotFoundException si la rencontre n'existe pas */
    EncounterDefinition find(String name);

    List<EncounterDefinition> findAll();
}
