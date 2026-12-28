package projet.exceptions;

/**
 * Preferences non autorisees (valeur invalide).
 */
public class PreferencesInvalidesException extends PreferencesException {

    /** @param message le message affiche a l'utilisateur */
    public PreferencesInvalidesException(String message) {
        super(message);
    }

    /** Message par defaut, quand on n'a pas plus de details. */
    public PreferencesInvalidesException() {
        super("la preference saisie est invalide");
    }

}