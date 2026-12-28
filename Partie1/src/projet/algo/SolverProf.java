package projet.algo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import projet.exceptions.PersonneSansPreferenceException;
import projet.modele.Personne;
import projet.modele.Solution;

/**
 * L'algorithme du sujet, sans rien optimiser. Il nous sert a comparer avec le notre.
 *
 * On part de la solution naive, on echange les chambres de deux personnes qui se detestent
 * et on garde l'echange seulement s'il y a moins de jaloux.
 */
public class SolverProf {
        private static final long DUREE_MAX = 5_000_000_000L;   // 5 secondes, en nanosecondes   // nombre de tentatives d'echange
        private static final long GRAINE = 1;    // meme graine = meme resultat

    /**
     * @param personnes personnes avec leurs preferences completes (chambres de 0 a n-1)
     * @param deteste   deteste[i][j] = true si i et j se detestent
     * @return la solution trouvee a la fin du temps
     * @throws PersonneSansPreferenceException si une personne n'a pas saisi toutes ses preferences
     */
    public static Solution resoudre(List<Personne> personnes, boolean[][] deteste)
            throws PersonneSansPreferenceException {
        Random alea = new Random(GRAINE);
        int n = personnes.size();

        int[] s = solutionNaive(personnes);                     // S <- solutionNaive(E)
        int coutS = cout(personnes, deteste, s);

        long debut = System.nanoTime();
        while (coutS > 0 && System.nanoTime() - debut < DUREE_MAX) {
            int p = alea.nextInt(n);                            // une personne au hasard
            List<Integer> voisins = voisins(deteste, p);
            if (voisins.isEmpty()) continue;                    // p n'a pas de voisin
            int q = voisins.get(alea.nextInt(voisins.size()));  // un voisin de p au hasard

            echange(s, p, q);                                   // S' <- echange(p, q)
            int nouveauCout = cout(personnes, deteste, s);
            if (coutS > nouveauCout) {
                coutS = nouveauCout;                            // S <- S'
            } else {
                echange(s, p, q);                               // pas mieux : on annule
            }
        }
        return new Solution(s);
    }

    /**
     * Chaque personne, dans l'ordre, prend sa chambre preferee encore libre.
     *
     * @param personnes liste des personnes
     * @return s[p] = la chambre de p
     * @throws PersonneSansPreferenceException si une personne n'a pas saisi toutes ses preferences
     */
    private static int[] solutionNaive(List<Personne> personnes) throws PersonneSansPreferenceException {
        int n = personnes.size();
        int[] s = new int[n];
        boolean[] prise = new boolean[n];
        for (int p = 0; p < n; p++) {
            if (!personnes.get(p).estComplete()) throw new PersonneSansPreferenceException();
            for (int c : personnes.get(p).getPreferences()) {
                if (!prise[c]) {
                    s[p] = c;
                    prise[c] = true;
                    break;
                }
            }
        }
        return s;
    }

    /**
     * Echange les chambres de p et q.
     *
     * @param s l'affectation, elle est modifiee
     * @param p une personne
     * @param q une autre personne
     */
    private static void echange(int[] s, int p, int q) {
        int chambre = s[p];
        s[p] = s[q];
        s[q] = chambre;
    }

    /**
     * Les personnes que p deteste.
     *
     * @param deteste la matrice des relations
     * @param p       la personne
     * @return les indices des personnes que p deteste
     */
    private static List<Integer> voisins(boolean[][] deteste, int p) {
        List<Integer> liste = new ArrayList<>();
        for (int q = 0; q < deteste.length; q++) {
            if (deteste[p][q]) liste.add(q);
        }
        return liste;
    }

    /**
     * Nombre de personnes jalouses.
     *
     * @param personnes liste des personnes
     * @param deteste   la matrice des relations
     * @param s         l'affectation a evaluer
     * @return le nombre de jaloux
     */
    private static int cout(List<Personne> personnes, boolean[][] deteste, int[] s) {
        int cout = 0;
        for (int p = 0; p < s.length; p++) {
            if (estJalouse(personnes.get(p).getPreferences(), deteste[p], s, p)) cout++;
        }
        return cout;
    }

    /**
     * p est jalouse si un de ses ennemis a une chambre qu'elle prefere a la sienne.
     *
     * @param prefs   les preferences de p
     * @param ennemis ennemis[q] = true si p deteste q
     * @param s       l'affectation
     * @param p       la personne
     * @return true si p est jalouse
     */
    private static boolean estJalouse(int[] prefs, boolean[] ennemis, int[] s, int p) {
        boolean[] mieux = new boolean[s.length];                // chambres preferees a la sienne
        for (int i = 0; prefs[i] != s[p]; i++) {
            mieux[prefs[i]] = true;
        }
        for (int q = 0; q < s.length; q++) {
            if (ennemis[q] && mieux[s[q]]) return true;
        }
        return false;
    }
}