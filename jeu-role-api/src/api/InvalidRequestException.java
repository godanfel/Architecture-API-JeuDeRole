package api;

/** Requête mal formée côté client : champ manquant ou valeur inconnue. Renvoyée en 400. */
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
