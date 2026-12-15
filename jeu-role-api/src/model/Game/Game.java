package model.Game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import model.Bestiary.Creature;
import model.Combat.AttackResult;
import model.Combat.AttackService;
import model.Combat.Combat;
import model.Combat.CombatResult;
import model.Combat.Enrageable;
import model.Combat.Fighter;
import model.Combat.Spell;
import model.Combat.SpellResult;
import model.Combat.SpellService;
import model.Dice.DiceRoller;
import model.Encounter.EncounterBoard;
import model.Encounter.EncounterDefinition;
import model.Exceptions.ActiveCombatException;
import model.Exceptions.GameInvalidException;
import model.Exceptions.GameOverException;
import model.Exceptions.HeroNotFoundException;
import model.Exceptions.NoValidTargetException;
import model.Exceptions.TurnActionInvalidException;
import model.Hero.Hero;
import model.Inventory.WeaponCategory;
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
    private final EventLog eventLog = new EventLog();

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
        eventLog.add("Le combat commence : " + encounterName + ".");
        eventLog.add("Ordre d'initiative : " + initiativeSummary(combat) + ".");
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
        eventLog.add(hero.name() + " attaque " + target.name() + " avec " + label(hero.getEquippedWeapon()) + ".");
        logAttackOutcome(hero.name(), target, result);
        resolveCombatIfOver();
        return result;
    }

    /**
     * Le héros actif lance un sort (§12). Les cibles dépendent du sort :
     * Projectile magique = un ennemi ; Boule de feu = toutes les créatures encore debout ;
     * Soin = un héros du combat, même à 0 PV ; Bénédiction = tous les héros encore debout.
     *
     * @param targetNames les cibles choisies, pour Projectile magique et Soin seulement
     */
    public SpellResult castSpell(String heroName, Spell spell, List<String> targetNames, DiceRoller dice) {
        Hero hero = heroWithMainAction(heroName);
        SpellService spells = new SpellService(dice);
        List<String> names = targetNames == null ? List.of() : targetNames;

        SpellResult result = switch (spell) {
            case MAGIC_MISSILE -> {
                Fighter target = activeCreature(singleTarget(names, spell));
                int damage = spells.castDamageSpell(spell, hero, List.of(target));
                yield new SpellResult(spell, damage, 0, List.of(target.name()));
            }
            case FIREBALL -> {
                List<Fighter> targets = currentCombat.creatures().stream()
                        .filter(creature -> !creature.isOutOfCombat())
                        .toList();
                int damage = spells.castDamageSpell(spell, hero, targets);
                yield new SpellResult(spell, damage, 0, targets.stream().map(Fighter::name).toList());
            }
            case HEAL -> {
                Hero target = combatHero(singleTarget(names, spell));
                int healed = spells.castHeal(hero, target);
                yield new SpellResult(spell, 0, healed, List.of(target.name()));
            }
            case BLESSING -> {
                List<Hero> allies = currentCombat.heroes().stream()
                        .map(Hero.class::cast)
                        .filter(ally -> !ally.isOutOfCombat())
                        .toList();
                spells.castBlessing(hero, allies);
                yield new SpellResult(spell, 0, 0, allies.stream().map(Hero::name).toList());
            }
        };

        mainActionUsed = true;
        logSpell(hero, result);
        resolveCombatIfOver();
        return result;
    }

    private static String joinWithAnd(List<String> names) {
        if (names.size() == 1) {
            return names.get(0);
        }
        return String.join(", ", names.subList(0, names.size() - 1)) + " et " + names.get(names.size() - 1);
    }

    private static String singleTarget(List<String> names, Spell spell) {
        if (names.size() != 1) {
            throw new NoValidTargetException("Ce sort vise exactement une cible : " + spell + ".");
        }
        return names.get(0);
    }

    /** Un héros du combat en cours, même hors combat (à 0 PV) : le Soin peut le viser. */
    private Hero combatHero(String heroName) {
        return currentCombat.heroes().stream()
                .map(Hero.class::cast)
                .filter(hero -> hero.name().equalsIgnoreCase(heroName))
                .findFirst()
                .orElseThrow(() -> new NoValidTargetException("Cible invalide : " + heroName));
    }

    private void logSpell(Hero caster, SpellResult result) {
        String targets = String.join(", ", result.targets());
        switch (result.spell()) {
            case MAGIC_MISSILE, FIREBALL -> {
                eventLog.add(caster.name() + " lance " + spellLabel(result.spell()) + " sur " + targets
                        + " (" + result.damage() + " dégâts au total).");
                currentCombat.creatures().stream()
                        .filter(creature -> result.targets().contains(creature.name()) && creature.isOutOfCombat())
                        .forEach(creature -> eventLog.add(creature.name() + " est hors combat."));
            }
            case HEAL -> eventLog.add(caster.name() + " lance Soin sur " + targets
                    + ", qui récupère " + result.healed() + " PV.");
            case BLESSING -> eventLog.add(caster.name() + " lance Bénédiction : +1 CA pour " + targets + ".");
        }
    }

    /**
     * Un héros boit une potion de soin (§7). En combat, c'est son action principale :
     * il faut que ce soit son tour (§10). Hors combat, n'importe quel héros du groupe peut en boire.
     *
     * @return les PV récupérés
     */
    public int usePotion(String heroName, DiceRoller dice) {
        ensureInProgress();
        boolean inCombat = hasActiveCombat();
        Hero hero = inCombat ? heroWithMainAction(heroName) : partyHero(heroName);

        int healed = hero.drinkPotion(dice);
        if (inCombat) {
            mainActionUsed = true;
        }
        eventLog.add(hero.name() + " boit une potion de soin et récupère " + healed + " PV.");
        return healed;
    }

    /**
     * En combat, le héros actif équipe une autre arme qu'il possède et que sa classe permet.
     * Cela consomme son action principale (§7, §10). Hors combat, le changement est libre
     * et passe par PlayerService.
     */
    public void changeWeapon(String heroName, WeaponCategory weapon) {
        Hero hero = heroWithMainAction(heroName);
        hero.equipWeapon(weapon);
        mainActionUsed = true;
        eventLog.add(hero.name() + " équipe " + label(weapon) + ".");
    }

    /** Vrai si ce héros fait partie d'un combat en cours dans cette partie. */
    public boolean isFighting(String heroName) {
        return hasActiveCombat() && party.stream().anyMatch(hero -> hero.name().equalsIgnoreCase(heroName));
    }

    /** Le héros actif se défend : +2 CA jusqu'au début de son prochain tour (§11). */
    public void defend(String heroName) {
        Hero hero = heroWithMainAction(heroName);
        hero.defend();
        mainActionUsed = true;
        eventLog.add(hero.name() + " se défend (+2 CA).");
    }

    /**
     * Le héros actif termine son tour. Les créatures qui suivent dans l'ordre d'initiative
     * jouent automatiquement jusqu'au prochain héros ou jusqu'à la fin du combat.
     *
     * @return ce que les créatures ont fait
     */
    public List<CreatureTurn> endTurn(String heroName, DiceRoller dice) {
        Hero hero = activeHero(heroName);
        eventLog.add(hero.name() + " termine son tour.");
        nextParticipant();
        return playCreatureTurns(dice);
    }

    private List<CreatureTurn> playCreatureTurns(DiceRoller dice) {
        List<CreatureTurn> turns = new ArrayList<>();
        AttackService attacks = new AttackService(dice);

        while (hasActiveCombat() && currentCombat.currentParticipant() instanceof Creature creature) {
            List<Enrageable> allies = creature.behavior().alliesToEnrage(creature, currentCombat.creatures());
            if (!allies.isEmpty()) {
                // Story 3 : le Gobelin rouge enrage ses alliés au lieu d'attaquer.
                allies.forEach(Enrageable::enrage);
                List<String> names = allies.stream().map(Fighter::name).toList();
                turns.add(CreatureTurn.enrage(creature.name(), names));
                eventLog.add(creature.name() + " enrage " + joinWithAnd(names) + ".");
                nextParticipant();
                continue;
            }

            Fighter target = creature.behavior().chooseTarget(currentCombat.heroes(), dice);
            AttackResult result = attacks.attackAsCreature(creature, target);
            turns.add(CreatureTurn.attack(creature.name(), target.name(), result));
            eventLog.add(creature.name() + " attaque " + target.name() + ".");
            logAttackOutcome(creature.name(), target, result);

            resolveCombatIfOver();
            if (hasActiveCombat()) {
                nextParticipant();
            }
        }
        return turns;
    }

    private void nextParticipant() {
        currentCombat.currentParticipant().endTurn();
        currentCombat.endTurn();
        mainActionUsed = false;
        // La défense dure jusqu'au début du prochain tour du participant (§11).
        currentCombat.currentParticipant().startTurn();
    }

    private Hero activeHero(String heroName) {
        Fighter current = activeCombat().currentParticipant();
        if (!(current instanceof Hero hero) || !hero.name().equalsIgnoreCase(heroName)) {
            throw new TurnActionInvalidException("Ce n'est pas le tour de " + heroName + ".");
        }
        return hero;
    }

    private Hero partyHero(String heroName) {
        return party.stream()
                .filter(hero -> hero.name().equalsIgnoreCase(heroName))
                .findFirst()
                .orElseThrow(() -> new HeroNotFoundException(heroName));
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
        if (combat.result() != CombatResult.IN_PROGRESS) {
            // Les effets de combat des créatures disparaissent à la fin du combat (Story 3).
            combat.creatures().stream()
                    .filter(creature -> creature instanceof Enrageable)
                    .map(Enrageable.class::cast)
                    .forEach(Enrageable::calmDown);
        }

        if (combat.result() == CombatResult.HEROES_VICTORY) {
            encounters.markWon(currentEncounterName);
            Map<Hero, Integer> levelsBefore = new HashMap<>();
            party.forEach(hero -> levelsBefore.put(hero, hero.getLevel().value()));
            experienceDistributor.distribute(combat);
            eventLog.add("Les héros remportent la rencontre.");
            party.stream()
                    .filter(hero -> hero.getLevel().value() > levelsBefore.get(hero))
                    .forEach(hero -> eventLog.add(hero.name() + " atteint le niveau "
                            + hero.getLevel().value() + " (" + hero.getMaxHP() + " PV maximum)."));
        } else if (combat.result() == CombatResult.CREATURES_VICTORY) {
            status = GameStatus.OVER;
            eventLog.add("Les créatures remportent le combat. La partie est terminée.");
        }
    }

    /**
     * Le groupe se repose (§15) : tous les héros retrouvent leurs PV et leur magie,
     * et perdent leurs effets temporaires. Impossible pendant un combat.
     */
    public void rest() {
        ensureInProgress();
        if (hasActiveCombat()) {
            throw new ActiveCombatException("Le groupe ne peut pas se reposer pendant un combat.");
        }
        party.forEach(Hero::rest);
        eventLog.add("Le groupe se repose : PV et magie restaurés.");
    }

    /** Le journal des événements de la partie (§16), en lecture seule. */
    public List<String> eventLog() {
        return eventLog.entries();
    }

    private void logAttackOutcome(String attackerName, Fighter target, AttackResult result) {
        eventLog.add(attackerName + " obtient " + result.attackRoll()
                + " contre une CA de " + result.armorClass() + ".");
        if (!result.hit()) {
            eventLog.add("L'attaque rate.");
            return;
        }
        eventLog.add(result.critical() ? "Coup critique ! L'attaque touche." : "L'attaque touche.");
        eventLog.add(target.name() + " subit " + result.damage() + " dégâts.");
        if (target.isOutOfCombat()) {
            eventLog.add(target.name() + " est hors combat.");
        }
    }

    private static String initiativeSummary(Combat combat) {
        return combat.initiativeOrder().stream().map(Fighter::name).collect(Collectors.joining(", "));
    }

    private static String label(Enum<?> value) {
        return value.name().toLowerCase().replace('_', ' ');
    }

    private static String spellLabel(Spell spell) {
        return switch (spell) {
            case MAGIC_MISSILE -> "Projectile magique";
            case FIREBALL -> "Boule de feu";
            case HEAL -> "Soin";
            case BLESSING -> "Bénédiction";
        };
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
