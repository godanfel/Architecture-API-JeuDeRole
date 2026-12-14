package model.Game;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import model.Bestiary.Creature;
import model.Combat.AttackResult;
import model.Combat.AttackService;
import model.Combat.Combat;
import model.Combat.CombatResult;
import model.Combat.Fighter;
import model.Combat.Spell;
import model.Combat.SpellService;
import model.Dice.DiceRoller;
import model.Encounter.EncounterBoard;
import model.Encounter.EncounterDefinition;
import model.Exceptions.ActiveCombatException;
import model.Exceptions.GameInvalidException;
import model.Exceptions.GameOverException;
import model.Exceptions.NoValidTargetException;
import model.Exceptions.TurnActionInvalidException;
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
    /** Vrai quand le participant actif a déjà utilisé son action principale ce tour-ci (§10). */
    private boolean mainActionUsed;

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
        mainActionUsed = false;
        playCreatureTurns(dice);
        return combat;
    }

    // ---- Actions des héros (§10, §11, §18) ----

    /** Le héros actif attaque une créature avec son arme équipée. */
    public AttackResult attack(String heroName, String targetName, DiceRoller dice) {
        Hero hero = heroWithMainAction(heroName);
        Fighter target = activeCreature(targetName);

        AttackResult result = new AttackService(dice).attack(hero, target, hero.combatWeapon());
        mainActionUsed = true;
        resolveCombatIfOver();
        return result;
    }

    /** Le héros actif lance un sort de dégâts sur une ou plusieurs créatures ; renvoie les dégâts totaux. */
    public int castDamageSpell(String heroName, Spell spell, List<String> targetNames, DiceRoller dice) {
        Hero hero = heroWithMainAction(heroName);
        if (targetNames == null || targetNames.isEmpty()) {
            throw new NoValidTargetException("Le sort doit avoir au moins une cible.");
        }
        List<Fighter> targets = targetNames.stream().map(this::activeCreature).toList();

        int damage = new SpellService(dice).castDamageSpell(spell, hero, targets);
        mainActionUsed = true;
        resolveCombatIfOver();
        return damage;
    }

    /** Le héros actif se défend : +2 CA jusqu'au début de son prochain tour (§11). */
    public void defend(String heroName) {
        Hero hero = heroWithMainAction(heroName);
        hero.defend();
        mainActionUsed = true;
    }

    /**
     * Le héros actif termine son tour. Les créatures qui suivent dans l'ordre d'initiative
     * jouent automatiquement jusqu'au prochain héros ou jusqu'à la fin du combat.
     *
     * @return ce que les créatures ont fait
     */
    public List<CreatureTurn> endTurn(String heroName, DiceRoller dice) {
        activeHero(heroName);
        nextParticipant();
        return playCreatureTurns(dice);
    }

    private List<CreatureTurn> playCreatureTurns(DiceRoller dice) {
        List<CreatureTurn> turns = new ArrayList<>();
        AttackService attacks = new AttackService(dice);

        while (hasActiveCombat() && currentCombat.currentParticipant() instanceof Creature creature) {
            Fighter target = creature.behavior().chooseTarget(currentCombat.heroes(), dice);
            AttackResult result = attacks.attackAsCreature(creature, target);
            turns.add(new CreatureTurn(creature.name(), target.name(), result));

            resolveCombatIfOver();
            if (hasActiveCombat()) {
                nextParticipant();
            }
        }
        return turns;
    }

    private void nextParticipant() {
        currentCombat.endTurn();
        mainActionUsed = false;
        // La défense dure jusqu'au début du prochain tour du participant (§11).
        currentCombat.currentParticipant().removeDefenseBonus();
    }

    private Hero activeHero(String heroName) {
        Fighter current = activeCombat().currentParticipant();
        if (!(current instanceof Hero hero) || !hero.name().equalsIgnoreCase(heroName)) {
            throw new TurnActionInvalidException("Ce n'est pas le tour de " + heroName + ".");
        }
        return hero;
    }

    private Hero heroWithMainAction(String heroName) {
        Hero hero = activeHero(heroName);
        if (mainActionUsed) {
            throw new TurnActionInvalidException(
                    heroName + " a déjà utilisé son action principale ce tour-ci."
            );
        }
        return hero;
    }

    private Fighter activeCreature(String creatureName) {
        return currentCombat.creatures().stream()
                .filter(creature -> creature.name().equalsIgnoreCase(creatureName))
                .filter(creature -> !creature.isOutOfCombat())
                .findFirst()
                .orElseThrow(() -> new NoValidTargetException("Cible invalide : " + creatureName));
    }

    public boolean mainActionUsed() {
        return mainActionUsed;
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
