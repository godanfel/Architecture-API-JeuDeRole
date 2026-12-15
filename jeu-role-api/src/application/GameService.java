package application;

import java.util.List;
import model.Combat.AttackResult;
import model.Combat.Combat;
import model.Combat.Spell;
import model.Combat.SpellResult;
import model.Dice.DiceRoller;
import model.Encounter.EncounterDefinition;
import model.Game.CreatureTurn;
import model.Game.Game;
import model.Inventory.WeaponCategory;
import model.Game.GameRepository;

/** Cas d'utilisation d'une partie : consulter, commencer une rencontre et agir en combat (§8, §10, §18). */
public final class GameService {

    private final GameRepository games;
    private final DiceRoller dice;

    public GameService(GameRepository games, DiceRoller dice) {
        this.games = games;
        this.dice = dice;
    }

    public Game getGame(String gameId) {
        return games.get(gameId);
    }

    public List<EncounterDefinition> availableEncounters(String gameId) {
        return games.get(gameId).availableEncounters();
    }

    public Combat startEncounter(String gameId, String encounterName) {
        Game game = games.get(gameId);
        Combat combat = game.startEncounter(encounterName, dice);
        games.save(game);
        return combat;
    }

    public Combat activeCombat(String gameId) {
        return games.get(gameId).activeCombat();
    }

    public AttackResult attack(String gameId, String heroName, String targetName) {
        Game game = games.get(gameId);
        AttackResult result = game.attack(heroName, targetName, dice);
        games.save(game);
        return result;
    }

    public SpellResult castSpell(String gameId, String heroName, Spell spell, List<String> targetNames) {
        Game game = games.get(gameId);
        SpellResult result = game.castSpell(heroName, spell, targetNames, dice);
        games.save(game);
        return result;
    }

    public int usePotion(String gameId, String heroName) {
        Game game = games.get(gameId);
        int healed = game.usePotion(heroName, dice);
        games.save(game);
        return healed;
    }

    public void changeWeapon(String gameId, String heroName, WeaponCategory weapon) {
        Game game = games.get(gameId);
        game.changeWeapon(heroName, weapon);
        games.save(game);
    }


    public Game rest(String gameId) {
        Game game = games.get(gameId);
        game.rest();
        games.save(game);
        return game;
    }

    public void defend(String gameId, String heroName) {
        Game game = games.get(gameId);
        game.defend(heroName);
        games.save(game);
    }

    public List<CreatureTurn> endTurn(String gameId, String heroName) {
        Game game = games.get(gameId);
        List<CreatureTurn> turns = game.endTurn(heroName, dice);
        games.save(game);
        return turns;
    }
}
