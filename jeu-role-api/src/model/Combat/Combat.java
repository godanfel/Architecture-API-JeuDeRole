package model.Combat;

import model.Dice.DiceRoller;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import model.Exceptions.CombatEndedException;
import model.Exceptions.CombatInvalidException;

public class Combat {

    private final List<Fighter> heroes;
    private final List<Fighter> creatures;
    private final List<Fighter> initiativeOrder;
    private final DiceRoller dice;
    private CombatResult result;
    private int currentRound;
    private int currentTurnIndex;

    public Combat(
            List<Fighter> heroes,
            List<Fighter> creatures,
            DiceRoller dice
    ) {
        if (heroes == null || heroes.isEmpty()
                || creatures == null || creatures.isEmpty()) {
            throw new CombatInvalidException(
                    "Le combat doit avoir deux camps non vides."
            );
        }

        this.heroes = List.copyOf(heroes);
        this.creatures = List.copyOf(creatures);
        this.dice = dice;

        this.initiativeOrder = new ArrayList<>();

        this.result = CombatResult.IN_PROGRESS;
        this.currentRound = 1;
        this.currentTurnIndex = 0;
    }

    /**
     * Détermine l'ordre d'initiative : un seul jet de d20 par participant (héros d'abord,
     * puis créatures), plus son bonus d'initiative. Le plus haut résultat joue en premier ;
     * en cas d'égalité, l'ordre de départ est conservé.
     */
    public void start() {
        List<Fighter> participants = new ArrayList<>(heroes);
        participants.addAll(creatures);

        Map<Fighter, Integer> initiatives = new IdentityHashMap<>();
        for (Fighter participant : participants) {
            initiatives.put(participant, dice.roll(20) + participant.initiativeBonus());
        }

        participants.sort(
                Comparator.comparingInt((Fighter participant) -> initiatives.get(participant)).reversed()
        );

        initiativeOrder.clear();
        initiativeOrder.addAll(participants);
        currentRound = 1;
        currentTurnIndex = 0;
    }

    public Fighter currentParticipant() {
        ensureCombatInProgress();
        ensureStarted();

        skipDefeatedParticipants();

        return initiativeOrder.get(currentTurnIndex);
    }

    public void endTurn() {

        ensureCombatInProgress();
        ensureStarted();

        currentTurnIndex++;

        if (currentTurnIndex >= initiativeOrder.size()) {
            currentTurnIndex = 0;
            currentRound++;
        }

        skipDefeatedParticipants();
    }

    public void checkEndOfCombat() {

        boolean allCreaturesDefeated =
                creatures.stream().allMatch(
                        Fighter::isOutOfCombat
                );

        boolean allHeroesDefeated =
                heroes.stream().allMatch(
                        Fighter::isOutOfCombat
                );

        if (allCreaturesDefeated) {
            result = CombatResult.HEROES_VICTORY;
        } else if (allHeroesDefeated) {
            result = CombatResult.CREATURES_VICTORY;
        }
    }

    public void ensureCombatInProgress() {

        if (result != CombatResult.IN_PROGRESS) {
            throw new CombatEndedException(
                    "Le combat est terminé."
            );
        }
    }

    private void ensureStarted() {

        if (initiativeOrder.isEmpty()) {
            throw new CombatInvalidException(
                    "Le combat n'a pas encore commencé."
            );
        }
    }

    private void skipDefeatedParticipants() {

        int checked = 0;

        while (checked < initiativeOrder.size()
                && initiativeOrder.get(currentTurnIndex)
                        .isOutOfCombat()) {

            currentTurnIndex++;

            if (currentTurnIndex >= initiativeOrder.size()) {
                currentTurnIndex = 0;
                currentRound++;
            }

            checked++;
        }
    }

    public CombatResult result() {
        return result;
    }

    public int currentRound() {
        return currentRound;
    }

    public List<Fighter> initiativeOrder() {
        return List.copyOf(initiativeOrder);
    }

    public List<Fighter> heroes() {
        return heroes;
    }

    public List<Fighter> creatures() {
        return creatures;
    }
}
