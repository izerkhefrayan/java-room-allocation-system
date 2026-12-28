package projet.exceptions;

/**
 * Deux personnes du groupe portent le meme nom.
 */
public class PersonneDoublonException extends PersonneException {

    /** @param message le message affiche a l'utilisateur */
    public PersonneDoublonException(String message) {
        super(message);
    }
}