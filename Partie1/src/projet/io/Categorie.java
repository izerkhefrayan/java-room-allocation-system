package projet.io;

/**
 * Les types de lignes qu'on peut trouver dans le fichier du groupe.
 * L'ordre est important : c'est l'ordre dans lequel les lignes doivent apparaitre,
 * LecteurFichier s'en sert pour comparer deux lignes.
 */
public enum Categorie {
    PERSONNE("personne"),
    CHAMBRE("chambre"),
    DETESTE("deteste"),
    PREFERENCES("preferences");

    /** le mot au debut de la ligne dans le fichier */
    private final String motCle;

    /** @param motCle le mot au debut de la ligne */
    Categorie(String motCle) {
        this.motCle = motCle;
    }

    /** @return le mot-cle, par exemple "deteste" */
    public String getMotCle() {
        return motCle;
    }

    /**
     * Renvoie la categorie correspondant au mot-cle, ou null si le mot est inconnu.
     *
     * @param mot le mot lu dans le fichier
     * @return la categorie, ou null
     */
    public static Categorie depuisMotCle(String mot) {
        for (Categorie c : values()) {
            if (c.motCle.equals(mot)) {
                return c;
            }
        }
        return null;
    }
}