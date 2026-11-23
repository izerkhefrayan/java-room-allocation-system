package projet.exceptions;

public class PersonneInconnueException extends Exception {
    public PersonneInconnueException(String nom) {
        super("Personne inconnue ou hors du groupe : " + nom);
    }

    public PersonneInconnueException() {
        super("Personne inconnue ou hors du groupe");
    }

}