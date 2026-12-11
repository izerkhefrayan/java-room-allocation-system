package projet.exceptions;

/**
 * Une personne n'a pas (entierement) saisi ses preferences.
 */
public class PersonneSansPreferenceException extends PreferencesException {

    public PersonneSansPreferenceException(String nom) {
        super("La personne " + nom + " n'a pas saisi toutes ses preferences.");
    }

    public PersonneSansPreferenceException() {
        super("Vous n'avez pas encore saisi les preferences de cette personne");
    }

}