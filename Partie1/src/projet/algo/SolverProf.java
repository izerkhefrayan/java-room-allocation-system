package projet.algo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import projet.exceptions.PersonneSansPreferenceException;
import projet.modele.Personne;
import projet.modele.Solution;

public class SolverProf {
        private static final long DUREE_MAX = 2_000_000_000L;   // 2 secondes, en nanosecondes   // nombre de tentatives d'echange
        private static final long GRAINE = 1;    // meme graine = meme resultat

    /**
     * @param personnes personnes avec leurs preferences completes (chambres de 0 a n-1)
     * @param deteste   deteste[i][j] = true si i et j se detestent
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

    /** Chaque personne, dans l'ordre, prend sa chambre preferee encore libre. */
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

    /** Echange les chambres de p et q. */
    private static void echange(int[] s, int p, int q) {
        int chambre = s[p];
        s[p] = s[q];
        s[q] = chambre;
    }

    /** Les personnes que p deteste. */
    private static List<Integer> voisins(boolean[][] deteste, int p) {
        List<Integer> liste = new ArrayList<>();
        for (int q = 0; q < deteste.length; q++) {
            if (deteste[p][q]) liste.add(q);
        }
        return liste;
    }

    /** Nombre de personnes jalouses. */
    private static int cout(List<Personne> personnes, boolean[][] deteste, int[] s) {
        int cout = 0;
        for (int p = 0; p < s.length; p++) {
            if (estJalouse(personnes.get(p).getPreferences(), deteste[p], s, p)) cout++;
        }
        return cout;
    }

    /** p est jalouse si un de ses ennemis a une chambre qu'elle prefere a la sienne. */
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
