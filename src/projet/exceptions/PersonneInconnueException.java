package projet.exceptions;

/**
 * Une personne citee n'appartient pas au groupe.
 */
public class PersonneInconnueException extends PersonneException {

    /**
     * Pour le mode fichier, le message donne aussi la ligne.
     *
     * @param nom   le nom qu'on n'a pas trouve
     * @param ligne le numero de la ligne dans le fichier
     */
    public PersonneInconnueException(String nom, int ligne) {
        super("Ligne " + ligne + " : personne inconnue ou hors du groupe : " + nom);
    }

    /**
     * Attention on donne juste le nom, le message est fait ici.
     *
     * @param nom le nom qu'on n'a pas trouve
     */
    public PersonneInconnueException(String nom) {
        super("Personne inconnue ou hors du groupe : " + nom);
    }
}