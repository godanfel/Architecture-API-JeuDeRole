package api.dto;

import java.util.List;
import model.Combat.AttackResult;
import model.Combat.Combat;
import model.Combat.CombatResult;
import model.Combat.Enrageable;
import model.Combat.Fighter;
import model.Combat.SpellResult;
import model.Encounter.EncounterDefinition;
import model.Game.CreatureTurn;
import model.Game.Game;
import model.Hero.Hero;
import model.Inventory.Item;
import model.Lobby.Lobby;
import model.Player.Player;

/** Représentations JSON renvoyées par l'API, construites à partir du domaine. */
public final class Responses {

    public record PlayerView(String id, String name, List<String> heroes) {
        public static PlayerView of(Player player) {
            return new PlayerView(
                    player.id(),
                    player.name(),
                    player.heroNames().stream().map(name -> name.value()).toList()
            );
        }
    }

    public record HeroView(
            String name,
            String species,
            String heroClass,
            int level,
            int experience,
            int currentHp,
            int maxHp,
            int currentMagic,
            int maxMagic,
            int armorClass,
            String weapon,
            String armour,
            List<String> inventory,
            boolean outOfCombat
    ) {
        public static HeroView of(Hero hero) {
            return new HeroView(
                    hero.name(),
                    hero.getSpecies().name(),
                    hero.getHeroClass().getName(),
                    hero.getLevel().value(),
                    hero.getXp().value(),
                    hero.getCurrentHP(),
                    hero.getMaxHP(),
                    hero.getCurrentMagicPoints(),
                    hero.getMaxMagicPoints(),
                    hero.armorClass(),
                    hero.getEquippedWeapon().name(),
                    hero.getEquippedArmour().name(),
                    hero.getInventory().getItemList().stream().map(Responses::itemName).toList(),
                    hero.isOutOfCombat()
            );
        }
    }

    /** Inventaire d'un héros (§7, §18) : ce qu'il porte et ce qu'il possède. */
    public record InventoryView(String equippedWeapon, String equippedArmour, int capacity,
                                List<String> items) {
        public static InventoryView of(Hero hero) {
            return new InventoryView(
                    hero.getEquippedWeapon().name(),
                    hero.getEquippedArmour().name(),
                    10,
                    hero.getInventory().getItemList().stream().map(Responses::itemName).toList()
            );
        }
    }

    public record LobbyMemberView(String playerId, String heroName) {
    }

    public record LobbyView(String id, String name, String creatorId, String status,
                            List<LobbyMemberView> players, boolean ready) {
        public static LobbyView of(Lobby lobby) {
            return new LobbyView(
                    lobby.id(),
                    lobby.name(),
                    lobby.creatorId(),
                    lobby.status().name(),
                    lobby.playerIds().stream()
                            .map(playerId -> new LobbyMemberView(
                                    playerId,
                                    lobby.selectedHero(playerId).map(name -> name.value()).orElse(null)))
                            .toList(),
                    lobby.isReady()
            );
        }
    }

    public record EncounterView(String name, List<String> creatures) {
        public static EncounterView of(EncounterDefinition encounter) {
            return new EncounterView(encounter.name(), encounter.creatureNames());
        }
    }

    public record GameView(String id, String lobbyId, String status, List<HeroView> party,
                           List<EncounterView> availableEncounters, boolean combatInProgress,
                           String currentEncounter) {
        public static GameView of(Game game) {
            return new GameView(
                    game.id(),
                    game.lobbyId(),
                    game.status().name(),
                    game.party().stream().map(HeroView::of).toList(),
                    game.availableEncounters().stream().map(EncounterView::of).toList(),
                    game.hasActiveCombat(),
                    game.currentEncounterName().orElse(null)
            );
        }
    }

    public record ParticipantView(String name, String side, int currentHp, int armorClass, boolean outOfCombat,
                                  boolean enraged) {
        static ParticipantView of(Fighter fighter, String side) {
            return new ParticipantView(fighter.name(), side, fighter.currentHealth(),
                    fighter.armorClass(), fighter.isOutOfCombat(),
                    fighter instanceof Enrageable enrageable && enrageable.isEnraged());
        }
    }

    /**
     * @param initiativeOrder participants dans l'ordre où ils jouent
     * @param activeParticipant null quand le combat est terminé
     */
    public record CombatView(String encounter, String result, int round, String activeParticipant,
                             List<ParticipantView> initiativeOrder) {
        public static CombatView of(Game game, Combat combat) {
            boolean inProgress = combat.result() == CombatResult.IN_PROGRESS;
            return new CombatView(
                    game.currentEncounterName().orElse(null),
                    combat.result().name(),
                    combat.currentRound(),
                    inProgress ? combat.currentParticipant().name() : null,
                    combat.initiativeOrder().stream()
                            .map(fighter -> ParticipantView.of(fighter,
                                    combat.heroes().contains(fighter) ? "HERO" : "CREATURE"))
                            .toList()
            );
        }
    }

    public record AttackView(int attackRoll, int targetArmorClass, boolean hit, boolean critical, int damage) {
        public static AttackView of(AttackResult result) {
            return new AttackView(result.attackRoll(), result.armorClass(), result.hit(),
                    result.critical(), result.damage());
        }
    }

    /** Tour d'une créature : une attaque, ou l'enragement d'alliés (enragedAllies non vide). */
    public record CreatureTurnView(String creature, String target, AttackView attack, List<String> enragedAllies) {
        public static CreatureTurnView of(CreatureTurn turn) {
            return new CreatureTurnView(turn.creatureName(), turn.targetName(),
                    turn.attack() == null ? null : AttackView.of(turn.attack()), turn.enragedAllies());
        }
    }

    public record SpellView(String spell, int damage, int healed, List<String> targets) {
        public static SpellView of(SpellResult result) {
            return new SpellView(result.spell().name(), result.damage(), result.healed(), result.targets());
        }
    }

    /** Réponse d'une action de combat : son résultat, ce qu'ont fait les créatures, et l'état du combat. */
    public record ActionView(AttackView attack, SpellView spell, List<CreatureTurnView> creatureTurns,
                             CombatView combat, String gameStatus) {
    }

    /** Journal des événements d'une partie (§16), du plus ancien au plus récent. */
    public record EventLogView(List<String> events) {
        public static EventLogView of(Game game) {
            return new EventLogView(List.copyOf(game.eventLog()));
        }
    }

    /** Résultat d'une potion bue : PV récupérés, état du héros, et si c'était en combat. */
    public record PotionView(int healed, boolean duringCombat, HeroView hero) {
    }

    public record ErrorView(String error, String message) {
    }

    private static String itemName(Item item) {
        return item instanceof Enum<?> value ? value.name() : item.getClass().getSimpleName();
    }

    private Responses() {
    }
}
