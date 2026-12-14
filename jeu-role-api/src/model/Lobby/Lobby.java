package model.Lobby;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import model.Exceptions.LobbyActionInvalidException;
import model.Exceptions.LobbyFullException;
import model.Hero.HeroName;

/**
 * Salle d'attente avant une partie (§2) : au plus quatre joueurs, chacun choisit
 * un de ses héros, puis la partie est lancée quand tout le monde est prêt.
 * Le lobby ne vérifie pas à qui appartient un héros : c'est le rôle de LobbyService.
 */
public final class Lobby {

    public static final int MAX_PLAYERS = 4;
    public static final int MIN_PLAYERS_TO_START = 1;

    private final String id;
    private final String name;
    private final String creatorId;
    /** Joueurs dans l'ordre d'arrivée, avec le héros choisi (null tant qu'aucun choix). */
    private final Map<String, HeroName> selectedHeroByPlayer = new LinkedHashMap<>();
    private LobbyStatus status = LobbyStatus.WAITING;

    public Lobby(String name, String creatorId) {
        if (name == null || name.isBlank()) {
            throw new LobbyActionInvalidException("Le nom du lobby est obligatoire.");
        }
        if (creatorId == null || creatorId.isBlank()) {
            throw new LobbyActionInvalidException("Le créateur du lobby est obligatoire.");
        }
        this.id = UUID.randomUUID().toString();
        this.name = name.trim();
        this.creatorId = creatorId;
        selectedHeroByPlayer.put(creatorId, null);
    }

    public void join(String playerId) {
        ensureWaiting();
        if (selectedHeroByPlayer.containsKey(playerId)) {
            throw new LobbyActionInvalidException("Le joueur est déjà dans ce lobby.");
        }
        if (selectedHeroByPlayer.size() >= MAX_PLAYERS) {
            throw new LobbyFullException(MAX_PLAYERS);
        }
        selectedHeroByPlayer.put(playerId, null);
    }

    public void leave(String playerId) {
        ensureWaiting();
        ensureMember(playerId);
        selectedHeroByPlayer.remove(playerId);
    }

    public void selectHero(String playerId, HeroName heroName) {
        ensureWaiting();
        ensureMember(playerId);
        selectedHeroByPlayer.put(playerId, heroName);
    }

    /** Vrai quand assez de joueurs sont présents et que chacun a choisi un héros. */
    public boolean isReady() {
        return selectedHeroByPlayer.size() >= MIN_PLAYERS_TO_START
                && !selectedHeroByPlayer.containsValue(null);
    }

    /** Passe le lobby en partie et renvoie le groupe : les héros choisis, dans l'ordre d'arrivée. */
    public List<HeroName> start() {
        ensureWaiting();
        if (!isReady()) {
            throw new LobbyActionInvalidException(
                    "Chaque joueur du lobby doit avoir choisi un héros avant de lancer la partie."
            );
        }
        status = LobbyStatus.IN_GAME;
        return new ArrayList<>(selectedHeroByPlayer.values());
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String creatorId() {
        return creatorId;
    }

    public LobbyStatus status() {
        return status;
    }

    public List<String> playerIds() {
        return List.copyOf(selectedHeroByPlayer.keySet());
    }

    public boolean containsPlayer(String playerId) {
        return selectedHeroByPlayer.containsKey(playerId);
    }

    public Optional<HeroName> selectedHero(String playerId) {
        ensureMember(playerId);
        return Optional.ofNullable(selectedHeroByPlayer.get(playerId));
    }

    public int playerCount() {
        return selectedHeroByPlayer.size();
    }

    public boolean isEmpty() {
        return selectedHeroByPlayer.isEmpty();
    }

    private void ensureWaiting() {
        if (status != LobbyStatus.WAITING) {
            throw new LobbyActionInvalidException("La partie de ce lobby est déjà lancée.");
        }
    }

    private void ensureMember(String playerId) {
        if (!selectedHeroByPlayer.containsKey(playerId)) {
            throw new LobbyActionInvalidException("Le joueur n'est pas dans ce lobby.");
        }
    }
}
