package projet.algo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import projet.exceptions.PersonneSansPreferenceException;
import projet.modele.Personne;
import projet.modele.Solution;

/**
 * Minimise le nombre de personnes jalouses.
 * n <= 10 : toutes les affectations. Sinon : recuit simule avec redemarrages.
 * Les personnes et les chambres sont numerotees de 0 a n-1.
 * Reutilise Solver.SolutionNaive, Solution.getChambreAttribuee et
 * Solution.echangerChambres.
 */
public class SolverOptimiseEuristiqueDecente {

    private static final int SEUIL_EXACT = 10;
    private static final long DUREE_MAX = 2_000_000_000L;
    private static final double T_DEBUT = 0.3;
    private static final double T_FIN = 0.05;
    private static final double POIDS_ENVIES = 0.1;
    private static final int REDEMARRAGES = 30;

    public static Solution resoudre(List<Personne> personnes, boolean[][] deteste)
            throws PersonneSansPreferenceException {
        verifierDonnees(personnes, deteste);
        Etat etat = new Etat(personnes, deteste);
        etat.initialiser(Solver.SolutionNaive(personnes));

        if (etat.cout == 0) {
            return new Solution(etat.copie());
        }
        if (etat.n <= SEUIL_EXACT) {
            return new Solution(exhaustif(etat));
        }
        return new Solution(recuit(personnes, etat));
    }

    private static void verifierDonnees(List<Personne> personnes, boolean[][] deteste)
            throws PersonneSansPreferenceException {
        int n = personnes.size();
        if (deteste.length != n) {
            throw new IllegalArgumentException("Matrice de taille incorrecte");
        }
        for (int p = 0; p < n; p++) {
            if (deteste[p].length != n) {
                throw new IllegalArgumentException("Matrice de taille incorrecte");
            }
            if (!personnes.get(p).estComplete()) throw new PersonneSansPreferenceException();
            int[] preferences = personnes.get(p).getPreferences();
            if (preferences.length != n) throw new PersonneSansPreferenceException();
            boolean[] vue = new boolean[n];
            for (int c : preferences) {
                if (c < 0 || c >= n || vue[c]) {
                    throw new IllegalArgumentException("Preferences invalides");
                }
                vue[c] = true;
            }
        }
    }

    // ------------------------------------------------------------------
    // Affectation courante, mise a jour incrementalement
    // ------------------------------------------------------------------

    private static final class Etat {
        final int n;
        final int[][] rang;    // rang[p][c] : position de la chambre c pour p
        final int[][] voisins; // personnes que p n'aime pas
        final int[] envies;    // nb de voisins dont p prefere la chambre
        final int[] jaloux;    // les "cout" premieres cases : les jaloux
        final int[] position;  // case de p dans jaloux, ou -1
        Solution solution;
        int cout;
        int totalEnvies;

        Etat(List<Personne> personnes, boolean[][] deteste) {
            n = personnes.size();
            rang = new int[n][n];
            voisins = new int[n][];
            envies = new int[n];
            jaloux = new int[n];
            position = new int[n];
            for (int p = 0; p < n; p++) {
                int[] preferences = personnes.get(p).getPreferences();
                for (int i = 0; i < n; i++) rang[p][preferences[i]] = i;

                int[] liste = new int[n];
                int degre = 0;
                for (int q = 0; q < n; q++) {
                    if (q != p && (deteste[p][q] || deteste[q][p])) liste[degre++] = q;
                }
                voisins[p] = Arrays.copyOf(liste, degre);
            }
        }

        int chambre(int p) {
            return solution.getChambreAttribuee(p);
        }

        int[] copie() {
            int[] chambres = new int[n];
            for (int p = 0; p < n; p++) chambres[p] = chambre(p);
            return chambres;
        }

        /** Adopte une affectation (qui sera modifiee) et calcule tout. */
        void initialiser(Solution depart) {
            solution = depart;
            cout = 0;
            totalEnvies = 0;
            for (int p = 0; p < n; p++) {
                envies[p] = 0;
                position[p] = -1;
            }
            for (int p = 0; p < n; p++) recalculer(p);
        }

        boolean prefere(int p, int c) {
            return rang[p][c] < rang[p][chambre(p)];
        }

        private void fixerEnvies(int p, int valeur) {
            totalEnvies += valeur - envies[p];
            envies[p] = valeur;
            if (valeur > 0 && position[p] < 0) {
                position[p] = cout;
                jaloux[cout++] = p;
            } else if (valeur == 0 && position[p] >= 0) {
                int dernier = jaloux[--cout];
                jaloux[position[p]] = dernier;
                position[dernier] = position[p];
                position[p] = -1;
            }
        }

        private void recalculer(int p) {
            int total = 0;
            for (int v : voisins[p]) {
                if (prefere(p, chambre(v))) total++;
            }
            fixerEnvies(p, total);
        }

        private void voisinDeplace(int x, int avant, int apres) {
            int e = envies[x];
            if (prefere(x, avant)) e--;
            if (prefere(x, apres)) e++;
            fixerEnvies(x, e);
        }

        /** Echange les chambres de a et b (differents) ; le refaire annule. */
        void echanger(int a, int b) {
            int ca = chambre(a);
            int cb = chambre(b);
            for (int x : voisins[a]) if (x != b) voisinDeplace(x, ca, cb);
            for (int x : voisins[b]) if (x != a) voisinDeplace(x, cb, ca);
            solution.echangerChambres(a, b);
            recalculer(a);
            recalculer(b);
        }
    }

