package api;

import api.dto.Responses.ErrorView;
import java.util.Set;
import model.Exceptions.ActiveCombatException;
import model.Exceptions.CombatEndedException;
import model.Exceptions.CreatureNotFoundException;
import model.Exceptions.DomainException;
import model.Exceptions.EncounterAlreadyWonException;
import model.Exceptions.EncounterNotFoundException;
import model.Exceptions.GameNotFoundException;
import model.Exceptions.GameOverException;
import model.Exceptions.HeroNameAlreadyUsedException;
import model.Exceptions.HeroNotFoundException;
import model.Exceptions.HeroNotOwnedException;
import model.Exceptions.LobbyActionInvalidException;
import model.Exceptions.LobbyFullException;
import model.Exceptions.LobbyNotFoundException;
import model.Exceptions.ParticipantOutOfCombatException;
import model.Exceptions.PlayerNotFoundException;
import model.Exceptions.TurnActionInvalidException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Traduit les erreurs du domaine en réponses HTTP claires, sans exposer les détails
 * techniques du serveur (§18). Corps renvoyé : {"error": "LobbyFull", "message": "..."}.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(ApiExceptionHandler.class);

    /** Ce qui est cherché n'existe pas. */
    private static final Set<Class<? extends DomainException>> NOT_FOUND = Set.of(
            PlayerNotFoundException.class,
            HeroNotFoundException.class,
            LobbyNotFoundException.class,
            GameNotFoundException.class,
            EncounterNotFoundException.class,
            CreatureNotFoundException.class
    );

    /** L'action est valide en soi, mais interdite dans l'état actuel du jeu. */
    private static final Set<Class<? extends DomainException>> CONFLICT = Set.of(
            HeroNameAlreadyUsedException.class,
            LobbyFullException.class,
            LobbyActionInvalidException.class,
            ActiveCombatException.class,
            GameOverException.class,
            CombatEndedException.class,
            EncounterAlreadyWonException.class,
            TurnActionInvalidException.class,
            ParticipantOutOfCombatException.class
    );

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ErrorView> domainError(DomainException exception) {
        return error(statusOf(exception), exception);
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorView> invalidRequest(InvalidRequestException exception) {
        return error(HttpStatus.BAD_REQUEST, exception);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorView> unreadableBody(HttpMessageNotReadableException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorView("InvalidRequest", "Le corps de la requête n'est pas un JSON valide."));
    }

    /**
     * Erreur imprévue : on la journalise, mais le client ne voit qu'un message générique.
     * Les erreurs HTTP ordinaires de Spring (route inconnue, mauvaise méthode) gardent leur
     * propre code, par exemple 404 quand le navigateur demande favicon.ico.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorView> unexpected(Exception exception) {
        if (exception instanceof ErrorResponse httpError) {
            HttpStatusCode status = httpError.getStatusCode();
            String message = status.value() == 404
                    ? "Cette route n'existe pas."
                    : "Requête refusée par le serveur (" + status.value() + ").";
            return ResponseEntity.status(status).body(new ErrorView("HttpError", message));
        }
        LOG.error("Erreur imprévue", exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorView("InternalError", "Une erreur interne est survenue."));
    }

    static HttpStatus statusOf(DomainException exception) {
        if (exception instanceof HeroNotOwnedException) {
            return HttpStatus.FORBIDDEN;
        }
        if (NOT_FOUND.contains(exception.getClass())) {
            return HttpStatus.NOT_FOUND;
        }
        if (CONFLICT.contains(exception.getClass())) {
            return HttpStatus.CONFLICT;
        }
        // Règle du jeu non respectée : nom invalide, magie insuffisante, cible invalide, ...
        return HttpStatus.BAD_REQUEST;
    }

    private static ResponseEntity<ErrorView> error(HttpStatus status, RuntimeException exception) {
        String name = exception.getClass().getSimpleName().replaceFirst("Exception$", "");
        return ResponseEntity.status(status).body(new ErrorView(name, exception.getMessage()));
    }
}
