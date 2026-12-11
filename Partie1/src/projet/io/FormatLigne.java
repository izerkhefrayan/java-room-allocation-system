package projet.io;

import projet.exceptions.LigneFichierException;

public final class FormatLigne {

    private FormatLigne() {}

    /**
     * Verifie la syntaxe d'une ligne et renvoie sa categorie.
     * @param ligne la ligne lue
     * @param indiceLigne son numero dans le fichier (pour les messages)
     * @return la categorie de la ligne
     * @throws LigneFichierException si la syntaxe est incorrecte
     */
    public static Categorie verifier(String ligne, int indiceLigne) throws LigneFichierException {
        String maLigne = ligne.trim();

        if (!maLigne.endsWith(".")) {
            throw new LigneFichierException("Il manque le '.' à la fin de la ligne " + indiceLigne);
        }

        int ouvrante = maLigne.indexOf('(');
        int fermante = maLigne.indexOf(')');

        if (ouvrante == -1) {
            throw new LigneFichierException("Il manque une parenthèse ouvrante à la ligne " + indiceLigne);
        }
        if (fermante == -1) {
            throw new LigneFichierException("Il manque une parenthèse fermante à la ligne " + indiceLigne);
        }
        if (fermante < ouvrante) {
            throw new LigneFichierException("Les parenthèses sont dans le mauvais ordre à la ligne " + indiceLigne);
        }
        if (fermante != maLigne.length() - 2) { //ca finie avec le ).
            throw new LigneFichierException("Caractères inattendus après la parenthèse fermante à la ligne " + indiceLigne);
        }
        if (maLigne.indexOf('(', ouvrante + 1) != -1 || maLigne.indexOf(')', fermante + 1) != -1) {
            throw new LigneFichierException("Nombre de parenthèses incorrect à la ligne " + indiceLigne);
        }// le nombre de parenthese doit etre : une ouvrante , une fermante

        Categorie categorie = Categorie.depuisMotCle(maLigne.substring(0, ouvrante)); //de 0 a ouvrante-1
        if (categorie == null) {
            throw new LigneFichierException("Ligne " + indiceLigne + " : mot-clé inconnu "
                    + "(attendu : personne, chambre, deteste ou preferences)");
        }

        String[] arguments = maLigne.substring(ouvrante + 1, fermante).split(",", -1);
        verifierNoms(arguments, indiceLigne);
        verifierNombreArguments(categorie, arguments.length, indiceLigne);

        return categorie;
    }

    public static String[] getArguments(String ligne) {
        String l = ligne.trim();
        return l.substring(l.indexOf('(') + 1, l.indexOf(')')).split(",", -1);
    }

    private static void verifierNoms(String[] arguments, int indiceLigne) throws LigneFichierException {
        for (String nom : arguments) {
            if (nom.isEmpty()) {
                throw new LigneFichierException("Un nom est vide à la ligne " + indiceLigne);
            }
            if (!nom.matches("[A-Za-z0-9]+")) { // format alphanumerique
                throw new LigneFichierException("Le nom " + nom + " est invalide à la ligne " + indiceLigne + " (lettres et chiffres uniquement) ");
            }
        }
    }

    private static void verifierNombreArguments(Categorie c, int nb, int indiceLigne) throws LigneFichierException {
        int attendu = 0;
        if (c == Categorie.PERSONNE || c == Categorie.CHAMBRE) attendu = 1;
        if (c == Categorie.DETESTE) attendu = 2;

        if (attendu != 0 && nb != attendu) {
            throw new LigneFichierException("La ligne " + indiceLigne + " doit contenir " + attendu
                    + " argument(s) pour \"" + c.getMotCle() + "\", mais en contient " + nb);
        }
        if (c == Categorie.PREFERENCES && nb < 2) {
            throw new LigneFichierException("La ligne " + indiceLigne
                    + " : \"preferences\" attend une personne suivie de ses chambres");
        }
    }
}