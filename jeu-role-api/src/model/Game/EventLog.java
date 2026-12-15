package model.Game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Journal des événements d'une partie (§16) : des phrases lisibles, dans l'ordre où
 * les événements se sont produits. Les clients peuvent le lire, jamais le modifier.
 */
public final class EventLog {

    private final List<String> entries = new ArrayList<>();

    void add(String entry) {
        entries.add(entry);
    }

    /** Les événements, du plus ancien au plus récent (vue en lecture seule). */
    public List<String> entries() {
        return Collections.unmodifiableList(entries);
    }
}
