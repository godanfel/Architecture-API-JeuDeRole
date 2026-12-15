package api;

import api.dto.Requests;
import api.dto.Responses.ActionView;
import api.dto.Responses.AttackView;
import api.dto.Responses.CombatView;
import api.dto.Responses.CreatureTurnView;
import api.dto.Responses.EncounterView;
import api.dto.Responses.EventLogView;
import api.dto.Responses.GameView;
import api.dto.Responses.HeroView;
import api.dto.Responses.PotionView;
import api.dto.Responses.SpellView;
import application.GameService;
import java.util.List;
import model.Combat.AttackResult;
import model.Combat.Combat;
import model.Combat.Spell;
import model.Combat.SpellResult;
import model.Exceptions.ActiveCombatException;
import model.Game.Game;
import model.Inventory.WeaponCategory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Partie et combat. L'API exprime des actions (« Thorin attaque l'Orc ») : c'est le moteur
 * qui vérifie le tour, la cible et applique les règles (§18).
 */
@RestController
@RequestMapping("/games/{gameId}")
public class GameController {

    private final GameService games;

    public GameController(GameService games) {
        this.games = games;
    }

    @GetMapping
    public GameView get(@PathVariable("gameId") String gameId) {
        return GameView.of(games.getGame(gameId));
    }

    /** Journal des événements de la partie, du plus ancien au plus récent (§16). */
    @GetMapping("/log")
    public EventLogView log(@PathVariable("gameId") String gameId) {
        return EventLogView.of(games.getGame(gameId));
    }

    /** Le groupe se repose entre deux combats (§15). */
    @PostMapping("/rest")
    public GameView rest(@PathVariable("gameId") String gameId) {
        return GameView.of(games.rest(gameId));
    }

    @GetMapping("/encounters")
    public List<EncounterView> availableEncounters(@PathVariable("gameId") String gameId) {
        return games.availableEncounters(gameId).stream().map(EncounterView::of).toList();
    }

    @PostMapping("/combat")
    @ResponseStatus(HttpStatus.CREATED)
    public CombatView startEncounter(@PathVariable("gameId") String gameId,
                                     @RequestBody Requests.StartEncounter request) {
        games.startEncounter(gameId, RequestValues.required(request.encounter(), "encounter"));
        return combatView(gameId);
    }

    /** Le combat en cours, ou le dernier combat terminé avec son résultat (§15). */
    @GetMapping("/combat")
    public CombatView combat(@PathVariable("gameId") String gameId) {
        return combatView(gameId);
    }

    @PostMapping("/combat/attack")
    public ActionView attack(@PathVariable("gameId") String gameId, @RequestBody Requests.Attack request) {
        AttackResult result = games.attack(gameId,
                RequestValues.required(request.hero(), "hero"),
                RequestValues.required(request.target(), "target"));
        return action(gameId, AttackView.of(result), null, List.of());
    }

    @PostMapping("/combat/spell")
    public ActionView castSpell(@PathVariable("gameId") String gameId, @RequestBody Requests.CastSpell request) {
        SpellResult result = games.castSpell(gameId,
                RequestValues.required(request.hero(), "hero"),
                RequestValues.enumValue(Spell.class, request.spell(), "spell"),
                request.targets());
        return action(gameId, null, SpellView.of(result), List.of());
    }

    /**
     * Un héros boit une potion de soin. En combat, c'est son action principale et il faut
     * que ce soit son tour ; hors combat, l'action est libre (§7).
     */
    @PostMapping("/heroes/{heroName}/potion")
    public PotionView usePotion(@PathVariable("gameId") String gameId,
                                @PathVariable("heroName") String heroName) {
        boolean duringCombat = games.getGame(gameId).hasActiveCombat();
        int healed = games.usePotion(gameId, heroName);
        Game game = games.getGame(gameId);
        HeroView hero = game.party().stream()
                .filter(member -> member.name().equalsIgnoreCase(heroName))
                .findFirst()
                .map(HeroView::of)
                .orElseThrow();
        return new PotionView(healed, duringCombat, hero);
    }

    /** Changer d'arme en combat : action principale du héros, à son tour (§7, §10). */
    @PostMapping("/combat/weapon")
    public ActionView changeWeapon(@PathVariable("gameId") String gameId,
                                   @RequestBody Requests.ChangeWeapon request) {
        games.changeWeapon(gameId,
                RequestValues.required(request.hero(), "hero"),
                RequestValues.enumValue(WeaponCategory.class, request.weapon(), "weapon"));
        return action(gameId, null, null, List.of());
    }

    @PostMapping("/combat/defend")
    public ActionView defend(@PathVariable("gameId") String gameId, @RequestBody Requests.HeroAction request) {
        games.defend(gameId, RequestValues.required(request.hero(), "hero"));
        return action(gameId, null, null, List.of());
    }

    @PostMapping("/combat/end-turn")
    public ActionView endTurn(@PathVariable("gameId") String gameId, @RequestBody Requests.HeroAction request) {
        List<CreatureTurnView> turns = games.endTurn(gameId, RequestValues.required(request.hero(), "hero"))
                .stream().map(CreatureTurnView::of).toList();
        return action(gameId, null, null, turns);
    }

    private ActionView action(String gameId, AttackView attack, SpellView spell,
                              List<CreatureTurnView> creatureTurns) {
        Game game = games.getGame(gameId);
        return new ActionView(attack, spell, creatureTurns, combatView(gameId), game.status().name());
    }

    private CombatView combatView(String gameId) {
        Game game = games.getGame(gameId);
        Combat combat = game.lastCombat()
                .orElseThrow(() -> new ActiveCombatException("Aucun combat n'a encore eu lieu dans cette partie."));
        return CombatView.of(game, combat);
    }
}
