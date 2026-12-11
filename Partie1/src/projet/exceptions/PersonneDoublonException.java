package projet.exceptions;

/**
 * Deux personnes du groupe portent le meme nom.
 */
public class PersonneDoublonException extends PersonneException {

    private int indice = -1;

    public PersonneDoublonException(String nom, int indice) {
        super("la personne suivante: " + nom + " est en doublon dans le groupe");
        this.indice = indice;
    }

    public PersonneDoublonException(String message) {
        super(message);
    }

    public PersonneDoublonException() {
        super("il existe au moins une personne en doublon dans le groupe");
    }

    public int getIndice() {
        return this.indice;
    }
}