package projet.exceptions;

/**
 * Les preferences d'une personne ont deja ete donnees une premiere fois.
 */
public class PersonnePreferanceDejaDonneeException extends PreferencesException {

    public PersonnePreferanceDejaDonneeException(String message) {
        super(message);
    }
}