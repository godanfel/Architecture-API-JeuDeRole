package model.Progression;

import model.Combat.Combat;
import model.Combat.CombatResult;
import model.Combat.Fighter;
import model.Combat.CreatureWithExperience;
import model.Hero.Hero;

import java.util.List;

public class ExperienceDistributor {

    public void distribute(Combat combat) {

        if (combat.result() != CombatResult.HEROES_VICTORY) {
            throw new IllegalStateException(
                    "Le groupe doit gagner le combat."
            );
        }

        int totalXP = combat.creatures().stream()
                .mapToInt(this::experienceFor)
                .sum();

        List<Hero> heroes = combat.heroes().stream()
                .filter(Hero.class::isInstance)
                .map(Hero.class::cast)
                .toList();

        int xpPerHero = totalXP / heroes.size();

        for (Hero hero : heroes) {
            hero.gain(xpPerHero);
        }
    }

    private int experienceFor(Fighter creature) {

        if (creature instanceof CreatureWithExperience enemy) {
            return enemy.experienceReward();
        }

        throw new IllegalArgumentException(
                "Créature sans récompense d'expérience."
        );
    }
}