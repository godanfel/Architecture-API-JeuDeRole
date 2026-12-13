
package model.Lobby;

public class LobbyPlayer {

    // Attributs
    private String playerId;
    private String heroName;

    // Constructeur
    public LobbyPlayer(String playerId, String heroName) {
        this.playerId = playerId;
        this.heroName = heroName;
    }

    // Getter du joueur
    public String getPlayerId() {
        return playerId;
    }

    // Getter du héros
    public String getHeroName() {
        return heroName;
    }

    // Setter du héros
    public void setHeroName(String heroName) {
        this.heroName = heroName;
    }

    // Vérifier si le joueur possède un héros
    public boolean hasSelectedHero() {
        return heroName != null && !heroName.isBlank();
    }
}
