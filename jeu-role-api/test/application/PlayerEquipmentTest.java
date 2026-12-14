package application;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import model.Bestiary.InMemoryBestiary;
import model.Dice.FixedDiceRoller;
import model.Encounter.EncounterBoard;
import model.Encounter.InMemoryEncounterCatalog;
import model.Exceptions.ActiveCombatException;
import model.Exceptions.HeroNotOwnedException;
import model.Game.Game;
import model.Game.InMemoryGameRepository;
import model.Hero.Hero;
import model.Hero.HeroClassCategory;
import model.Hero.HeroService;
import model.Hero.Species;
import model.Hero.fixtures.HeroFixture;
import model.Inventory.ArmourCategory;
import model.Inventory.WeaponCategory;
import model.Lobby.InMemoryLobbyRepository;
import model.Lobby.Lobby;
import model.Player.InMemoryPlayerRepository;
import model.Player.Player;
import org.junit.jupiter.api.Test;

class PlayerEquipmentTest {

    private final InMemoryPlayerRepository players = new InMemoryPlayerRepository();
    private final HeroService heroes = new HeroService();
    private final InMemoryGameRepository games = new InMemoryGameRepository();
    private final PlayerService playerService = new PlayerService(players, heroes, games);
    private final LobbyService lobbyService = new LobbyService(new InMemoryLobbyRepository(), players, heroes, games,
            () -> new EncounterBoard(new InMemoryEncounterCatalog(), new InMemoryBestiary()));

    private final Player adam = playerService.createPlayer("Adam");
    private final Hero thorin = playerService.createHero(adam.id(), "Thorin", Species.NAIN,
            HeroClassCategory.GUERRIER, HeroFixture.someCharacteristics());

    @Test
    void equipWeapon_outOfCombat_isFree() {
        thorin.getInventory().addItem(WeaponCategory.HACHE);

        playerService.equipWeapon(adam.id(), "Thorin", WeaponCategory.HACHE);

        assertThat(thorin.getEquippedWeapon()).isEqualTo(WeaponCategory.HACHE);
    }

    @Test
    void equipArmour_outOfCombat_changesTheArmorClass() {
        thorin.getInventory().addItem(ArmourCategory.ARMURE_DE_CUIR);

        playerService.equipArmour(adam.id(), "Thorin", ArmourCategory.ARMURE_DE_CUIR);

        assertThat(thorin.getEquippedArmour()).isEqualTo(ArmourCategory.ARMURE_DE_CUIR);
        assertThat(thorin.armorClass()).isEqualTo(11);
    }

    @Test
    void equipWeapon_ofAnotherPlayersHero_isRefused() {
        Player carl = playerService.createPlayer("Carl");

        assertThrows(HeroNotOwnedException.class,
                () -> playerService.equipWeapon(carl.id(), "Thorin", WeaponCategory.HACHE));
    }

    @Test
    void equipment_duringACombat_mustGoThroughTheCombatAction() {
        thorin.getInventory().addItem(WeaponCategory.HACHE);
        thorin.getInventory().addItem(ArmourCategory.ARMURE_DE_CUIR);
        Lobby lobby = lobbyService.createLobby(adam.id(), "Taverne");
        lobbyService.selectHero(lobby.id(), adam.id(), "Thorin");
        Game game = lobbyService.startGame(lobby.id());
        game.startEncounter(InMemoryEncounterCatalog.ANTRE_DU_TROLL, new FixedDiceRoller(10));

        assertThrows(ActiveCombatException.class,
                () -> playerService.equipWeapon(adam.id(), "Thorin", WeaponCategory.HACHE));
        assertThrows(ActiveCombatException.class,
                () -> playerService.equipArmour(adam.id(), "Thorin", ArmourCategory.ARMURE_DE_CUIR));
    }
}
