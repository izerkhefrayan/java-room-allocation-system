package projet.exceptions;

/** Leve quand une saisie de l'utilisateur est inutilisable (ex : ligne vide). */
public class SaisieInvalideException extends ProjetException {

    /** @param message le message affiche a l'utilisateur */
    public SaisieInvalideException(String message) {
        super(message);
    }
}