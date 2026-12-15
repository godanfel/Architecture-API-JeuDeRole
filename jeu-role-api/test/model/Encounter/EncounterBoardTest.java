package model.Encounter;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import model.Bestiary.Creature;
import model.Bestiary.InMemoryBestiary;
import model.Exceptions.EncounterAlreadyWonException;
import model.Exceptions.EncounterNotFoundException;
import org.junit.jupiter.api.Test;

class EncounterBoardTest {

    private final EncounterBoard board =
            new EncounterBoard(new InMemoryEncounterCatalog(), new InMemoryBestiary());

    @Test
    void availableEncounters_atStart_returnsEveryEncounter() {
        // Les trois rencontres du §8, plus la Horde enragée (Story 3).
        assertThat(board.availableEncounters()).hasSize(4);
    }

    @Test
    void spawnCreatures_patrouilleGobeline_returnsThreeNamedGoblins() {
        List<Creature> creatures = board.spawnCreatures(InMemoryEncounterCatalog.PATROUILLE_GOBELINE);

        assertThat(creatures.stream().map(Creature::name).toList())
                .containsExactly("Gobelin A", "Gobelin B", "Gobelin C").inOrder();
    }

    @Test
    void spawnCreatures_campementOrc_returnsTwoOrcsAndOneGoblin() {
        List<Creature> creatures = board.spawnCreatures(InMemoryEncounterCatalog.CAMPEMENT_ORC);

        assertThat(creatures.stream().map(Creature::name).toList())
                .containsExactly("Orc A", "Orc B", "Gobelin").inOrder();
    }

    @Test
    void spawnCreatures_antreDuTroll_returnsOneTroll() {
        List<Creature> creatures = board.spawnCreatures(InMemoryEncounterCatalog.ANTRE_DU_TROLL);

        assertThat(creatures).hasSize(1);
        assertThat(creatures.get(0).name()).isEqualTo("Troll");
        assertThat(creatures.get(0).currentHealth()).isEqualTo(35);
    }

    @Test
    void spawnCreatures_twice_createsFreshCreaturesAtFullHealth() {
        String name = InMemoryEncounterCatalog.PATROUILLE_GOBELINE;
        board.spawnCreatures(name).get(0).takeDamage(5);

        assertThat(board.spawnCreatures(name).get(0).currentHealth()).isEqualTo(7);
    }

    @Test
    void markWon_removesEncounterFromAvailable() {
        board.markWon(InMemoryEncounterCatalog.ANTRE_DU_TROLL);

        assertThat(board.availableEncounters()).hasSize(3);
        assertThat(board.isWon(InMemoryEncounterCatalog.ANTRE_DU_TROLL)).isTrue();
    }

    @Test
    void spawnCreatures_afterWin_isRefused() {
        board.markWon(InMemoryEncounterCatalog.CAMPEMENT_ORC);

        assertThrows(EncounterAlreadyWonException.class,
                () -> board.spawnCreatures(InMemoryEncounterCatalog.CAMPEMENT_ORC));
    }

    @Test
    void markWon_twice_isRefused() {
        board.markWon(InMemoryEncounterCatalog.CAMPEMENT_ORC);

        assertThrows(EncounterAlreadyWonException.class,
                () -> board.markWon(InMemoryEncounterCatalog.CAMPEMENT_ORC));
    }

    @Test
    void spawnCreatures_unknownEncounter_throwsNotFound() {
        assertThrows(EncounterNotFoundException.class, () -> board.spawnCreatures("Dragon"));
    }

    @Test
    void notWonEncounter_canBeRestarted() {
        String name = InMemoryEncounterCatalog.PATROUILLE_GOBELINE;
        board.spawnCreatures(name);

        assertThat(board.spawnCreatures(name)).hasSize(3);
    }
}
