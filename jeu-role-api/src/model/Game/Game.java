package model.Game;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import model.Bestiary.Creature;
import model.Combat.Combat;
import model.Combat.CombatResult;
import model.Combat.Fighter;
import model.Dice.DiceRoller;
import model.Encounter.EncounterBoard;
import model.Encounter.EncounterDefinition;
import model.Exceptions.ActiveCombatException;
import model.Exceptions.GameInvalidException;
import model.Exceptions.GameOverException;
import model.Hero.Hero;
import model.Progression.ExperienceDistributor;

/**
 * Une partie (§2) : le groupe de héros issu du lobby, les rencontres de la partie
 * et au plus un combat actif à la fois.
 */
public final class Game {

    private final String id;
    private final String lobbyId;
    private final List<Hero> party;
    private final EncounterBoard encounters;
    private final ExperienceDistributor experienceDistributor = new ExperienceDistributor();

    private GameStatus status = GameStatus.IN_PROGRESS;
    /** Dernier combat lancé ; son résultat est conservé après sa fin (§15). */
    private Combat currentCombat;
    private String currentEncounterName;

    public Game(String lobbyId, List<Hero> party, EncounterBoard encounters) {
        if (party == null || party.isEmpty()) {
            throw new GameInvalidException("Une partie demande au moins un héros.");
        }
        this.id = UUID.randomUUID().toString();
        this.lobbyId = lobbyId;
        this.party = List.copyOf(party);
        this.encounters = encounters;
    }

    public List<EncounterDefinition> availableEncounters() {
        return encounters.availableEncounters();
    }

    /**
     * Commence une rencontre : crée ses créatures et lance le combat (initiative comprise).
     *
     * @throws GameOverException si la partie est terminée
     * @throws ActiveCombatException si un combat est déjà en cours (§2)
     * @throws model.Exceptions.EncounterAlreadyWonException si la rencontre est déjà remportée
     */
    public Combat startEncounter(String encounterName, DiceRoller dice) {
        ensureInProgress();
        if (hasActiveCombat()) {
            throw new ActiveCombatException("Un combat est déjà en cours dans cette partie.");
        }
        List<Creature> creatures = encounters.spawnCreatures(encounterName);

        Combat combat = new Combat(
                new ArrayList<Fighter>(party),
                new ArrayList<Fighter>(creatures),
                dice
        );
        combat.start();

        currentCombat = combat;
        currentEncounterName = encounterName;
        return combat;
    }

    /**
     * À appeler après toute action qui peut mettre un participant hors combat.
     * Si le combat vient de se terminer : victoire → rencontre remportée et expérience
     * distribuée ; défaite → la partie prend fin.
     */
    public void resolveCombatIfOver() {
        Combat combat = activeCombat();
        combat.checkEndOfCombat();

        if (combat.result() == CombatResult.HEROES_VICTORY) {
            encounters.markWon(currentEncounterName);
            experienceDistributor.distribute(combat);
        } else if (combat.result() == CombatResult.CREATURES_VICTORY) {
            status = GameStatus.OVER;
        }
    }

    /** @throws ActiveCombatException si aucun combat n'est en cours */
    public Combat activeCombat() {
        if (!hasActiveCombat()) {
            throw new ActiveCombatException("Aucun combat n'est en cours dans cette partie.");
        }
        return currentCombat;
    }

    public boolean hasActiveCombat() {
        return currentCombat != null && currentCombat.result() == CombatResult.IN_PROGRESS;
    }

    /** Le combat en cours ou le dernier combat terminé, s'il y en a eu un. */
    public Optional<Combat> lastCombat() {
        return Optional.ofNullable(currentCombat);
    }

    public Optional<String> currentEncounterName() {
        return Optional.ofNullable(currentEncounterName);
    }

    public String id() {
        return id;
    }

    public String lobbyId() {
        return lobbyId;
    }

    public List<Hero> party() {
        return party;
    }

    public GameStatus status() {
        return status;
    }

    public boolean isOver() {
        return status == GameStatus.OVER;
    }

    private void ensureInProgress() {
        if (isOver()) {
            throw new GameOverException(id);
        }
    }
}
