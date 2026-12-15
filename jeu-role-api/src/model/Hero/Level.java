package model.Hero;

import model.Exceptions.LevelInvalidException;

/** Niveau d'un héros, de 1 à 5 (§15). */
public record Level(int value) {

    public static final int MAX = 5;
    /** XP total requis pour atteindre chaque niveau : index 0 = niveau 1. */
    private static final int[] REQUIRED_EXPERIENCE = {0, 300, 900, 2700, 6500};

    public Level {
        if (value < 1 || value > MAX) {
            throw new LevelInvalidException("Level invalide");
        }
    }
    public static Level initial(){
        return new Level(1);
    }

    public boolean isMax(){
        return value == MAX;
    }

    public Level next(){
        return new Level(value + 1);
    }

    /** XP total requis pour atteindre ce niveau : 0, 300, 900, 2700 ou 6500. */
    public int requiredExperience() {
        return REQUIRED_EXPERIENCE[value - 1];
    }

    /** Vrai si cette expérience suffit pour passer au niveau suivant. */
    public boolean canLevelUpWith(Experience experience) {
        return !isMax() && experience.value() >= next().requiredExperience();
    }
}
