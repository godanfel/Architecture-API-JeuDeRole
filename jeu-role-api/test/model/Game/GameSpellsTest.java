package model.Game;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import model.Bestiary.InMemoryBestiary;
import model.Combat.Spell;
import model.Combat.SpellResult;
import model.Combat.SequenceDice;
import model.Encounter.EncounterBoard;
import model.Encounter.InMemoryEncounterCatalog;
import model.Exceptions.NoValidTargetException;
import model.Exceptions.SpellInvalidException;
import model.Hero.Hero;
import model.Hero.HeroClassCategory;
import model.Hero.HeroName;
import model.Hero.Species;
import model.Hero.fixtures.HeroFixture;
import org.junit.jupiter.api.Test;

/**
 * Groupe de test : Eldrin (Mage, 6 PV, 10 PM, CA 10) et Lucien (Clerc, 10 PV, 8 PM, CA 16).
 * Toutes les caractéristiques valent 11 (modificateurs 0). Les jets d'initiative sont lancés
 * dans l'ordre : Eldrin, Lucien, puis les créatures.
 */
class GameSpellsTest {

    private final Hero mage = new Hero(new HeroName("Eldrin"), Species.HUMAIN, HeroClassCategory.MAGE,
            HeroFixture.someCharacteristics());
    private final Hero cleric = new Hero(new HeroName("Lucien"), Species.HUMAIN, HeroClassCategory.CLERC,
            HeroFixture.someCharacteristics());
    private final Game game = new Game("lobby-1", List.of(mage, cleric),
            new EncounterBoard(new InMemoryEncounterCatalog(), new InMemoryBestiary()));

    @Test
    void fireball_hitsEveryCreatureWithoutChoosingTargets() {
        // initiative : Eldrin 18, Lucien 17, trois Gobelins 1 (+2) ; puis 2d6 = 3 + 3 par Gobelin
        SequenceDice dice = new SequenceDice(18, 17, 1, 1, 1, 3, 3, 3, 3, 3, 3);
        game.startEncounter(InMemoryEncounterCatalog.PATROUILLE_GOBELINE, dice);

        SpellResult result = game.castSpell("Eldrin", Spell.FIREBALL, null, dice);

        assertThat(result.targets()).containsExactly("Gobelin A", "Gobelin B", "Gobelin C");
        assertThat(result.damage()).isEqualTo(18);
        assertThat(mage.getCurrentMagicPoints()).isEqualTo(6);
        game.activeCombat().creatures().forEach(gobelin -> assertThat(gobelin.currentHealth()).isEqualTo(1));
    }

    @Test
    void magicMissile_withTwoTargets_isRefusedAndCostsNothing() {
        SequenceDice dice = new SequenceDice(18, 17, 1, 1, 1);
        game.startEncounter(InMemoryEncounterCatalog.PATROUILLE_GOBELINE, dice);

        assertThrows(NoValidTargetException.class,
                () -> game.castSpell("Eldrin", Spell.MAGIC_MISSILE, List.of("Gobelin A", "Gobelin B"), dice));
        assertThat(mage.getCurrentMagicPoints()).isEqualTo(10);
        assertThat(game.mainActionUsed()).isFalse();
    }

    @Test
    void heal_canBringBackAHeroAtZeroHp() {
        // initiative : Eldrin 10, Lucien 18, Troll 1 ; puis d8 = 5
        SequenceDice dice = new SequenceDice(10, 18, 1, 5);
        game.startEncounter(InMemoryEncounterCatalog.ANTRE_DU_TROLL, dice);
        mage.takeDamage(6);

        SpellResult result = game.castSpell("Lucien", Spell.HEAL, List.of("Eldrin"), dice);

        assertThat(result.healed()).isEqualTo(5);
        assertThat(mage.getCurrentHP()).isEqualTo(5);
        assertThat(mage.isOutOfCombat()).isFalse();
        assertThat(cleric.getCurrentMagicPoints()).isEqualTo(5);
        assertThat(game.eventLog()).contains("Lucien lance Soin sur Eldrin, qui récupère 5 PV.");
    }

    @Test
    void heal_onACreature_isRefused() {
        SequenceDice dice = new SequenceDice(10, 18, 1);
        game.startEncounter(InMemoryEncounterCatalog.ANTRE_DU_TROLL, dice);

        assertThrows(NoValidTargetException.class,
                () -> game.castSpell("Lucien", Spell.HEAL, List.of("Troll"), dice));
    }

    @Test
    void aSpellOfAnotherClass_isNotAvailable() {
        SequenceDice dice = new SequenceDice(10, 18, 1);
        game.startEncounter(InMemoryEncounterCatalog.ANTRE_DU_TROLL, dice);

        assertThrows(SpellInvalidException.class,
                () -> game.castSpell("Lucien", Spell.FIREBALL, null, dice));
        assertThat(cleric.getCurrentMagicPoints()).isEqualTo(8);
    }

    @Test
    void blessing_lastsUntilTheEndOfEachHerosNextTurn() {
        // initiative : Eldrin 10, Lucien 18, Troll 1 → Lucien, Eldrin, Troll.
        // Tour du Troll : cible 1 (Eldrin), d20 = 1 (raté).
        SequenceDice dice = new SequenceDice(10, 18, 1, 1, 1);
        game.startEncounter(InMemoryEncounterCatalog.ANTRE_DU_TROLL, dice);

        game.castSpell("Lucien", Spell.BLESSING, null, dice);
        assertThat(cleric.armorClass()).isEqualTo(17);
        assertThat(mage.armorClass()).isEqualTo(11);

        game.endTurn("Lucien", dice);              // tour d'Eldrin : il est encore béni
        assertThat(mage.armorClass()).isEqualTo(11);
        assertThat(cleric.armorClass()).isEqualTo(17);

        game.endTurn("Eldrin", dice);              // fin du tour d'Eldrin, le Troll joue, round 2
        assertThat(mage.armorClass()).isEqualTo(10);
        assertThat(cleric.armorClass()).isEqualTo(17); // le prochain tour de Lucien vient de commencer

        game.endTurn("Lucien", dice);
        assertThat(cleric.armorClass()).isEqualTo(16);
    }
}
