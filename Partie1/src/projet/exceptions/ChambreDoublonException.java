package projet.exceptions;

/**
 * Deux chambres squi portent le meme nom.
 */
public class ChambreDoublonException extends ChambreException {

    /** @param message le message affiche, avec le numero de la ligne */
    public ChambreDoublonException(String message) {
        super(message);
    }

    /** Message par defaut, quand on n'a pas plus de details. */
    public ChambreDoublonException() {
        super("une chambre est un doublon");
    }
}