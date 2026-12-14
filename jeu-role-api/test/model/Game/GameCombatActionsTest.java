package model.Game;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import model.Bestiary.InMemoryBestiary;
import model.Combat.AttackResult;
import model.Combat.SequenceDice;
import model.Encounter.EncounterBoard;
import model.Encounter.InMemoryEncounterCatalog;
import model.Dice.FixedDiceRoller;
import model.Exceptions.HeroNotFoundException;
import model.Exceptions.NoValidTargetException;
import model.Exceptions.TurnActionInvalidException;
import model.Hero.Hero;
import model.Hero.fixtures.HeroFixture;
import model.Inventory.InventoryInvalidException;
import model.Inventory.ItemInvalidException;
import model.Inventory.Potion;
import model.Inventory.WeaponCategory;
import org.junit.jupiter.api.Test;

/**
 * Héros de test : Guerrier, toutes caractéristiques à 10 (modificateurs 0), 12 PV,
 * CA 16 (cotte de mailles), épée longue 1d8. Troll : 35 PV, CA 15, +6 à l'attaque,
 * dégâts 2d6 + 3, cible au hasard.
 */
class GameCombatActionsTest {

    private static final String TROLL = InMemoryEncounterCatalog.ANTRE_DU_TROLL;

    private final Hero hero = HeroFixture.aHero();
    private final Game game = new Game("lobby-1", List.of(hero),
            new EncounterBoard(new InMemoryEncounterCatalog(), new InMemoryBestiary()));

    @Test
    void attack_onHisTurn_hitsAndDamagesTheCreature() {
        // initiative 15 (héros) contre 5 (Troll), puis d20 = 18 et d8 = 6
        SequenceDice dice = new SequenceDice(15, 5, 18, 6);
        game.startEncounter(TROLL, dice);

        AttackResult result = game.attack("Aldric", "Troll", dice);

        assertThat(result.hit()).isTrue();
        assertThat(result.damage()).isEqualTo(6);
        assertThat(game.activeCombat().creatures().get(0).currentHealth()).isEqualTo(29);
        assertThat(game.mainActionUsed()).isTrue();
    }

    @Test
    void attack_twiceInTheSameTurn_isRefused() {
        SequenceDice dice = new SequenceDice(15, 5, 18, 6);
        game.startEncounter(TROLL, dice);
        game.attack("Aldric", "Troll", dice);

        assertThrows(TurnActionInvalidException.class, () -> game.attack("Aldric", "Troll", dice));
    }

    @Test
    void attack_byAHeroWhoseTurnItIsNot_isRefused() {
        SequenceDice dice = new SequenceDice(15, 5);
        game.startEncounter(TROLL, dice);

        assertThrows(TurnActionInvalidException.class, () -> game.attack("Eldrin", "Troll", dice));
    }

    @Test
    void attack_onACreatureNotInTheCombat_isRefused() {
        SequenceDice dice = new SequenceDice(15, 5);
        game.startEncounter(TROLL, dice);

        assertThrows(NoValidTargetException.class, () -> game.attack("Aldric", "Orc", dice));
    }

    @Test
    void endTurn_letsTheCreaturePlayThenGivesTheTurnBack() {
        // départ, attaque du héros, puis tour du Troll : cible 1, d20 = 10 (16 contre CA 16), 2d6 = 2 + 3
        SequenceDice dice = new SequenceDice(15, 5, 18, 6, 1, 10, 2, 3);
        game.startEncounter(TROLL, dice);
        game.attack("Aldric", "Troll", dice);

        List<CreatureTurn> turns = game.endTurn("Aldric", dice);

        assertThat(turns).hasSize(1);
        assertThat(turns.get(0).targetName()).isEqualTo("Aldric");
        assertThat(turns.get(0).attack().damage()).isEqualTo(8);
        assertThat(hero.currentHealth()).isEqualTo(4);
        assertThat(game.activeCombat().currentParticipant()).isSameInstanceAs(hero);
        assertThat(game.activeCombat().currentRound()).isEqualTo(2);
        assertThat(game.mainActionUsed()).isFalse();
    }

