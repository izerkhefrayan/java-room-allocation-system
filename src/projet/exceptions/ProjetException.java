package projet.exceptions;

/**
 * La mere de toutes nos exceptions. Elles correspondent aux erreurs de l'utilisateur ou
 * du fichier, donc le message doit etre comprehensible par n'importe qui.
 * Avec un seul catch (ProjetException e) on les attrape toutes.
 */
public abstract class ProjetException extends Exception {

    /** @param message le message affiche a l'utilisateur */
    protected ProjetException(String message) {
        super(message);
    }

    /**
     * @param message le message affiche a l'utilisateur
     * @param cause   l'exception Java d'origine, par exemple une IOException
     */
    protected ProjetException(String message, Throwable cause) {
        super(message, cause);
    }
}