    // ------------------------------------------------------------------
    // Petits groupes : algorithme de Heap
    // ------------------------------------------------------------------

    private static int[] exhaustif(Etat etat) {
        int[] meilleure = etat.copie();
        int meilleurCout = etat.cout;
        int[] compteur = new int[etat.n];
        int i = 1;
        while (i < etat.n && meilleurCout > 0) {
            if (compteur[i] < i) {
                etat.echanger(i % 2 == 0 ? 0 : compteur[i], i);
                if (etat.cout < meilleurCout) {
                    meilleurCout = etat.cout;
                    meilleure = etat.copie();
                }
                compteur[i]++;
                i = 1;
            } else {
                compteur[i] = 0;
                i++;
            }
        }
        return meilleure;
    }

    // ------------------------------------------------------------------
    // Grands groupes : recuit simule
    // ------------------------------------------------------------------

    private static int[] recuit(List<Personne> personnes, Etat etat)
            throws PersonneSansPreferenceException {
        int n = etat.n;
        Random alea = new Random();
        int[] meilleure = etat.copie(); // la solution naive
        int meilleurCout = etat.cout;
        int iterations = 20_000 + 200 * n;
        double refroidissement = Math.pow(T_FIN / T_DEBUT, 1.0 / iterations);
        long debut = System.nanoTime();
        long fin = debut + DUREE_MAX;
        long finRecuit = debut + DUREE_MAX * 95 / 100;

        int[] ordre = new int[n];
        for (int i = 0; i < n; i++) ordre[i] = i;
        boolean tempsEcoule = false;

        for (int essai = 0; essai < REDEMARRAGES && !tempsEcoule; essai++) {
            if (essai > 0) melanger(ordre, alea);
            etat.initialiser(depart(personnes, ordre));
            double temperature = T_DEBUT;

            for (int it = 0; it <= iterations; it++) {
                if (etat.cout < meilleurCout) {
                    meilleurCout = etat.cout;
                    meilleure = etat.copie();
                }
                if (meilleurCout == 0) return meilleure;
                if ((it & 1023) == 0 && System.nanoTime() > finRecuit) {
                    tempsEcoule = true;
                    break;
                }

                int p = choisirPersonne(etat, alea);
                int q = alea.nextInt(n - 1);
                if (q >= p) q++;

                double avant = energie(etat);
                etat.echanger(p, q);
                double delta = energie(etat) - avant;
                if (delta > 0 && alea.nextDouble() >= Math.exp(-delta / temperature)) {
                    etat.echanger(p, q);
                }
                temperature *= refroidissement;
            }
            if (etat.cout < meilleurCout) { // dernier echange de l'essai
                meilleurCout = etat.cout;
                meilleure = etat.copie();
            }
        }

        if (meilleurCout > 0) {
            etat.initialiser(new Solution(meilleure.clone()));
            descente(etat, fin);
            if (etat.cout < meilleurCout) meilleure = etat.copie();
        }
        return meilleure;
    }

    /** Teste toutes les paires tant qu'un echange reduit le cout. */
    private static void descente(Etat etat, long echeance) {
        boolean progres = true;
        while (progres && etat.cout > 0) {
            progres = false;
            for (int i = 0; i < etat.n - 1; i++) {
                if (System.nanoTime() > echeance) return;
                for (int j = i + 1; j < etat.n; j++) {
                    int avant = etat.cout;
                    etat.echanger(i, j);
                    if (etat.cout < avant) progres = true;
                    else etat.echanger(i, j);
                }
            }
        }
    }

    /** Solver.SolutionNaive applique aux personnes prises dans l'ordre donne. */
    private static Solution depart(List<Personne> personnes, int[] ordre)
            throws PersonneSansPreferenceException {
        List<Personne> melangees = new ArrayList<>();
        for (int p : ordre) melangees.add(personnes.get(p));

        Solution naive = Solver.SolutionNaive(melangees);
        int[] chambres = new int[ordre.length]; // retour aux indices d'origine
        for (int i = 0; i < ordre.length; i++) {
            chambres[ordre[i]] = naive.getChambreAttribuee(i);
        }
        return new Solution(chambres);
    }

    private static void melanger(int[] t, Random alea) {
        for (int i = t.length - 1; i > 0; i--) {
            int j = alea.nextInt(i + 1);
            int tmp = t[i];
            t[i] = t[j];
            t[j] = tmp;
        }
    }

    private static double energie(Etat etat) {
        return etat.cout + POIDS_ENVIES * etat.totalEnvies;
    }

    /** Un jaloux ou une personne qu'il envie ; 1 fois sur 10, n'importe qui. */
    private static int choisirPersonne(Etat etat, Random alea) {
        if (etat.cout == 0 || alea.nextInt(10) == 0) return alea.nextInt(etat.n);
        int x = etat.jaloux[alea.nextInt(etat.cout)];
        if (alea.nextBoolean()) return x;
        int choisi = x;
        int vus = 0;
        for (int v : etat.voisins[x]) {
            if (etat.prefere(x, etat.chambre(v)) && alea.nextInt(++vus) == 0) choisi = v;
        }
        return choisi;
    }
}