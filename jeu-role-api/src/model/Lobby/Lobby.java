
package model.Lobby;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Lobby {


    private String id;
    private String name;
    private String creatorId;
    private List<String> playerIds;
    private LobbyStatus status;



    public Lobby(String name, String creatorId) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.creatorId = creatorId;
        this.playerIds = new ArrayList<>();
        this.playerIds.add(creatorId);
        this.status = LobbyStatus.WAITING;
    }


    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCreatorId() {
        return creatorId;
    }

    public List<String> getPlayerIds() {
        return playerIds;
    }

    public LobbyStatus getStatus() {
        return status;
    }


    public void setName(String name) {
        this.name = name;
    }

    public void setStatus(LobbyStatus status) {
        this.status = status;
    }


    public boolean addPlayer(String playerId) {
        if (playerId == null || playerId.isBlank()) {
            return false;
        }

        if (playerIds.contains(playerId)) {
            return false;
        }

        playerIds.add(playerId);
        return true;
    }


    public boolean removePlayer(String playerId) {
        if (playerId == null) {
            return false;
        }

        return playerIds.remove(playerId);
    }


    public boolean containsPlayer(String playerId) {
        return playerIds.contains(playerId);
    }


    public int getPlayerCount() {
        return playerIds.size();
    }


    public boolean isEmpty() {
        return playerIds.isEmpty();
    }
}
