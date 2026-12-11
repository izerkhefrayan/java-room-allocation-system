
package projet.io;

public final class SaisieUtil {

    private SaisieUtil() {

    }

    public static boolean verifierLignePersonne(String ligne, int indiceLigne) throws FormatFichierException {
        String maLigne = ligne.trim();

        if (!maLigne.matches("personne\\([^()]+\\)\\.")) {

            if (!maLigne.endsWith(".")) {
                throw new FormatFichierException("Il manque le '.' à la fin de la ligne " + indiceLigne);
            }

            int ouvrante = maLigne.indexOf("(");
            if (ouvrante == -1) {
                throw new FormatFichierException("Il manque une parenthèse ouvrante à la ligne " + indiceLigne);
            }

            int fermante = maLigne.indexOf(")");
            if (fermante == -1) {
                throw new FormatFichierException("Il manque une parenthèse fermante à la ligne " + indiceLigne);
            }

            if (fermante < ouvrante) {
                throw new FormatFichierException("Les parenthèses sont placées dans le mauvais ordre à la ligne " + indiceLigne);
            }

            if (!maLigne.startsWith("personne(")) {
                throw new FormatFichierException("La ligne " + indiceLigne + " doit commencer par le mot : personne");
            }

            if (fermante != maLigne.length() - 2) {
                throw new FormatFichierException("Caractères inattendus après la parenthèse fermante à la ligne " + indiceLigne);
            }

            if (maLigne.indexOf("(", ouvrante + 1) != -1 ||
                maLigne.indexOf(")", ouvrante + 1) != fermante) {
                throw new FormatFichierException("Nombre de parenthèses incorrect à la ligne " + indiceLigne);
            }

            String argument = maLigne.substring(ouvrante + 1, maLigne.lastIndexOf(")"));
            String[] arguments = argument.split(",", -1);

            if (arguments.length != 1) {
                throw new FormatFichierException("La ligne " + indiceLigne + " doit contenir un seul argument entre parenthèses");
            }

            throw new FormatFichierException("Format de ligne invalide à la ligne " + indiceLigne);
        }

        return true;
    }

    public static boolean verifierLigneChambre(String ligne, int indiceLigne) throws FormatFichierException {
        String maLigne = ligne.trim();

        if (!maLigne.matches("chambre\\([^()]+\\)\\.")) {

            if (!maLigne.endsWith(".")) {
                throw new FormatFichierException("Il manque le '.' à la fin de la ligne " + indiceLigne);
            }

            int ouvrante = maLigne.indexOf("(");
            if (ouvrante == -1) {
                throw new FormatFichierException("Il manque une parenthèse ouvrante à la ligne " + indiceLigne);
            }

            int fermante = maLigne.indexOf(")");
            if (fermante == -1) {
                throw new FormatFichierException("Il manque une parenthèse fermante à la ligne " + indiceLigne);
            }

            if (fermante < ouvrante) {
                throw new FormatFichierException("Les parenthèses sont placées dans le mauvais ordre à la ligne " + indiceLigne);
            }

            if (!maLigne.startsWith("chambre(")) {
                throw new FormatFichierException("La ligne " + indiceLigne + " doit commencer par le mot : chambre");
            }

            if (fermante != maLigne.length() - 2) {
                throw new FormatFichierException("Caractères inattendus après la parenthèse fermante à la ligne " + indiceLigne);
            }

            if (maLigne.indexOf("(", ouvrante + 1) != -1 ||
                maLigne.indexOf(")", ouvrante + 1) != fermante) {
                throw new FormatFichierException("Nombre de parenthèses incorrect à la ligne " + indiceLigne);
            }

            String argument = maLigne.substring(ouvrante + 1, maLigne.lastIndexOf(")"));
            String[] arguments = argument.split(",", -1);

            if (arguments.length != 1) {
                throw new FormatFichierException("La ligne " + indiceLigne + " doit contenir un seul argument entre parenthèses");
            }

            throw new FormatFichierException("Format de ligne invalide à la ligne " + indiceLigne);
        }

        return true;
    }

