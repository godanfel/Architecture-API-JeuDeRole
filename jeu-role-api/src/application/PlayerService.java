package application;

import java.util.List;
import java.util.Map;
import model.Exceptions.HeroNotOwnedException;
import model.Hero.Hero;
import model.Hero.HeroCaracteristic;
import model.Hero.HeroClass;
import model.Hero.HeroName;
import model.Hero.HeroService;
import model.Hero.Species;
import model.Player.Player;
import model.Player.PlayerRepository;

/** Cas d'utilisation des joueurs : créer un joueur, créer ses héros, les consulter (§18). */
public final class PlayerService {

    private final PlayerRepository players;
    private final HeroService heroes;

    public PlayerService(PlayerRepository players, HeroService heroes) {
        this.players = players;
        this.heroes = heroes;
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
}
