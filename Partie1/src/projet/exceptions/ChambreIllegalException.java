package projet.exceptions;

/**
 * Chambre inexistante, hors limites.
 */
public class ChambreIllegalException extends ChambreException {

    /** Indice de la case des preferences ou l'on s'est arrete ou -1 si non applicable */
    private int indiceArret;

    /**
     * @param message     le message affiche a l'utilisateur
     * @param indiceArret la case des preferences ou on s'est arrete
     */
    public ChambreIllegalException(String message, int indiceArret) {
        super(message);
        this.indiceArret = indiceArret;
    }

    /**
     * Avec le message par defaut.
     *
     * @param indiceArret la case des preferences ou on s'est arrete
     */
    public ChambreIllegalException(int indiceArret) {
        super("la chambre saisie n'existe pas ");
        this.indiceArret = indiceArret;
    }

    /** @param message le message affiche a l'utilisateur */
    public ChambreIllegalException(String message) {
        super(message);
        this.indiceArret = -1;
    }

    /** @return la case ou on s'est arrete, ou -1 */
    public int getIndiceArret() {
        return this.indiceArret;
    }
}