package model.Dice;

// Seule interface de dés du projet (§13) : on peut injecter des dés
// aléatoires (RandomDiceRoller) ou à résultat connu (FixedDiceRoller)
// pour vérifier des situations dont on connaît le résultat d'avance.
public interface DiceRoller {

    int roll(int sides);

    default int roll(int numberOfDice, int sides) {
        int total = 0;
        for (int i = 0; i < numberOfDice; i++) {
            total += roll(sides);
        }
        return total;
    }
}
