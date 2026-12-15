package model.Encounter;

import static model.Bestiary.InMemoryBestiary.GOBELIN;
import static model.Bestiary.InMemoryBestiary.GOBELIN_ROUGE;
import static model.Bestiary.InMemoryBestiary.ORC;
import static model.Bestiary.InMemoryBestiary.TROLL;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Exceptions.EncounterNotFoundException;

public final class InMemoryEncounterCatalog implements EncounterCatalog {

    public static final String PATROUILLE_GOBELINE = "Patrouille gobeline";
    public static final String CAMPEMENT_ORC = "Campement orc";
    public static final String ANTRE_DU_TROLL = "Antre du Troll";
    /** Story 3 : rencontre proposée au client. */
    public static final String HORDE_ENRAGEE = "Horde enragée";

    private final Map<String, EncounterDefinition> encounters = new LinkedHashMap<>();

    public InMemoryEncounterCatalog() {
        add(new EncounterDefinition(PATROUILLE_GOBELINE, List.of(GOBELIN, GOBELIN, GOBELIN)));
        add(new EncounterDefinition(CAMPEMENT_ORC, List.of(ORC, ORC, GOBELIN)));
        add(new EncounterDefinition(ANTRE_DU_TROLL, List.of(TROLL)));
        add(new EncounterDefinition(HORDE_ENRAGEE, List.of(GOBELIN, GOBELIN, GOBELIN_ROUGE)));
    }

    private void add(EncounterDefinition definition) {
        encounters.put(definition.name(), definition);
    }

    @Override
    public EncounterDefinition find(String name) {
        EncounterDefinition definition = encounters.get(name);
        if (definition == null) {
            throw new EncounterNotFoundException(name);
        }
        return definition;
    }

    @Override
    public List<EncounterDefinition> findAll() {
        return List.copyOf(encounters.values());
    }
}
