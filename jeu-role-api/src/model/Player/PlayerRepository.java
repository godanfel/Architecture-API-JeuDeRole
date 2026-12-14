package model.Player;

import java.util.List;
import model.Exceptions.PlayerNotFoundException;

/** Accès aux joueurs, indépendant de l'endroit où ils sont conservés (§17). */
public interface PlayerRepository {

    void save(Player player);

    /** @throws PlayerNotFoundException si aucun joueur ne porte cet identifiant */
    Player get(String playerId);

    List<Player> findAll();
}
