package model.Game;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import model.Bestiary.InMemoryBestiary;
import model.Combat.Combat;
import model.Combat.CombatResult;
import model.Combat.Fighter;
import model.Dice.FixedDiceRoller;
import model.Encounter.EncounterBoard;
import model.Encounter.InMemoryEncounterCatalog;
import model.Exceptions.ActiveCombatException;
import model.Exceptions.EncounterAlreadyWonException;
import model.Exceptions.GameOverException;
import model.Hero.Hero;
import model.Hero.fixtures.HeroFixture;
import org.junit.jupiter.api.Test;

class GameTest {

    private static final String TROLL = InMemoryEncounterCatalog.ANTRE_DU_TROLL;

    private final Hero hero = HeroFixture.aHero();
    private final Game game = new Game("lobby-1", List.of(hero),
            new EncounterBoard(new InMemoryEncounterCatalog(), new InMemoryBestiary()));

    @Test
    void startEncounter_createsAStartedCombatWithTheParty() {
        Combat combat = game.startEncounter(TROLL, new FixedDiceRoller(10));

        assertThat(game.hasActiveCombat()).isTrue();
        assertThat(combat.heroes()).containsExactly(hero);
        assertThat(combat.initiativeOrder()).hasSize(2);
    }

    @Test
    void startEncounter_whileACombatIsActive_isRefused() {
        game.startEncounter(TROLL, new FixedDiceRoller(10));

        assertThrows(ActiveCombatException.class,
                () -> game.startEncounter(InMemoryEncounterCatalog.PATROUILLE_GOBELINE, new FixedDiceRoller(10)));
    }

    @Test
    void activeCombat_withoutCombat_isRefused() {
        assertThrows(ActiveCombatException.class, game::activeCombat);
    }

    @Test
    void resolveCombatIfOver_afterVictory_marksEncounterWonAndGivesExperience() {
        Combat combat = game.startEncounter(TROLL, new FixedDiceRoller(10));
        defeatAll(combat.creatures());

        game.resolveCombatIfOver();

        assertThat(combat.result()).isEqualTo(CombatResult.HEROES_VICTORY);
        assertThat(game.hasActiveCombat()).isFalse();
        assertThat(hero.getXp().value()).isEqualTo(300);
        assertThat(game.availableEncounters()).hasSize(3);
        assertThrows(EncounterAlreadyWonException.class,
                () -> game.startEncounter(TROLL, new FixedDiceRoller(10)));
    }

    @Test
    void resolveCombatIfOver_whileFightContinues_keepsTheCombatActive() {
        game.startEncounter(TROLL, new FixedDiceRoller(10));

        game.resolveCombatIfOver();

        assertThat(game.hasActiveCombat()).isTrue();
        assertThat(game.status()).isEqualTo(GameStatus.IN_PROGRESS);
    }

    @Test
    void resolveCombatIfOver_afterDefeat_endsTheGame() {
        Combat combat = game.startEncounter(TROLL, new FixedDiceRoller(10));
        defeatAll(combat.heroes());

        game.resolveCombatIfOver();

        assertThat(game.isOver()).isTrue();
        assertThat(game.lastCombat().get().result()).isEqualTo(CombatResult.CREATURES_VICTORY);
        assertThrows(GameOverException.class,
                () -> game.startEncounter(InMemoryEncounterCatalog.PATROUILLE_GOBELINE, new FixedDiceRoller(10)));
    }

    private static void defeatAll(List<Fighter> fighters) {
        for (Fighter fighter : fighters) {
            fighter.takeDamage(fighter.currentHealth());
        }
    }

    @Test
    void victory_withEnoughExperience_levelsUpAndIsLogged() {
        Combat combat = game.startEncounter(TROLL, new FixedDiceRoller(10));
        defeatAll(combat.creatures());

        game.resolveCombatIfOver();

        assertThat(hero.getLevel().value()).isEqualTo(2);
        List<String> log = game.eventLog();
        assertThat(log.subList(log.size() - 2, log.size())).containsExactly(
                "Les héros remportent la rencontre.",
                "Aldric atteint le niveau 2 (18 PV maximum).").inOrder();
    }

    @Test
    void rest_duringACombat_isRefused() {
        game.startEncounter(TROLL, new FixedDiceRoller(10));

        assertThrows(ActiveCombatException.class, game::rest);
    }

    @Test
    void rest_betweenCombats_healsTheWholeParty() {
        Combat combat = game.startEncounter(TROLL, new FixedDiceRoller(10));
        hero.takeDamage(7);
        defeatAll(combat.creatures());
        game.resolveCombatIfOver();

        game.rest();

        assertThat(hero.getCurrentHP()).isEqualTo(hero.getMaxHP());
        assertThat(game.eventLog()).contains("Le groupe se repose : PV et magie restaurés.");
    }

    @Test
    void rest_afterTheGameIsOver_isRefused() {
        Combat combat = game.startEncounter(TROLL, new FixedDiceRoller(10));
        defeatAll(combat.heroes());
        game.resolveCombatIfOver();

        assertThrows(GameOverException.class, game::rest);
    }
}
