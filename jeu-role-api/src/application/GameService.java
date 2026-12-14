package application;

import java.util.List;
import model.Combat.Combat;
import model.Dice.DiceRoller;
import model.Encounter.EncounterDefinition;
import model.Game.Game;
import model.Game.GameRepository;

/** Cas d'utilisation d'une partie : consulter, voir les rencontres, commencer une rencontre (§8, §18). */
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
}
