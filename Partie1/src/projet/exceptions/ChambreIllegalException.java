package projet.exceptions;

/**
 * Chambre inexistante, hors limites.
 */
public class ChambreIllegalException extends ChambreException {

    /** Indice de la case des preferences ou l'on s'est arrete ou -1 si non applicable */
    private int indiceArret;

    public ChambreIllegalException(String message, int indiceArret) {
        super(message);
        this.indiceArret = indiceArret;
    }

    public ChambreIllegalException(int indiceArret) {
        super("la chambre saisie n'existe pas ");
        this.indiceArret = indiceArret;
    }

    public ChambreIllegalException(String message) {
        super(message);
        this.indiceArret = -1;
    }

    public int getIndiceArret() {
        return this.indiceArret;
    }
}