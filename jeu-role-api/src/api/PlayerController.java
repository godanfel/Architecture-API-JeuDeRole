package api;

import api.dto.Requests;
import api.dto.Responses.HeroView;
import api.dto.Responses.InventoryView;
import api.dto.Responses.PlayerView;
import application.PlayerService;
import java.util.List;
import model.Hero.HeroClassCategory;
import model.Hero.Species;
import model.Inventory.ArmourCategory;
import model.Inventory.WeaponCategory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Joueurs et héros : créer un joueur, créer un héros, consulter les héros d'un joueur (§18). */
@RestController
@RequestMapping("/players")
public class PlayerController {

    private final PlayerService players;

    public PlayerController(PlayerService players) {
        this.players = players;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlayerView createPlayer(@RequestBody Requests.CreatePlayer request) {
        return PlayerView.of(players.createPlayer(request.name()));
    }

    @GetMapping("/{playerId}")
    public PlayerView getPlayer(@PathVariable("playerId") String playerId) {
        return PlayerView.of(players.getPlayer(playerId));
    }

    @PostMapping("/{playerId}/heroes")
    @ResponseStatus(HttpStatus.CREATED)
    public HeroView createHero(@PathVariable("playerId") String playerId,
                               @RequestBody Requests.CreateHero request) {
        if (request.characteristics() == null) {
            throw new InvalidRequestException("Le champ « characteristics » est obligatoire.");
        }
        return HeroView.of(players.createHero(
                playerId,
                request.name(),
                RequestValues.enumValue(Species.class, request.species(), "species"),
                RequestValues.enumValue(HeroClassCategory.class, request.heroClass(), "heroClass"),
                request.characteristics()
        ));
    }

    @GetMapping("/{playerId}/heroes")
    public List<HeroView> heroesOf(@PathVariable("playerId") String playerId) {
        return players.heroesOf(playerId).stream().map(HeroView::of).toList();
    }

    @GetMapping("/{playerId}/heroes/{heroName}")
    public HeroView heroOf(@PathVariable("playerId") String playerId,
                           @PathVariable("heroName") String heroName) {
        return HeroView.of(players.heroOf(playerId, heroName));
    }

    @GetMapping("/{playerId}/heroes/{heroName}/inventory")
    public InventoryView inventoryOf(@PathVariable("playerId") String playerId,
                                     @PathVariable("heroName") String heroName) {
        return InventoryView.of(players.heroOf(playerId, heroName));
    }

    /** Change l'arme hors combat ; en combat, utiliser l'action /games/{gameId}/combat/weapon. */
    @PutMapping("/{playerId}/heroes/{heroName}/weapon")
    public HeroView equipWeapon(@PathVariable("playerId") String playerId,
                                @PathVariable("heroName") String heroName,
                                @RequestBody Requests.EquipWeapon request) {
        return HeroView.of(players.equipWeapon(playerId, heroName,
                RequestValues.enumValue(WeaponCategory.class, request.weapon(), "weapon")));
    }

    /** Change l'armure, hors combat seulement. */
    @PutMapping("/{playerId}/heroes/{heroName}/armour")
    public HeroView equipArmour(@PathVariable("playerId") String playerId,
                                @PathVariable("heroName") String heroName,
                                @RequestBody Requests.EquipArmour request) {
        return HeroView.of(players.equipArmour(playerId, heroName,
                RequestValues.enumValue(ArmourCategory.class, request.armour(), "armour")));
    }
}