    @Test
    void defend_raisesArmorUntilTheHerosNextTurn() {
        // départ, puis tour du Troll : cible 1, d20 = 10 (16 contre CA 18 : raté)
        SequenceDice dice = new SequenceDice(15, 5, 1, 10);
        game.startEncounter(TROLL, dice);

        game.defend("Aldric");
        assertThat(hero.armorClass()).isEqualTo(18);

        List<CreatureTurn> turns = game.endTurn("Aldric", dice);

        assertThat(turns.get(0).attack().hit()).isFalse();
        assertThat(hero.currentHealth()).isEqualTo(12);
        assertThat(hero.armorClass()).isEqualTo(16);
    }

    @Test
    void startEncounter_whenACreatureIsFaster_itPlaysBeforeTheHero() {
        // initiative 5 (héros) contre 15 (Troll), puis Troll : cible 1, d20 = 1 (raté)
        SequenceDice dice = new SequenceDice(5, 15, 1, 1);

        game.startEncounter(TROLL, dice);

        assertThat(game.activeCombat().currentParticipant()).isSameInstanceAs(hero);
        assertThat(hero.currentHealth()).isEqualTo(12);
    }

    @Test
    void usePotion_duringCombat_usesTheMainAction() {
        // initiative 15 contre 5, puis potion : d4 = 3 et 3
        SequenceDice dice = new SequenceDice(15, 5, 3, 3);
        hero.getInventory().addItem(new Potion());
        hero.takeDamage(10);
        game.startEncounter(TROLL, dice);

        int healed = game.usePotion("Aldric", dice);

        assertThat(healed).isEqualTo(8);
        assertThat(game.mainActionUsed()).isTrue();
        assertThrows(TurnActionInvalidException.class, () -> game.attack("Aldric", "Troll", dice));
        assertThat(game.eventLog()).contains("Aldric boit une potion de soin et récupère 8 PV.");
    }

    @Test
    void usePotion_duringCombat_byAHeroWhoseTurnItIsNot_isRefused() {
        SequenceDice dice = new SequenceDice(15, 5);
        game.startEncounter(TROLL, dice);

        assertThrows(TurnActionInvalidException.class, () -> game.usePotion("Eldrin", dice));
    }

    @Test
    void usePotion_outOfCombat_isFreeAndDoesNotNeedATurn() {
        hero.getInventory().addItem(new Potion());
        hero.takeDamage(10);

        int healed = game.usePotion("Aldric", new FixedDiceRoller(3));

        assertThat(healed).isEqualTo(8);
        assertThat(game.hasActiveCombat()).isFalse();
    }

    @Test
    void usePotion_outOfCombat_byAHeroOutsideTheParty_isRefused() {
        assertThrows(HeroNotFoundException.class, () -> game.usePotion("Eldrin", new FixedDiceRoller(3)));
    }

    @Test
    void changeWeapon_duringCombat_equipsItAndUsesTheMainAction() {
        SequenceDice dice = new SequenceDice(15, 5);
        hero.getInventory().addItem(WeaponCategory.HACHE);
        game.startEncounter(TROLL, dice);

        game.changeWeapon("Aldric", WeaponCategory.HACHE);

        assertThat(hero.getEquippedWeapon()).isEqualTo(WeaponCategory.HACHE);
        assertThat(game.mainActionUsed()).isTrue();
        assertThrows(TurnActionInvalidException.class, () -> game.attack("Aldric", "Troll", dice));
        assertThat(game.eventLog()).contains("Aldric équipe hache.");
    }

    @Test
    void changeWeapon_toAWeaponNotOwned_isRefusedAndKeepsTheAction() {
        game.startEncounter(TROLL, new SequenceDice(15, 5));

        assertThrows(InventoryInvalidException.class, () -> game.changeWeapon("Aldric", WeaponCategory.HACHE));
        assertThat(game.mainActionUsed()).isFalse();
    }

    @Test
    void changeWeapon_toAWeaponTheClassCannotUse_isRefused() {
        hero.getInventory().addItem(WeaponCategory.ARC);
        game.startEncounter(TROLL, new SequenceDice(15, 5));

        assertThrows(ItemInvalidException.class, () -> game.changeWeapon("Aldric", WeaponCategory.ARC));
    }
}