    public static boolean verifierLigneDeteste(String ligne, int indiceLigne) throws FormatFichierException {
        String maLigne = ligne.trim();

        if (!maLigne.matches("deteste\\([^()]+\\)\\.")) {

            if (!maLigne.endsWith(".")) {
                throw new FormatFichierException("Il manque le '.' à la fin de la ligne " + indiceLigne);
            }

            int ouvrante = maLigne.indexOf("(");
            if (ouvrante == -1) {
                throw new FormatFichierException("Il manque une parenthèse ouvrante à la ligne " + indiceLigne);
            }

            int fermante = maLigne.indexOf(")");
            if (fermante == -1) {
                throw new FormatFichierException("Il manque une parenthèse fermante à la ligne " + indiceLigne);
            }

            if (fermante < ouvrante) {
                throw new FormatFichierException("Les parenthèses sont placées dans le mauvais ordre à la ligne " + indiceLigne);
            }

            if (!maLigne.startsWith("deteste(")) {
                throw new FormatFichierException("La ligne " + indiceLigne + " doit commencer par le mot : deteste");
            }

            if (fermante != maLigne.length() - 2) {
                throw new FormatFichierException("Caractères inattendus après la parenthèse fermante à la ligne " + indiceLigne);
            }

            if (maLigne.indexOf("(", ouvrante + 1) != -1 ||
                maLigne.indexOf(")", ouvrante + 1) != fermante) {
                throw new FormatFichierException("Nombre de parenthèses incorrect à la ligne " + indiceLigne);
            }

            String argument = maLigne.substring(ouvrante + 1, maLigne.lastIndexOf(")"));
            String[] arguments = argument.split(",", -1);

            if (arguments.length != 2) {
                throw new FormatFichierException("La ligne " + indiceLigne + " doit contenir deux arguments entre parenthèses");
            }

            throw new FormatFichierException("Format de ligne invalide à la ligne " + indiceLigne);
        }

        return true;
    }

    public static boolean verifierLignePreferences(String ligne, int n, int indiceLigne) throws FormatFichierException {
        String maLigne = ligne.trim();

        if (!maLigne.matches("preferences\\([^()]+\\)\\.")) {

            if (!maLigne.endsWith(".")) {
                throw new FormatFichierException("Il manque le '.' à la fin de la ligne " + indiceLigne);
            }

            int ouvrante = maLigne.indexOf("(");
            if (ouvrante == -1) {
                throw new FormatFichierException("Il manque une parenthèse ouvrante à la ligne " + indiceLigne);
            }

            int fermante = maLigne.indexOf(")");
            if (fermante == -1) {
                throw new FormatFichierException("Il manque une parenthèse fermante à la ligne " + indiceLigne);
            }

            if (fermante < ouvrante) {
                throw new FormatFichierException("Les parenthèses sont placées dans le mauvais ordre à la ligne " + indiceLigne);
            }

            if (!maLigne.startsWith("preferences(")) {
                throw new FormatFichierException("La ligne " + indiceLigne + " doit commencer par le mot : preferences");
            }

            if (fermante != maLigne.length() - 2) {
                throw new FormatFichierException("Caractères inattendus après la parenthèse fermante à la ligne " + indiceLigne);
            }

            if (maLigne.indexOf("(", ouvrante + 1) != -1 ||
                maLigne.indexOf(")", ouvrante + 1) != fermante) {
                throw new FormatFichierException("Nombre de parenthèses incorrect à la ligne " + indiceLigne);
            }

            String argument = maLigne.substring(ouvrante + 1, maLigne.lastIndexOf(")"));
            String[] arguments = argument.split(",", -1);

            if (arguments.length != n) {
                throw new FormatFichierException("La ligne " + indiceLigne + " doit contenir exactement " + n + " arguments entre parenthèses");
            }

            throw new FormatFichierException("Format de ligne invalide à la ligne " + indiceLigne);
        }

        return true;
    }

    
}
