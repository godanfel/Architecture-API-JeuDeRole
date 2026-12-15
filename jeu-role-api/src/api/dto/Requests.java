package api.dto;

import java.util.List;
import java.util.Map;
import model.Hero.HeroCaracteristic;

/** Corps JSON des requêtes. Ils décrivent des actions du jeu, jamais un état à écrire (§18). */
public final class Requests {

    public record CreatePlayer(String name) {
    }

    /**
     * @param species         HUMAIN, ELFE, NAIN, ...
     * @param heroClass       GUERRIER, MAGE, ...
     * @param characteristics valeur de départ de chaque caractéristique, par exemple {"FORCE": 15}
     */
    public record CreateHero(
            String name,
            String species,
            String heroClass,
            Map<HeroCaracteristic, Integer> characteristics
    ) {
    }

    public record CreateLobby(String playerId, String name) {
    }

    public record JoinLobby(String playerId) {
    }

    public record SelectHero(String heroName) {
    }

    public record StartEncounter(String encounter) {
    }

    public record Attack(String hero, String target) {
    }

    /**
     * @param spell   MAGIC_MISSILE, FIREBALL, HEAL ou BLESSING
     * @param targets une cible pour MAGIC_MISSILE (une créature) et HEAL (un héros) ;
     *                ignoré pour FIREBALL et BLESSING, qui visent tout un camp
     */
    public record CastSpell(String hero, String spell, List<String> targets) {
    }

    public record HeroAction(String hero) {
    }

    /** @param weapon EPEE_LONGUE, HACHE, MASSE, DAGUE, ARC ou BATON */
    public record EquipWeapon(String weapon) {
    }

    public record ChangeWeapon(String hero, String weapon) {
    }

    /** @param armour SANS_ARMURE, ARMURE_DE_CUIR ou ARMURE_DE_MAILLES */
    public record EquipArmour(String armour) {
    }

    private Requests() {
    }
}
