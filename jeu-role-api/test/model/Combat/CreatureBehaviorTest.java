package model.Combat;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import model.Exceptions.NoValidTargetException;
import model.Hero.Hero;
import model.Hero.HeroCaracteristic;
import model.Hero.HeroClassCategory;
import model.Hero.HeroName;
import model.Hero.Species;
import org.junit.jupiter.api.Test;

class CreatureBehaviorTest {

    @Test
    void weakestTarget_picksTheActiveHeroWithTheFewestHealthPoints() {
        Hero strong = aHero("Aldric");
        Hero weak = aHero("Borin");
        weak.takeDamage(8);

        Fighter target = CreatureBehavior.WEAKEST_TARGET.chooseTarget(List.<Fighter>of(strong, weak), new SequenceDice());

        assertThat(target).isSameInstanceAs(weak);
    }

    @Test
    void strongestTarget_picksTheActiveHeroWithTheMostHealthPoints() {
        Hero strong = aHero("Aldric");
        Hero weak = aHero("Borin");
        weak.takeDamage(8);

        Fighter target = CreatureBehavior.STRONGEST_TARGET.chooseTarget(List.<Fighter>of(weak, strong), new SequenceDice());

        assertThat(target).isSameInstanceAs(strong);
    }

    @Test
    void behaviors_ignoreHeroesWhoAreOutOfCombat() {
        Hero down = aHero("Aldric");
        Hero standing = aHero("Borin");
        standing.takeDamage(10);
        down.takeDamage(100);

        assertThat(CreatureBehavior.WEAKEST_TARGET.chooseTarget(List.<Fighter>of(down, standing), new SequenceDice()))
                .isSameInstanceAs(standing);
        assertThat(CreatureBehavior.STRONGEST_TARGET.chooseTarget(List.<Fighter>of(down, standing), new SequenceDice()))
                .isSameInstanceAs(standing);
    }

    @Test
    void randomTarget_usesTheInjectedDice() {
        Hero first = aHero("Aldric");
        Hero second = aHero("Borin");
        Hero third = aHero("Caelan");
        List<Fighter> heroes = List.of(first, second, third);

        assertThat(CreatureBehavior.RANDOM_TARGET.chooseTarget(heroes, new SequenceDice(1))).isSameInstanceAs(first);
        assertThat(CreatureBehavior.RANDOM_TARGET.chooseTarget(heroes, new SequenceDice(3))).isSameInstanceAs(third);
    }

    @Test
    void randomTarget_onlyChoosesAmongHeroesWhoCanFight() {
        Hero down = aHero("Aldric");
        Hero standing = aHero("Borin");
        down.takeDamage(100);

        Fighter target = CreatureBehavior.RANDOM_TARGET.chooseTarget(List.<Fighter>of(down, standing), new SequenceDice(1));

        assertThat(target).isSameInstanceAs(standing);
    }

    @Test
    void withNoHeroAbleToFight_everyBehaviorRefuses() {
        Hero down = aHero("Aldric");
        down.takeDamage(100);
        List<Fighter> heroes = List.of(down);

        for (CreatureBehavior behavior : CreatureBehavior.values()) {
            assertThrows(NoValidTargetException.class, () -> behavior.chooseTarget(heroes, new SequenceDice(1)));
        }
    }

    private static Hero aHero(String name) {
        Map<HeroCaracteristic, Integer> raw = new EnumMap<>(HeroCaracteristic.class);
        for (HeroCaracteristic characteristic : HeroCaracteristic.values()) {
            raw.put(characteristic, 10);
        }
        return new Hero(new HeroName(name), Species.HUMAIN, HeroClassCategory.GUERRIER, raw);
    }
}
