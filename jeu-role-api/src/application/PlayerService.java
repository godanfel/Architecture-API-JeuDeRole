package application;

import java.util.List;
import java.util.Map;
import model.Exceptions.ActiveCombatException;
import model.Exceptions.HeroNotOwnedException;
import model.Game.GameRepository;
import model.Hero.Hero;
import model.Hero.HeroCaracteristic;
import model.Hero.HeroClass;
import model.Hero.HeroName;
import model.Hero.HeroService;
import model.Hero.Species;
import model.Inventory.ArmourCategory;
import model.Inventory.WeaponCategory;
import model.Player.Player;
import model.Player.PlayerRepository;

/** Cas d'utilisation des joueurs : créer un joueur, créer ses héros, les consulter (§18). */
public final class PlayerService {

    private final PlayerRepository players;
    private final HeroService heroes;
    private final GameRepository games;

    public PlayerService(PlayerRepository players, HeroService heroes, GameRepository games) {
        this.players = players;
        this.heroes = heroes;
        this.games = games;
    }

    public Player createPlayer(String name) {
        Player player = new Player(name);
        players.save(player);
        return player;
    }

    public Player getPlayer(String playerId) {
        return players.get(playerId);
    }

    public Hero createHero(
            String playerId,
            String heroName,
            Species species,
            HeroClass heroClass,
            Map<HeroCaracteristic, Integer> characteristics
    ) {
        Player player = players.get(playerId);
        Hero hero = heroes.createHero(heroName, species, heroClass, characteristics);
        player.addHero(hero.getName());
        players.save(player);
        return hero;
    }

    public List<Hero> heroesOf(String playerId) {
        return players.get(playerId).heroNames().stream()
                .map(heroes::get)
                .toList();
    }

    /** @throws HeroNotOwnedException si le héros n'appartient pas au joueur */
    public Hero heroOf(String playerId, String heroName) {
        HeroName name = new HeroName(heroName);
        if (!players.get(playerId).owns(name)) {
            throw new HeroNotOwnedException(name.value());
        }
        return heroes.get(name);
    }

    /**
     * Change l'arme d'un héros hors combat (§7). Pendant un combat, il faut passer par
     * l'action de combat, qui vérifie le tour et consomme l'action principale.
     */
    public Hero equipWeapon(String playerId, String heroName, WeaponCategory weapon) {
        Hero hero = heroOutOfCombat(playerId, heroName);
        hero.equipWeapon(weapon);
        return hero;
    }

    /** Change l'armure d'un héros hors combat (§7). */
    public Hero equipArmour(String playerId, String heroName, ArmourCategory armour) {
        Hero hero = heroOutOfCombat(playerId, heroName);
        hero.equipArmour(armour);
        return hero;
    }

    private Hero heroOutOfCombat(String playerId, String heroName) {
        Hero hero = heroOf(playerId, heroName);
        boolean fighting = games.findAll().stream().anyMatch(game -> game.isFighting(hero.name()));
        if (fighting) {
            throw new ActiveCombatException(
                    hero.name() + " est en combat : changer d'arme se fait par l'action de combat.");
        }
        return hero;
    }
}
