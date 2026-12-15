package projet.exceptions;

/**
 * Deux chambres squi portent le meme nom.
 */
public class ChambreDoublonException extends ChambreException {

    public ChambreDoublonException(String message) {
        super(message);
    }

    public ChambreDoublonException() {
        super("une chambre est un doublon");
    }
}