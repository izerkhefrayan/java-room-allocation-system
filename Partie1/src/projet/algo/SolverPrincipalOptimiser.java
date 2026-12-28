package projet.algo;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import projet.exceptions.PersonneSansPreferenceException;
import projet.modele.Personne;
import projet.modele.Solution;

/**
 * Resolution automatique : minimiser le nombre de personnes jalouses.
 *
 *  ETAPE 1 : naif accelere (reutilise Solver.naif), utilise comme point de depart.
 *  ETAPE 2 : pretraitement (rang de chaque chambre, listes de voisins).
 *  ETAPE 3 : mise a jour incrementale du cout lors d'un echange.
 *  ETAPE 4 : recherche exhaustive (optimale) pour les petits groupes.
 *  ETAPE 5 : on cree 30 solutions de depart et on garde la meilleure.
 *  ETAPE 6 : un seul long recuit simule (T_DEBUT = 0.3 -> T_FIN = 0.05).
 *  ETAPE 7 : descente locale amelioree (ciblage jaloux, energie, don't-look bits).
 *
 * Convention : personnes et chambres numerotees de 0 a n-1.
 */
public class SolverPrincipalOptimiser {

    /** Jusqu'a cette taille, on teste toutes les affectations (10! = 3 628 800). */
    private static final int SEUIL_EXACT = 10;
    /** Nombre de solutions de depart creees avant le recuit. */
    private static final int NB_DEPARTS = 30;
    /** Budget de temps total (en nanosecondes) : 5 secondes. */
    private static final long DUREE_MAX = 5_000_000_000L;
    /** Marge reservee a la descente finale (en nanosecondes) : 50 ms. */
    private static final long MARGE_DESCENTE = 50_000_000L;
    /** Temperatures de depart et de fin du recuit. */
    private static final double T_DEBUT = 0.3;
    private static final double T_FIN = 0.05;
    /** Poids des envies dans l'energie (penalite concave). */
    private static final double ALPHA = 0.1;

    /**
     * Point d'entree principal.
     *
     * @param personnes liste des personnes (preferences completes)
     * @param deteste   deteste[i][j] vaut true si i et j ne s'aiment pas
     * @return la meilleure affectation trouvee (jamais pire que la naive)
     * @throws PersonneSansPreferenceException si une preference manque
     * @throws IllegalArgumentException si la matrice n'a pas la bonne taille ou si des preferences
     *         sont invalides
     */
    public static Solution resoudre(List<Personne> personnes, boolean[][] deteste)
            throws PersonneSansPreferenceException {
        Etat etat = new Etat(personnes, deteste);
        int[] ordre = Solver.ordreInitial(etat.n);

        // ETAPE 1 : la solution naive est la premiere "meilleure solution"
        etat.initialiser(Solver.naif(personnes, ordre));

        if (etat.cout == 0) {
            return new Solution(etat.chambre.clone());
        }
        if (etat.n <= SEUIL_EXACT) {
            return new Solution(exhaustif(etat));
        }

        Random alea = new Random();
        long fin = System.nanoTime() + DUREE_MAX;
        long finRecuit = fin - MARGE_DESCENTE;

        // ETAPE 5 : multi-departs (on garde le meilleur sur 30)
        etat.initialiser(meilleurDepart(personnes, etat, ordre, alea));

        // ETAPE 6 : un seul long recuit simule
        int[] meilleure = recuit(etat, alea, finRecuit);
        etat.initialiser(meilleure);

        // ETAPE 7 : descente amelioree sur la meilleure solution du recuit
        if (etat.cout > 0) {
            meilleure = descenteAmelioree(etat, fin);
        }
        return new Solution(meilleure);
    }

    /**
     * Melange de Fisher-Yates : tous les ordres sont equiprobables.
     *
     * @param t    le tableau a melanger, il est modifie
     * @param alea generateur aleatoire
     */
    private static void melanger(int[] t, Random alea) {
        for (int i = t.length - 1; i > 0; i--) {
            int j = alea.nextInt(i + 1);
            int tmp = t[i];
            t[i] = t[j];
            t[j] = tmp;
        }
    }

    // ETAPES 2 et 3 : etat d'une affectation, mis a jour incrementalement
    /**
     * Une affectation avec tout ce qu'il faut pour connaitre son cout tout de suite.
     * Quand on echange deux chambres on corrige juste ce qui change, on ne recompte pas tout.
     */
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
        final double[] racine; // racine[e] = sqrt(e), calculee une seule fois (0..n)

