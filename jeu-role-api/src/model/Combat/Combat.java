package model.Combat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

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
            throw new IllegalArgumentException(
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

    public void start() {

        initiativeOrder.clear();

        initiativeOrder.addAll(heroes);
        initiativeOrder.addAll(creatures);

        initiativeOrder.sort(
                Comparator.comparingInt(
                        participant ->
                                dice.roll(20)
                                + participant.initiativeBonus()
                ).reversed()
        );
    }

    public Fighter currentParticipant() {
        ensureCombatInProgress();

        skipDefeatedParticipants();

        return initiativeOrder.get(currentTurnIndex);
    }

    public void endTurn() {

        ensureCombatInProgress();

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
            throw new IllegalStateException(
                    "Le combat est terminé."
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