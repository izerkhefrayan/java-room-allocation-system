package projet.exceptions;


/**
 * Le contenu du fichier du groupe ne va pas : une ligne mal ecrite, au mauvais endroit,
 * ou quelque chose qui manque.
 */
public class LigneFichierException extends FichierException {

    /** Message par defaut, quand on n'a pas plus de details. */
    public LigneFichierException() {
        super("Une ligne est en format incorrect ou corrompue");
    }

    /** @param message le message affiche, avec le numero de la ligne */
    public LigneFichierException(String message) {
        super(message);
    }
}