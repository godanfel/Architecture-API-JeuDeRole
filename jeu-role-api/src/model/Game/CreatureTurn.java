package model.Game;

import model.Combat.AttackResult;

/** Ce qu'une créature a fait pendant son tour, joué automatiquement par le moteur (§14). */
public record CreatureTurn(String creatureName, String targetName, AttackResult attack) {
}
