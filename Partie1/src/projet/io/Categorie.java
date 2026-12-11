package projet.io;

public enum Categorie {
    PERSONNE("personne"),
    CHAMBRE("chambre"),
    DETESTE("deteste"),
    PREFERENCES("preferences");

    private final String motCle;

    Categorie(String motCle) {
        this.motCle = motCle;
    }

    public String getMotCle() {
        return motCle;
    }

    /** Renvoie la categorie correspondant au mot-cle, ou null si le mot est inconnu. */
    public static Categorie depuisMotCle(String mot) {
        for (Categorie c : values()) {
            if (c.motCle.equals(mot)) {
                return c;
            }
        }
        return null;
    }
}
