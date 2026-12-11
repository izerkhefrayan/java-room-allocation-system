package projet.exceptions;

/**
 * Une personne citee n'appartient pas au groupe.
 */
public class PersonneInconnueException extends PersonneException {

    private String nom;

    public PersonneInconnueException(String nom, int ligne) {
        super("Ligne " + ligne + " : personne inconnue ou hors du groupe : " + nom);
        this.nom = nom;
    }

    public PersonneInconnueException(String nom) {
        super("Personne inconnue ou hors du groupe : " + nom);
        this.nom = nom;
    }

    public PersonneInconnueException() {
        super("Personne inconnue ou hors du groupe");
    }

    public String getNom() {
        return this.nom;
    }
}