package projet.exceptions;

/**
 * Preferences non autorisees (valeur invalide).
 */
public class PreferencesInvalidesException extends PreferencesException {

    public PreferencesInvalidesException(String message) {
        super(message);
    }

    public PreferencesInvalidesException() {
        super("la preference saisie est invalide");
    }

}