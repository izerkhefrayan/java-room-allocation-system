package optimisationtests;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import projet.modele.Personne;
import projet.modele.Solution;

/** Un scenario de test : les personnes (avec leurs preferences) et qui deteste qui. */
public class Scenario {

    /** Les personnes, leur indice dans la liste c'est leur numero. */
    private final List<Personne> personnes;
    /** deteste[i][j] = true si les personnes i et j se detestent (matrice symetrique). */
    private final boolean[][] deteste;

    /**
     * @param personnes les personnes avec leurs preferences
     * @param deteste   qui deteste qui (matrice symetrique)
     */
    public Scenario(List<Personne> personnes, boolean[][] deteste) {
        this.personnes = personnes;
        this.deteste = deteste;
    }

    /**
     * Genere un scenario aleatoire. Les memes parametres redonnent le meme scenario.
     *
     * @param n          nombre de personnes (et de chambres, numerotees de 0 a n-1)
     * @param densite    probabilite que deux personnes se detestent, entre 0 et 1
     * @param popularite 0 = gouts au hasard, 1 = chambres populaires, 10 = gouts presque identiques
     * @param graine     graine du generateur aleatoire
     * @return le scenario genere
     */
    public static Scenario generer(int n, double densite, double popularite, long graine) {
        Random r = new Random(graine);

        // 1. les relations : chaque paire est tiree une seule fois
        boolean[][] deteste = new boolean[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (r.nextDouble() < densite) {
                    deteste[i][j] = true;
                    deteste[j][i] = true;
                }
            }
        }

        // 2. la popularite de chaque chambre
        double[] pop = new double[n];
        for (int c = 0; c < n; c++) {
            pop[c] = r.nextDouble();
        }

        // 3. les personnes : chacune note les chambres, puis les trie de la meilleure a la pire
        List<Personne> personnes = new ArrayList<>();
        for (int p = 0; p < n; p++) {
            double[] note = new double[n];
            Integer[] ordre = new Integer[n];
            for (int c = 0; c < n; c++) {
                note[c] = popularite * pop[c] + r.nextDouble();
                ordre[c] = c;
            }
            Arrays.sort(ordre, (a, b) -> Double.compare(note[b], note[a]));

            int[] preferences = new int[n];
            for (int i = 0; i < n; i++) {
                preferences[i] = ordre[i];
            }
            Personne personne = new Personne("P" + p, n);
            personne.setPreferences(preferences);
            personnes.add(personne);
        }

        return new Scenario(personnes, deteste);
    }

    /** @return les personnes du scenario */
    public List<Personne> getPersonnes() {
        return personnes;
    }

    /** @return la matrice qui dit qui deteste qui */
    public boolean[][] getDeteste() {
        return deteste;
    }

    /**
     * Nombre de personnes jalouses dans cette solution, quel que soit l'algo qui l'a trouvee.
     *
     * @param solution la solution a evaluer
     * @return le nombre de jaloux
     */
    public int cout(Solution solution) {
        int cout = 0;
        for (int p = 0; p < personnes.size(); p++) {
            if (estJalouse(p, solution)) cout++;
        }
        return cout;
    }

    /**
     * p est jalouse si un de ses ennemis a une chambre qu'elle prefere a la sienne.
     *
     * @param p        indice de la personne
     * @param solution la solution a evaluer
     * @return true si p est jalouse
     */
    private boolean estJalouse(int p, Solution solution) {
        int n = personnes.size();
        int[] prefs = personnes.get(p).getPreferences();

        // les chambres que p prefere a la sienne
        boolean[] mieux = new boolean[n];
        for (int i = 0; prefs[i] != solution.getChambreAttribuee(p); i++) {
            mieux[prefs[i]] = true;
        }
        for (int q = 0; q < n; q++) {
            if (deteste[p][q] && mieux[solution.getChambreAttribuee(q)]) return true;
        }
        return false;
    }
        /**
 * Genere un scenario dont le cout optimal est 0 : on choisit d'abord une solution
 * cachee, puis on ajoute "deteste" seulement entre des gens qui ne s'envient pas.
 *
 * @param n          nombre de personnes (et de chambres)
 * @param densite probabilite de se detester, parmi les paires autorisees
 * @param popularite pareil que dans generer
 * @param graine     graine du generateur aleatoire
 * @return un scenario ou on sait qu'il existe une solution sans aucun jaloux
 */
public static Scenario genererCoutZero(int n, double densite, double popularite, long graine) {
    List<Personne> personnes = generer(n, 0, popularite, graine).getPersonnes(); // sans ennemis
    Random r = new Random(graine + 1_000_000);

    // rang[p][c] : position de la chambre c dans les preferences de p
    int[][] rang = new int[n][n];
    for (int p = 0; p < n; p++) {
        int[] prefs = personnes.get(p).getPreferences();
        for (int i = 0; i < n; i++) rang[p][prefs[i]] = i;
    }

    // 1. la solution cachee : une solution naive, dans un ordre au hasard
    List<Integer> ordre = new ArrayList<>();
    for (int p = 0; p < n; p++) ordre.add(p);
    Collections.shuffle(ordre, r);
    int[] cachee = new int[n];
    boolean[] prise = new boolean[n];
    for (int p : ordre) {
        for (int c : personnes.get(p).getPreferences()) {
            if (!prise[c]) {
                cachee[p] = c;
                prise[c] = true;
                break;
            }
        }
    }

    // 2. les relations : jamais entre deux personnes dont l'une envie l'autre
    boolean[][] deteste = new boolean[n][n];
    for (int i = 0; i < n; i++) {
        for (int j = i + 1; j < n; j++) {
            boolean iEnvieJ = rang[i][cachee[j]] < rang[i][cachee[i]];
            boolean jEnvieI = rang[j][cachee[i]] < rang[j][cachee[j]];
            if (!iEnvieJ && !jEnvieI && r.nextDouble() < densite) {
                deteste[i][j] = true;
                deteste[j][i] = true;
            }
        }
    }

    // 3. verification : la solution cachee doit valoir 0
    Scenario s = new Scenario(personnes, deteste);
    if (s.cout(new Solution(cachee)) != 0) {
        throw new IllegalStateException("La solution cachee devrait avoir un cout de 0");
    }
    return s;
}
}