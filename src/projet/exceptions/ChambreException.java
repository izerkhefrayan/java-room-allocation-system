package projet.exceptions;

/**
 * Erreur concernant les chambres 
 */
public abstract class ChambreException extends ProjetException {

    /** @param message le message affiche a l'utilisateur */
    public ChambreException(String message) {
        super(message);
    }
}