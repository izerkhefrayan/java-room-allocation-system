package projet.exceptions;

/**
 * Etends la classe Exception (obligation de la traiter)
 * Exception sert a representer les erreurs liees aux personnes inconnues
 */
public class PersonneInconnueException extends Exception {
    private String nom;

    public PersonneInconnueException(String nom) {
        super("Personne inconnue ou hors du groupe : " + nom);
        this.nom=nom;
    }

    public PersonneInconnueException() {
        super("Personne inconnue ou hors du groupe");
    }

    public String getNom(){
        return this.nom;
    }

}