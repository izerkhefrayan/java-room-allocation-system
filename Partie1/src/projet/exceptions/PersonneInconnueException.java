package projet.exceptions;

/**
 * Etends la classe Exception (obligation de la traiter)
 * Exception sert a representer les erreurs liees aux personnes inconnues
 */
public class PersonneInconnueException extends Exception {
    public PersonneInconnueException(String nom) {
        super("Personne inconnue ou hors du groupe : " + nom);
    }

    public PersonneInconnueException() {
        super("Personne inconnue ou hors du groupe");
    }

}