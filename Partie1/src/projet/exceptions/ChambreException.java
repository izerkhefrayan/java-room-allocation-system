package projet.exceptions;

/**
 * Erreur concernant les chambres 
 */
public abstract class ChambreException extends ProjetException {

    public ChambreException(String message) {
        super(message);
    }
}