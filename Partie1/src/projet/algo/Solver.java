package projet.algo;

import java.util.List;

import projet.exceptions.PersonneSansPreferenceException;
import projet.modele.Personne;
import projet.modele.Solution;

/**
 * C'est une classe utilitaire permettant de representer les algorithmes d'attribution de chambre .
 * Classe utilitaire regroupant l'algorithme naif d'attribution de chambres.
 * Convention : personnes et chambres numerotees de 0 a n-1.
 */
public class Solver {

    /**
     * Algorithme naif optimise en O(n^2) (au lieu de O(n^3)).
     * Parcourt les personnes dans l'ordre 0..n-1 et attribue a chacune sa
     * premiere chambre preferee encore disponible.
     *
     * @param personnes liste des personnes voulant une chambre
     * @return la solution obtenue
     * @throws PersonneSansPreferenceException si une personne n'a pas saisi toutes ses preferences
     */
    public static Solution SolutionNaive(List<Personne> personnes)
            throws PersonneSansPreferenceException {
        return new Solution(naif(personnes, ordreInitial(personnes.size())));
    }

    /**
     * Variante reutilisable de l'algorithme naif dans un ordre quelconque.
     *
     * @param personnes liste des personnes
     * @param ordre     permutation des indices de 0 a n-1
     * @return tableau chambre[p] pour chaque personne p
     * @throws PersonneSansPreferenceException si une personne n'a pas saisi toutes ses preferences
     */
    public static int[] naif(List<Personne> personnes, int[] ordre)
            throws PersonneSansPreferenceException {
        int n = ordre.length;
        int[] chambre = new int[n];
        boolean[] prise = new boolean[n]; // prise[c] == true si la chambre c est deja attribuee

        for (int p : ordre) {
            if (!personnes.get(p).estComplete()) {
                throw new PersonneSansPreferenceException();
            }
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

    /** Retourne l'ordre naturel 0, 1, ..., n-1. */
    public static int[] ordreInitial(int n) {
        int[] ordre = new int[n];
        for (int i = 0; i < n; i++) ordre[i] = i;
        return ordre;
    }
}