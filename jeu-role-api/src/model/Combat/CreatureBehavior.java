package model.Combat;

import java.util.List;
import java.util.Comparator;
import java.util.concurrent.ThreadLocalRandom;

public enum CreatureBehavior {

    WEAKEST_TARGET {
        @Override
        public Fighter chooseTarget(List<Fighter> heroes) {
            return heroes.stream()
                    .filter(hero -> !hero.isOutOfCombat())
                    .min(Comparator.comparingInt(
                            Fighter::currentHealth))
                    .orElseThrow();
        }
    },

    STRONGEST_TARGET {
        @Override
        public Fighter chooseTarget(List<Fighter> heroes) {
            return heroes.stream()
                    .filter(hero -> !hero.isOutOfCombat())
                    .max(Comparator.comparingInt(
                            Fighter::currentHealth))
                    .orElseThrow();
        }
    },

    RANDOM_TARGET {
        @Override
        public Fighter chooseTarget(List<Fighter> heroes) {

            List<Fighter> availableHeroes = heroes.stream()
                    .filter(hero -> !hero.isOutOfCombat())
                    .toList();

            if (availableHeroes.isEmpty()) {
                throw new IllegalStateException(
                        "Aucun héros ne peut combattre."
                );
            }

            int index = ThreadLocalRandom.current()
                    .nextInt(availableHeroes.size());

            return availableHeroes.get(index);
        }
    };

    public abstract Fighter chooseTarget(
            List<Fighter> heroes
    );
}