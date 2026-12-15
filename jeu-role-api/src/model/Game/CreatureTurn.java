package model.Game;

import java.util.List;
import model.Combat.AttackResult;

/**
 * Ce qu'une créature a fait pendant son tour, joué automatiquement par le moteur (§14) :
 * soit une attaque (targetName et attack), soit l'enragement d'alliés (enragedAllies, Story 3).
 */
public record CreatureTurn(String creatureName, String targetName, AttackResult attack,
                           List<String> enragedAllies) {

    public static CreatureTurn attack(String creatureName, String targetName, AttackResult attack) {
        return new CreatureTurn(creatureName, targetName, attack, List.of());
    }

    public static CreatureTurn enrage(String creatureName, List<String> enragedAllies) {
        return new CreatureTurn(creatureName, null, null, List.copyOf(enragedAllies));
    }
}
