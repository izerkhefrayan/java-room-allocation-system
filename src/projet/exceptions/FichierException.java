package projet.exceptions;


/** Erreur avec un fichier : on n'arrive pas a le lire, a l'ecrire, ou il est incorrect. */
public class FichierException extends ProjetException {

    /** Message par defaut, quand on n'a pas plus de details. */
    public FichierException() {
        super("Fichier incorrect ou corrompu");
    }

    /** @param message le message affiche a l'utilisateur */
    public FichierException(String message) {
        super(message);
    }

    /**
     * @param message le message affiche a l'utilisateur
     * @param cause   l'exception Java d'origine
     */
    public FichierException(String message, Throwable cause) {
        super(message, cause);
    }
}