package projet.algo;

import java.util.List;
import java.util.Random;

import projet.exceptions.PersonneSansPreferenceException;
import projet.modele.Personne;
import projet.modele.Solution;

/**
 * Resolution automatique : minimiser le nombre de personnes jalouses.
 *
 * Evolution a partir de l'algorithme naif :
 *  ETAPE 1 : naif accelere (tableau de booleens), utilise comme point de depart.
 *  ETAPE 2 : pretraitement (rang de chaque chambre, listes de voisins).
 *  ETAPE 3 : mise a jour incrementale du cout lors d'un echange.
 *  ETAPE 4 : recherche exhaustive (optimale) pour les petits groupes.
 *  ETAPE 5 : on cree 30 solutions de depart et on garde la meilleure.
 *  ETAPE 6 : un seul long recuit simule (2 s) a partir de cette solution.
 *
 * Convention : personnes numerotees de 0 a n-1, chambres de 0 a n-1.
 */
public class SolverPrincipalOptimiser {

    /** Jusqu'a cette taille, on teste toutes les affectations (10! = 3 628 800). */
    private static final int SEUIL_EXACT = 10;
    /** Nombre de solutions de depart creees avant le recuit. */
    private static final int NB_DEPARTS = 30;
    /** Budget de temps du recuit (en nanosecondes) : 2 secondes. */
    private static final long DUREE_MAX = 2_000_000_000L;
    /** Temperatures de depart et de fin du recuit. */
    private static final double T_DEBUT = 1.0;
    private static final double T_FIN = 0.05;
    /** Poids des envies dans l'energie (a regler : 0, 0.05, 0.1, 0.2). */
    private static final double ALPHA = 0.1;

    /**
     * Point d'entree, a appeler depuis l'option 2 du menu.
     *
     * @param personnes liste des personnes (preferences completes)
     * @param deteste   deteste[i][j] vaut true si les personnes d'indices i et j
     *                  (indices dans la liste) ne s'aiment pas
     * @return la meilleure affectation trouvee (jamais pire que la naive)
     * @throws PersonneSansPreferenceException si une preference manque
     */
    public static Solution resoudre(List<Personne> personnes, boolean[][] deteste)
            throws PersonneSansPreferenceException {
        return resoudre(personnes, deteste, T_DEBUT, ALPHA, DUREE_MAX, new Random());
    }

    /** Meme chose avec des reglages choisis : sert aux tests (voir ReglageParametres). */
    public static Solution resoudre(List<Personne> personnes, boolean[][] deteste,
            double tDebut, double alpha, long dureeMax, Random alea)
            throws PersonneSansPreferenceException {
        Etat etat = new Etat(personnes, deteste);

        // ETAPE 1 : la solution naive est la premiere "meilleure solution"
        etat.initialiser(naif(personnes, ordreInitial(etat.n)));

        if (etat.cout == 0) {
            return new Solution(etat.chambre.clone()); // impossible de faire mieux
        }
        if (etat.n <= SEUIL_EXACT) {
            return new Solution(exhaustif(etat));      // ETAPE 4
        }
        etat.initialiser(meilleurDepart(personnes, etat, alea)); // ETAPE 5
        return new Solution(recuit(etat, alea, tDebut, alpha, dureeMax)); // ETAPE 6
    }

    // ------------------------------------------------------------------
    // ETAPE 1 : algorithme naif en O(n^2) au lieu de O(n^3)
    // ------------------------------------------------------------------

    /** Chaque personne, dans l'ordre donne, prend sa chambre libre preferee. */
    private static int[] naif(List<Personne> personnes, int[] ordre) {
        int n = ordre.length;
        int[] chambre = new int[n];
        // prise[c] repond en O(1) a "la chambre c est-elle prise ?"
        // (l'ancienne methode estDansTab parcourait tout le tableau : O(n))
        boolean[] prise = new boolean[n + 1];
        for (int p : ordre) {
            for (int c : personnes.get(p).getPreferences()) {
                if (!prise[c]) {
                    chambre[p] = c;
                    prise[c] = true;
                    break;
                }
            }
        }
        return chambre;
    }

    /** Ordre 0, 1, 2, ..., n-1 (celui de l'algorithme naif d'origine). */
    private static int[] ordreInitial(int n) {
        int[] ordre = new int[n];
        for (int i = 0; i < n; i++) ordre[i] = i;
        return ordre;
    }

    /** Melange de Fisher-Yates : tous les ordres sont equiprobables. */
    private static void melanger(int[] t, Random alea) {
        for (int i = t.length - 1; i > 0; i--) {
            int j = alea.nextInt(i + 1);
            int tmp = t[i];
            t[i] = t[j];
            t[j] = tmp;
        }
    }

