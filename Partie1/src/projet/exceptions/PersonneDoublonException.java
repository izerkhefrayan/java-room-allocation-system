package projet.exceptions;

/**
 * Deux personnes du groupe portent le meme nom.
 */
public class PersonneDoublonException extends PersonneException {

    /** indice de la personne en double, -1 si on ne le connait pas */
    private int indice = -1;

    /**
     * @param nom    le nom en double
     * @param indice l'indice de la personne
     */
    public PersonneDoublonException(String nom, int indice) {
        super("la personne suivante: " + nom + " est en doublon dans le groupe");
        this.indice = indice;
    }

    /** @param message le message affiche a l'utilisateur */
    public PersonneDoublonException(String message) {
        super(message);
    }

    /** Message par defaut, quand on n'a pas plus de details. */
    public PersonneDoublonException() {
        super("il existe au moins une personne en doublon dans le groupe");
    }

    /** @return l'indice de la personne, ou -1 */
    public int getIndice() {
        return this.indice;
    }
}