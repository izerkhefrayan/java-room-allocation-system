package projet.exceptions;

/** Erreur concernant les personnes. */
public abstract class PersonneException extends ProjetException {

    /** @param message le message affiche a l'utilisateur */
    public PersonneException(String message) {
        super(message);
    }
}