    // ------------------------------------------------------------------
    // ETAPES 2 et 3 : etat d'une affectation, mis a jour incrementalement
    // ------------------------------------------------------------------

    private static final class Etat {
        final int n;
        final int[][] rang;    // rang[p][c] : position de la chambre c (0 = preferee)
        final int[][] voisins; // voisins[p] : personnes que p n'aime pas
        final int[] chambre;   // chambre[p] : chambre actuelle de p
        final int[] envies;    // envies[p] : nb de voisins dont p prefere la chambre
        final int[] jaloux;    // les "cout" premieres cases : les personnes jalouses
        final int[] position;  // position[p] : case de p dans jaloux, ou -1
        int cout;              // nombre de personnes jalouses
        double totalRacines;   // somme des racines des envies, sert a departager
        final double[] racine; // racine[e] = sqrt(e), calculee une seule fois

        Etat(List<Personne> personnes, boolean[][] deteste)
                throws PersonneSansPreferenceException {
            n = personnes.size();
            if (deteste.length != n) {
                throw new IllegalArgumentException("Matrice de taille incorrecte");
            }
            rang = new int[n][n + 1];
            voisins = new int[n][];
            chambre = new int[n];
            envies = new int[n];
            jaloux = new int[n];
            position = new int[n];
            racine = new double[n + 1];
            for (int e = 0; e <= n; e++) racine[e] = Math.sqrt(e);

            // ETAPE 2a : rang de chaque chambre, pour comparer deux chambres en O(1)
            for (int p = 0; p < n; p++) {
                Personne personne = personnes.get(p);
                if (!personne.estComplete()) throw new PersonneSansPreferenceException();
                int[] prefs = personne.getPreferences();
                if (prefs.length != n) throw new PersonneSansPreferenceException();
                boolean[] vue = new boolean[n + 1];
                for (int i = 0; i < n; i++) {
                    int c = prefs[i];
                    if (c < 0 || c > n-1 || vue[c]) {
                        throw new IllegalArgumentException("Preferences invalides");
                    }
                    vue[c] = true;
                    rang[p][c] = i;
                }
            }
            // ETAPE 2b : listes de voisins (plus besoin de parcourir la matrice)
            for (int p = 0; p < n; p++) {
                int degre = 0;
                for (int q = 0; q < n; q++) {
                    if (q != p && (deteste[p][q] || deteste[q][p])) degre++;
                }
                voisins[p] = new int[degre];
                int k = 0;
                for (int q = 0; q < n; q++) {
                    if (q != p && (deteste[p][q] || deteste[q][p])) voisins[p][k++] = q;
                }
            }
        }

        /** Charge une affectation et calcule tout depuis zero : O(n + aretes). */
        void initialiser(int[] affectation) {
            System.arraycopy(affectation, 0, chambre, 0, n);
            cout = 0;
            totalRacines = 0;
            for (int p = 0; p < n; p++) {
                envies[p] = 0;
                position[p] = -1;
            }
            for (int p = 0; p < n; p++) recalculer(p);
        }

        /** Vrai si p prefere la chambre c a la sienne. */
        boolean prefere(int p, int c) {
            return rang[p][c] < rang[p][chambre[p]];
        }

        /** Change le compteur d'envies de p et tient a jour le cout. */
        private void fixerEnvies(int p, int valeur) {
            totalRacines += racine[valeur] - racine[envies[p]];
            envies[p] = valeur;
            if (valeur > 0 && position[p] < 0) {          // p devient jalouse
                position[p] = cout;
                jaloux[cout++] = p;
            } else if (valeur == 0 && position[p] >= 0) { // p n'est plus jalouse
                int dernier = jaloux[--cout];             // retrait en O(1)
                jaloux[position[p]] = dernier;
                position[dernier] = position[p];
                position[p] = -1;
            }
        }

        /** Recompte les envies d'une personne : O(degre de p). */
        private void recalculer(int p) {
            int total = 0;
            for (int v : voisins[p]) {
                if (prefere(p, chambre[v])) total++;
            }
            fixerEnvies(p, total);
        }

        /** Une personne detestee par x passe de la chambre "avant" a "apres". */
        private void voisinDeplace(int x, int avant, int apres) {
            int e = envies[x];
            if (prefere(x, avant)) e--;
            if (prefere(x, apres)) e++;
            fixerEnvies(x, e);
        }

        /**
         * ETAPE 3 : echange les chambres de a et b (a different de b).
         * Seuls a, b et leurs voisins peuvent changer d'etat : O(deg(a)+deg(b))
         * au lieu de recalculer tout le cout. Refaire le meme echange annule.
         */
        void echanger(int a, int b) {
            int ca = chambre[a];
            int cb = chambre[b];
            // les voisins (autres que a et b) gardent leur chambre
            for (int x : voisins[a]) if (x != b) voisinDeplace(x, ca, cb);
            for (int x : voisins[b]) if (x != a) voisinDeplace(x, cb, ca);
            chambre[a] = cb;
            chambre[b] = ca;
            // a et b ont change de chambre : on recompte leurs envies
            recalculer(a);
            recalculer(b);
        }
    }

