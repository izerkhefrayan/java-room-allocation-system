package projet.exceptions;

/**
 * Les preferences d'une personne ont deja ete donnees une premiere fois.
 */
public class PersonnePreferanceDejaDonneeException extends PreferencesException {
    /** la personne concernee (mode manuel seulement) */
    private String nom;
    /** les nouvelles preferences tapees, pas encore enregistrees */
    private String[] chambres;

    /**
     * Pour le mode fichier : c'est une erreur, donc juste un message.
     *
     * @param message le message affiche, avec le numero de la ligne
     */
    public PersonnePreferanceDejaDonneeException(String message) {
        super(message);
        this.nom=null;
        this.chambres=null;
    }

    /**
     * Pour le mode manuel : on garde ce qui a ete tape, comme ca si l'utilisateur veut
     * remplacer ses preferences le menu n'a pas besoin de lui redemander.
     *
     * @param nom      la personne
     * @param chambres ses nouvelles preferences
     */
    public PersonnePreferanceDejaDonneeException(String nom, String[] chambres) {
        super("Les preferences de " + nom + " ont deja ete donnees.");
        this.nom = nom;
        this.chambres = chambres;
    }

    /** @return la personne, ou null en mode fichier */
    public String getNom() { return nom; }

    /** @return les nouvelles preferences, ou null en mode fichier */
    public String[] getChambres() { return chambres; }
}