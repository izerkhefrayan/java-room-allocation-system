package projet.exceptions;

/**
 * Une personne n'a pas (entierement) saisi ses preferences.
 */
public class PersonneSansPreferenceException extends PreferencesException {

    /** @param nom la personne concernee */
    public PersonneSansPreferenceException(String nom) {
        super("La personne " + nom + " n'a pas saisi toutes ses preferences.");
    }

    /** Quand on ne sait pas de qui il s'agit. */
    public PersonneSansPreferenceException() {
        super("Vous n'avez pas encore saisi les preferences de cette personne");
    }

}