package projet.exceptions;


/** Erreur concernant les preferences d'une personne. */
public abstract class PreferencesException extends ProjetException {

    /** @param message le message affiche a l'utilisateur */
    public PreferencesException(String message) {
        super(message);
    }

}