package model.Combat;

import model.Dice.DiceRoller;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import model.Exceptions.NoValidTargetException;

public enum CreatureBehavior {

    WEAKEST_TARGET {
        @Override
        public Fighter chooseTarget(List<Fighter> heroes, DiceRoller dice) {
            return activeHeroes(heroes).stream()
                    .min(Comparator.comparingInt(Fighter::currentHealth))
                    .orElseThrow(CreatureBehavior::noTarget);
        }
    },

    STRONGEST_TARGET {
        @Override
        public Fighter chooseTarget(List<Fighter> heroes, DiceRoller dice) {
            return activeHeroes(heroes).stream()
                    .max(Comparator.comparingInt(Fighter::currentHealth))
                    .orElseThrow(CreatureBehavior::noTarget);
        }
    },

    /**
     * Gobelin rouge (Story 3) : enrage ses alliés actifs qui ne le sont pas encore ;
     * s'il n'y en a aucun, attaque comme le Gobelin le héros actif qui a le moins de PV.
     */
    ENRAGE_ALLIES {
        @Override
        public Fighter chooseTarget(List<Fighter> heroes, DiceRoller dice) {
            return WEAKEST_TARGET.chooseTarget(heroes, dice);
        }

        @Override
        public List<Enrageable> alliesToEnrage(Fighter self, List<Fighter> creatures) {
            return creatures.stream()
                    .filter(creature -> creature != self)
                    .filter(creature -> !creature.isOutOfCombat())
                    .filter(creature -> creature instanceof Enrageable)
                    .map(Enrageable.class::cast)
                    .filter(creature -> !creature.isEnraged())
                    .toList();
        }
    },

    RANDOM_TARGET {
        @Override
        public Fighter chooseTarget(List<Fighter> heroes, DiceRoller dice) {

            List<Fighter> availableHeroes = activeHeroes(heroes);

            if (availableHeroes.isEmpty()) {
                throw noTarget();
            }

            // dice.roll(n) donne de 1 à n : le dé est injectable, donc le choix est testable.
            int index = dice.roll(availableHeroes.size()) - 1;

            return availableHeroes.get(index);
        }
    };

    /**
     * Alliés que la créature enrage à son tour au lieu d'attaquer (§14). Vide pour les
     * comportements qui attaquent toujours.
     */
    public List<Enrageable> alliesToEnrage(Fighter self, List<Fighter> creatures) {
        return List.of();
    }

    /** Choisit une cible avec de vrais dés aléatoires. */
    public final Fighter chooseTarget(List<Fighter> heroes) {
        return chooseTarget(heroes, sides -> ThreadLocalRandom.current().nextInt(sides) + 1);
    }

    /** Choisit une cible ; les dés sont injectés pour pouvoir vérifier un résultat connu d'avance (§13). */
    public abstract Fighter chooseTarget(List<Fighter> heroes, DiceRoller dice);

    private static List<Fighter> activeHeroes(List<Fighter> heroes) {
        return heroes.stream()
                .filter(hero -> !hero.isOutOfCombat())
                .toList();
    }

    private static NoValidTargetException noTarget() {
        return new NoValidTargetException("Aucun héros ne peut combattre.");
    }
}
