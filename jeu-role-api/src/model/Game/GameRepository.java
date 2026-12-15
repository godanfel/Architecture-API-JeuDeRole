package model.Game;

import java.util.List;
import model.Exceptions.GameNotFoundException;

public interface GameRepository {

    void save(Game game);

    /** @throws GameNotFoundException si aucune partie ne porte cet identifiant */
    Game get(String gameId);

    List<Game> findAll();
}
