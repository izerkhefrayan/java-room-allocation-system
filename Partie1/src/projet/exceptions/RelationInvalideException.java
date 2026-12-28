package projet.exceptions;


/**
 * Une relation "ne s'aiment pas" impossible : une personne avec elle-meme, ou une relation
 * qui existe deja.
 */
public class RelationInvalideException extends ProjetException {

    /** indice de la premiere personne, -1 si on ne le connait pas */
    private int i = -1;
    /** indice de la deuxieme personne, -1 si on ne le connait pas */
    private int j = -1;

    /**
     * @param message le message affiche a l'utilisateur
     * @param i       indice de la premiere personne
     * @param j       indice de la deuxieme personne
     */
    public RelationInvalideException(String message, int i, int j) {
        super(message);
        this.i = i;
        this.j = j;
    }

    /**
     * Avec le message par defaut.
     *
     * @param i indice de la premiere personne
     * @param j indice de la deuxieme personne
     */
    public RelationInvalideException(int i, int j) {
        super("La relation est invalide ");
        this.i = i;
        this.j = j;
    }

    /** @param message le message affiche a l'utilisateur */
    public RelationInvalideException(String message) {
        super(message);
    }

    /** @return l'indice de la premiere personne, ou -1 */
    public int getI() {
        return this.i;
    }

    /** @return l'indice de la deuxieme personne, ou -1 */
    public int getJ() {
        return this.j;
    }
}