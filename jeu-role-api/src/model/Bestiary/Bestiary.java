package model.Bestiary;

import java.util.List;

/**
 * Catalogue des créatures. Le combat ne dépend que de cette interface : les données
 * peuvent venir de la mémoire, d'un fichier JSON ou d'une base de données (§17).
 */
public interface Bestiary {

    /** @throws model.Exceptions.CreatureNotFoundException si la créature n'existe pas */
    CreatureDefinition find(String name);

    List<CreatureDefinition> findAll();
}
