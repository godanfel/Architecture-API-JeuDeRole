package model.Game;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import model.Bestiary.InMemoryBestiary;
import model.Combat.SequenceDice;
import model.Encounter.EncounterBoard;
import model.Encounter.InMemoryEncounterCatalog;
import model.Hero.Hero;
import model.Hero.fixtures.HeroFixture;
import org.junit.jupiter.api.Test;

/**
 * Journal des événements (§16). Héros de test : Aldric, Guerrier (CA 16, épée longue 1d8,
 * bonus d'attaque +2). Troll : CA 15, +6 à l'attaque, 2d6 + 3 dégâts.
 */
class GameEventLogTest {

    private static final String TROLL = InMemoryEncounterCatalog.ANTRE_DU_TROLL;

    private final Hero hero = HeroFixture.aHero();
    private final Game game = new Game("lobby-1", List.of(hero),
            new EncounterBoard(new InMemoryEncounterCatalog(), new InMemoryBestiary()));

    @Test
    void newGame_hasAnEmptyLog() {
        assertThat(game.eventLog()).isEmpty();
    }

    @Test
    void startEncounter_logsTheStartAndTheInitiativeOrder() {
        game.startEncounter(TROLL, new SequenceDice(15, 5));

        assertThat(game.eventLog()).containsExactly(
                "Le combat commence : Antre du Troll.",
                "Ordre d'initiative : Aldric, Troll."
        ).inOrder();
    }

    @Test
    void attack_thatHits_logsTheRollTheHitAndTheDamage() {
        // d20 = 18 -> 18 + 2 = 20 contre CA 15 : touche ; d8 = 6
        SequenceDice dice = new SequenceDice(15, 5, 18, 6);
        game.startEncounter(TROLL, dice);

        game.attack("Aldric", "Troll", dice);

        assertThat(afterStart()).containsExactly(
                "Aldric attaque Troll avec epee longue.",
                "Aldric obtient 20 contre une CA de 15.",
                "L'attaque touche.",
                "Troll subit 6 dégâts."
        ).inOrder();
    }

    @Test
    void attack_thatMisses_logsTheMiss() {
        // d20 = 2 -> 2 + 2 = 4 contre CA 15 : rate
        SequenceDice dice = new SequenceDice(15, 5, 2);
        game.startEncounter(TROLL, dice);

        game.attack("Aldric", "Troll", dice);

        assertThat(afterStart()).containsExactly(
                "Aldric attaque Troll avec epee longue.",
                "Aldric obtient 4 contre une CA de 15.",
                "L'attaque rate."
        ).inOrder();
    }

    @Test
    void attack_withANaturalTwenty_logsTheCriticalHit() {
        // d20 = 20 : critique, 2d8 = 4 + 4
        SequenceDice dice = new SequenceDice(15, 5, 20, 4, 4);
        game.startEncounter(TROLL, dice);

        game.attack("Aldric", "Troll", dice);

        assertThat(afterStart()).containsExactly(
                "Aldric attaque Troll avec epee longue.",
                "Aldric obtient 22 contre une CA de 15.",
                "Coup critique ! L'attaque touche.",
                "Troll subit 8 dégâts."
        ).inOrder();
    }

    @Test
    void defendThenEndTurn_logsTheDefenseTheEndOfTurnAndTheCreatureTurn() {
        // le Troll cible le héros (1), d20 = 10 -> 16 contre CA 18 (16 + 2 en défense) : rate
        SequenceDice dice = new SequenceDice(15, 5, 1, 10);
        game.startEncounter(TROLL, dice);

        game.defend("Aldric");
        game.endTurn("Aldric", dice);

        assertThat(afterStart()).containsExactly(
                "Aldric se défend (+2 CA).",
                "Aldric termine son tour.",
                "Troll attaque Aldric.",
                "Troll obtient 16 contre une CA de 18.",
                "L'attaque rate."
        ).inOrder();
    }

    @Test
    void creatureTurnBeforeTheHero_isLoggedAtTheStartOfTheCombat() {
        // le Troll joue d'abord (15 contre 5), d20 = 1 : rate
        game.startEncounter(TROLL, new SequenceDice(5, 15, 1, 1));

        assertThat(game.eventLog()).containsExactly(
                "Le combat commence : Antre du Troll.",
                "Ordre d'initiative : Troll, Aldric.",
                "Troll attaque Aldric.",
                "Troll obtient 7 contre une CA de 16.",
                "L'attaque rate."
        ).inOrder();
    }

    @Test
    void heroesVictory_isLogged() {
        SequenceDice dice = new SequenceDice(15, 5);
        game.startEncounter(TROLL, dice);
        game.activeCombat().creatures().forEach(creature -> creature.takeDamage(100));

        game.resolveCombatIfOver();

        // La victoire est suivie des montées de niveau éventuelles (ici, 300 XP : niveau 2).
        assertThat(game.eventLog()).contains("Les héros remportent la rencontre.");
    }

    @Test
    void creaturesVictory_isLogged() {
        SequenceDice dice = new SequenceDice(15, 5);
        game.startEncounter(TROLL, dice);
        hero.takeDamage(100);

        game.resolveCombatIfOver();

        assertThat(lastEntry()).isEqualTo("Les créatures remportent le combat. La partie est terminée.");
    }

    @Test
    void eventLog_cannotBeModifiedFromOutside() {
        game.startEncounter(TROLL, new SequenceDice(15, 5));

        assertThrows(UnsupportedOperationException.class, () -> game.eventLog().add("Triche"));
    }

    private List<String> afterStart() {
        List<String> log = game.eventLog();
        return log.subList(2, log.size());
    }

    private String lastEntry() {
        List<String> log = game.eventLog();
        return log.get(log.size() - 1);
    }
}
