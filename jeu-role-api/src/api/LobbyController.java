package api;

import api.dto.Requests;
import api.dto.Responses.GameView;
import api.dto.Responses.LobbyView;
import application.LobbyService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Lobbys : créer, rejoindre, quitter, choisir un héros et lancer la partie (§2, §18). */
@RestController
@RequestMapping("/lobbies")
public class LobbyController {

    private final LobbyService lobbies;

    public LobbyController(LobbyService lobbies) {
        this.lobbies = lobbies;
    }

    @GetMapping
    public List<LobbyView> findAll() {
        return lobbies.findAll().stream().map(LobbyView::of).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LobbyView create(@RequestBody Requests.CreateLobby request) {
        return LobbyView.of(lobbies.createLobby(
                RequestValues.required(request.playerId(), "playerId"), request.name()));
    }

    @GetMapping("/{lobbyId}")
    public LobbyView get(@PathVariable("lobbyId") String lobbyId) {
        return LobbyView.of(lobbies.getLobby(lobbyId));
    }

    @PostMapping("/{lobbyId}/players")
    public LobbyView join(@PathVariable("lobbyId") String lobbyId, @RequestBody Requests.JoinLobby request) {
        return LobbyView.of(lobbies.join(lobbyId, RequestValues.required(request.playerId(), "playerId")));
    }

    @DeleteMapping("/{lobbyId}/players/{playerId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void leave(@PathVariable("lobbyId") String lobbyId, @PathVariable("playerId") String playerId) {
        lobbies.leave(lobbyId, playerId);
    }

    @PutMapping("/{lobbyId}/players/{playerId}/hero")
    public LobbyView selectHero(@PathVariable("lobbyId") String lobbyId,
                                @PathVariable("playerId") String playerId,
                                @RequestBody Requests.SelectHero request) {
        return LobbyView.of(lobbies.selectHero(lobbyId, playerId,
                RequestValues.required(request.heroName(), "heroName")));
    }

    @PostMapping("/{lobbyId}/game")
    @ResponseStatus(HttpStatus.CREATED)
    public GameView startGame(@PathVariable("lobbyId") String lobbyId) {
        return GameView.of(lobbies.startGame(lobbyId));
    }
}
