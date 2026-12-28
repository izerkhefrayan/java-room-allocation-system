package projet.exceptions;

/**
 * Chambre inexistante, hors limites.
 */
public class ChambreIllegalException extends ChambreException {

    /** @param message le message affiche a l'utilisateur */
    public ChambreIllegalException(String message) {
        super(message);
    }
}