        /**
         * Fait le pretraitement (rangs et voisins). Il faut ensuite appeler initialiser pour
         * charger une affectation.
         *
         * @param personnes liste des personnes
         * @param deteste   la matrice des relations
         * @throws PersonneSansPreferenceException si une preference manque
         */
        Etat(List<Personne> personnes, boolean[][] deteste)
                throws PersonneSansPreferenceException {
            n = personnes.size();
            if (deteste.length != n) {
                throw new IllegalArgumentException("Matrice de taille incorrecte");
            }
            rang = new int[n][n];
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
                boolean[] vue = new boolean[n];
                for (int i = 0; i < n; i++) {
                    int c = prefs[i];
                    if (c < 0 || c >= n || vue[c]) {
                        throw new IllegalArgumentException("Preferences invalides");
                    }
                    vue[c] = true;
                    rang[p][c] = i;
                }
            }
            // ETAPE 2b : listes de voisins en une seule passe
            int[] tmp = new int[n];
            for (int p = 0; p < n; p++) {
                int k = 0;
                for (int q = 0; q < n; q++) {
                    if (q != p && (deteste[p][q] || deteste[q][p])) tmp[k++] = q;
                }
                voisins[p] = Arrays.copyOf(tmp, k);
            }
        }

        /**
         * Charge une affectation et calcule tout depuis zero : O(n + aretes).
         *
         * @param affectation affectation[p] = la chambre de p, elle est recopiee
         */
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

        /**
         * Vrai si p prefere la chambre c a la sienne.
         *
         * @param p la personne
         * @param c la chambre a comparer
         * @return true si p prefere c
         */
        boolean prefere(int p, int c) {
            return rang[p][c] < rang[p][chambre[p]];
        }

        /**
         * Change le compteur d'envies de p et tient a jour le cout.
         *
         * @param p      la personne
         * @param valeur son nouveau nombre d'envies
         */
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

        /**
         * Recompte les envies d'une personne : O(degre de p).
         *
         * @param p la personne
         */
        private void recalculer(int p) {
            int total = 0;
            for (int v : voisins[p]) {
                if (prefere(p, chambre[v])) total++;
            }
            fixerEnvies(p, total);
        }

        /**
         * Une personne detestee par x passe de la chambre "avant" a "apres".
         *
         * @param x     la personne dont on corrige les envies
         * @param avant l'ancienne chambre de l'autre
         * @param apres sa nouvelle chambre
         */
        private void voisinDeplace(int x, int avant, int apres) {
            int e = envies[x];
            if (prefere(x, avant)) e--;
            if (prefere(x, apres)) e++;
            fixerEnvies(x, e);
        }

        /**
         * ETAPE 3 : echange les chambres de a et b (a different de b).
         * Seuls a, b et leurs voisins peuvent changer d'etat : O(deg(a)+deg(b)).
         * Refaire le meme echange annule.
         *
         * @param a une personne
         * @param b une autre personne
         */
        void echanger(int a, int b) {
            int ca = chambre[a];
            int cb = chambre[b];
            for (int x : voisins[a]) if (x != b) voisinDeplace(x, ca, cb);
            for (int x : voisins[b]) if (x != a) voisinDeplace(x, cb, ca);
            chambre[a] = cb;
            chambre[b] = ca;
            recalculer(a);
            recalculer(b);
        }
    }

    // ETAPE 4 : petits groupes, toutes les permutations (algorithme de Heap)
    /**
     * Teste toutes les affectations possibles, donc le resultat est forcement optimal.
     * On passe d'une affectation a la suivante avec un seul echange, et on s'arrete si
     * on tombe sur un cout de 0.
     *
     * @param etat l'etat de depart (la solution naive)
     * @return la meilleure affectation
     */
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

    // ETAPE 5 : 30 solutions de depart (la naive initiale + 29 aleatoires)
    /**
     * Lance le naif avec 29 ordres au hasard et garde le meilleur (la solution naive
     * de base compte aussi).
     *
     * @param personnes liste des personnes
     * @param etat      l'etat qui contient deja la solution naive
     * @param ordre     tableau des indices, il est melange a chaque fois
     * @param alea      generateur aleatoire
     * @return la meilleure affectation des 30
     * @throws PersonneSansPreferenceException si une preference manque
     */
    private static int[] meilleurDepart(List<Personne> personnes, Etat etat,
            int[] ordre, Random alea) throws PersonneSansPreferenceException {
        int[] meilleure = etat.chambre.clone();
        int meilleurCout = etat.cout;
        for (int i = 1; i < NB_DEPARTS; i++) {
            melanger(ordre, alea);
            int[] solution = Solver.naif(personnes, ordre);
            etat.initialiser(solution);
            if (etat.cout < meilleurCout) {
                meilleurCout = etat.cout;
                meilleure = solution;
            }
        }
        return meilleure;
    }

    // ETAPE 6 : un seul long recuit simule
    /**
     * Le recuit simule. On echange deux personnes : si c'est mieux on garde, si c'est moins
     * bien on garde quand meme avec une probabilite exp(-delta / temperature). Ca permet de
     * sortir des minimums locaux. La temperature baisse avec le temps, donc a la fin on
     * n'accepte presque plus les mauvais echanges.
     *
     * @param etat     l'etat de depart
     * @param alea     generateur aleatoire
     * @param echeance moment ou il faut s'arreter (en nanosecondes)
     * @return la meilleure affectation vue pendant tout le recuit
     */
    private static int[] recuit(Etat etat, Random alea, long echeance) {
        int n = etat.n;
        int[] meilleure = etat.chambre.clone();
        int meilleurCout = etat.cout;
        double temperature = T_DEBUT;
        long debut = System.nanoTime();
        long duree = Math.max(1L, echeance - debut);

        for (long it = 0; meilleurCout > 0; it++) {
            if ((it & 127) == 0) {
                double avancement = (double) (System.nanoTime() - debut) / duree;
                if (avancement >= 1) break;
                temperature = T_DEBUT * Math.pow(T_FIN / T_DEBUT, avancement);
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

            if (etat.cout < meilleurCout) {
                meilleurCout = etat.cout;
                meilleure = etat.chambre.clone();
            }
        }
        return meilleure;
    }

    // ETAPE 7 : descente amelioree (ciblage jaloux, energie, don't-look bits)
    /**
     * On finit en gardant que les echanges qui ameliorent. Chaque personne jalouse essaye de
     * prendre la chambre d'un voisin qu'elle envie. Si rien ne marche pour elle on ne la
     * reteste pas (actif = false), sauf si ca bouge autour d'elle.
     *
     * @param etat     l'etat de depart
     * @param echeance moment ou il faut s'arreter (en nanosecondes)
     * @return la meilleure affectation trouvee
     */
    private static int[] descenteAmelioree(Etat etat, long echeance) {
        int n = etat.n;
        int[] meilleure = etat.chambre.clone();
        int meilleurCout = etat.cout;

        boolean[] actif = new boolean[n];
        Arrays.fill(actif, true);

        boolean progres = true;
        int tests = 0;

        boucle:
        while (progres && meilleurCout > 0) {
            if (System.nanoTime() > echeance) break;
            progres = false;

            for (int i = 0; i < n; i++) {
                if (!actif[i]) continue;
                if (etat.envies[i] == 0) {
                    actif[i] = false;
                    continue;
                }
                boolean ameliorePourI = false;

                for (int j : etat.voisins[i]) {
                    if ((++tests & 255) == 0 && System.nanoTime() > echeance) {
                        break boucle;
                    }
                    if (!etat.prefere(i, etat.chambre[j])) continue;

                    double energieAvant = energie(etat);
                    etat.echanger(i, j);
                    if (energie(etat) < energieAvant - 1e-9) {
                        progres = true;
                        ameliorePourI = true;

                        actif[i] = true;
                        actif[j] = true;
                        for (int v : etat.voisins[i]) actif[v] = true;
                        for (int v : etat.voisins[j]) actif[v] = true;

                        if (etat.cout < meilleurCout) {
                            meilleurCout = etat.cout;
                            meilleure = etat.chambre.clone();
                            if (meilleurCout == 0) break boucle;
                        }
                        break;
                    } else {
                        etat.echanger(i, j);
                    }
                }
                if (!ameliorePourI) {
                    actif[i] = false;
                }
            }
        }
        return meilleure;
    }

    /**
     * Le cout d'abord ; les envies aident a departager (penalite concave).
     *
     * @param etat l'etat a evaluer
     * @return cout + ALPHA * somme des racines des envies
     */
    private static double energie(Etat etat) {
        return etat.cout + ALPHA * etat.totalRacines;
    }

    /**
     * Une personne jalouse ou qu'elle envie ; 1 fois sur 10, n'importe qui.
     *
     * @param etat l'etat actuel
     * @param alea generateur aleatoire
     * @return l'indice de la personne choisie
     */
    private static int choisirPersonne(Etat etat, Random alea) {
        if (etat.cout == 0 || alea.nextInt(10) == 0) {
            return alea.nextInt(etat.n);
        }
        int x = etat.jaloux[alea.nextInt(etat.cout)];
        if (alea.nextBoolean()) return x;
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