    // ------------------------------------------------------------------
    // ETAPE 4 : petits groupes, toutes les permutations (algorithme de Heap)
    // ------------------------------------------------------------------

    /** Chaque permutation s'obtient de la precedente par UN seul echange. */
    private static int[] exhaustif(Etat etat) {
        int[] meilleure = etat.chambre.clone();
        int meilleurCout = etat.cout;
        int[] compteur = new int[etat.n];
        int i = 1;
        while (i < etat.n && meilleurCout > 0) {
            if (compteur[i] < i) {
                etat.echanger(i % 2 == 0 ? 0 : compteur[i], i);
                if (etat.cout < meilleurCout) {
                    meilleurCout = etat.cout;
                    meilleure = etat.chambre.clone();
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
    // ETAPE 5 : 30 solutions de depart, on garde la meilleure
    // ------------------------------------------------------------------

    /**
     * La 1re solution est la naive, les autres sont des naives dont l'ordre des
     * personnes est tire au hasard. Le resultat n'est donc jamais pire que la naive.
     */
    private static int[] meilleurDepart(List<Personne> personnes, Etat etat, Random alea) {
        int[] ordre = ordreInitial(etat.n);
        int[] meilleure = null;
        int meilleurCout = Integer.MAX_VALUE;
        for (int i = 0; i < NB_DEPARTS; i++) {
            if (i > 0) melanger(ordre, alea);
            int[] solution = naif(personnes, ordre);
            etat.initialiser(solution);          // calcule le cout
            if (etat.cout < meilleurCout) {
                meilleurCout = etat.cout;
                meilleure = solution;
            }
        }
        return meilleure;
    }

    // ------------------------------------------------------------------
    // ETAPE 6 : un seul long recuit simule
    // ------------------------------------------------------------------

    /** Part de l'affectation chargee dans etat et cherche pendant dureeMax. */
    private static int[] recuit(Etat etat, Random alea, double tDebut, double alpha, long dureeMax) {
        int n = etat.n;
        int[] meilleure = etat.chambre.clone();
        int meilleurCout = etat.cout;
        double temperature = tDebut;
        long debut = System.nanoTime();

        for (long it = 0; meilleurCout > 0; it++) {
            // la temperature suit le temps ecoule (horloge lue 1 fois sur 128)
            if ((it & 127) == 0) {
                double avancement = (double) (System.nanoTime() - debut) / dureeMax;
                if (avancement >= 1) break;
                temperature = tDebut * Math.pow(T_FIN / tDebut, avancement);
            }

            int p = choisirPersonne(etat, alea);
            int q = alea.nextInt(n - 1);
            if (q >= p) q++; // q est different de p

            double avant = energie(etat, alpha);
            etat.echanger(p, q);
            double delta = energie(etat, alpha) - avant;

            // On garde l'echange s'il n'est pas pire. S'il est pire, on le
            // garde parfois (probabilite exp(-delta/T)) pour sortir d'un
            // minimum local. Sinon on l'annule.
            if (delta > 0 && alea.nextDouble() >= Math.exp(-delta / temperature)) {
                etat.echanger(p, q);
            }

            // memoriser la meilleure affectation rencontree
            if (etat.cout < meilleurCout) {
                meilleurCout = etat.cout;
                meilleure = etat.chambre.clone();
            }
        }
        return meilleure;
    }

    /**
     * Le cout d'abord ; les envies aident a departager. Avec la racine, passer de
     * 1 envie a 0 compte beaucoup (1.0), passer de 16 a 15 presque pas (0.13).
     */
    private static double energie(Etat etat, double alpha) {
        return etat.cout + alpha * etat.totalRacines;
    }

    /**
     * Choix cible : une personne jalouse, ou l'une de celles qu'elle envie.
     * 1 fois sur 10, une personne quelconque (pour continuer a explorer).
     */
    private static int choisirPersonne(Etat etat, Random alea) {
        if (etat.cout == 0 || alea.nextInt(10) == 0) {
            return alea.nextInt(etat.n);
        }
        int x = etat.jaloux[alea.nextInt(etat.cout)];
        if (alea.nextBoolean()) return x;
        // tirage uniforme parmi les voisins envies, en un seul parcours
        int choisi = x;
        int vus = 0;
        for (int v : etat.voisins[x]) {
            if (etat.prefere(x, etat.chambre[v]) && alea.nextInt(++vus) == 0) {
                choisi = v;
            }
        }
        return choisi;
    }
}