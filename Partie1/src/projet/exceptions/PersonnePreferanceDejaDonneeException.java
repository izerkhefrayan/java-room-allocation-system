package projet.exceptions;

/**
 * Les preferences d'une personne ont deja ete donnees une premiere fois.
 */
public class PersonnePreferanceDejaDonneeException extends PreferencesException {
    private String nom;
    private String[] chambres;

    public PersonnePreferanceDejaDonneeException(String message) {
        super(message);
        this.nom=null;
        this.chambres=null;
    }

    public PersonnePreferanceDejaDonneeException(String nom, String[] chambres) {
        super("Les preferences de " + nom + " ont deja ete donnees.");
        this.nom = nom;
        this.chambres = chambres;
    }

    public String getNom() { return nom; }

    public String[] getChambres() { return chambres; }
}