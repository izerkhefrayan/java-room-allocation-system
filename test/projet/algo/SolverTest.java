package projet.algo;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

import projet.exceptions.ProjetException;
import projet.modele.Groupe;
import projet.modele.Solution;

/** Solution naive et resolution automatique, sur des groupes aleatoires reproductibles. */
class SolverTest {

    private static Groupe aleatoire(int n, long graine) throws ProjetException {
        Random alea = new Random(graine);
        Groupe g = new Groupe(n);
        for (int i = 0; i < n; i++) {
            g.remplirPersonnes("p" + i);
            g.remplirChambres("c" + i);
        }
        List<String> chambres = new ArrayList<>();
        for (int i = 0; i < n; i++) chambres.add("c" + i);
        for (int i = 0; i < n; i++) {
            Collections.shuffle(chambres, alea);
            g.remplirPreferences("p" + i, chambres.toArray(new String[0]));
            for (int j = i + 1; j < n; j++) {
                if (alea.nextInt(3) == 0) g.ajouterRelation("p" + i, "p" + j);
            }
        }
        return g;
    }

    private static void verifierPermutation(Solution s, int n) {
        boolean[] prise = new boolean[n];
        for (int p = 0; p < n; p++) {
            int c = s.getChambreAttribuee(p);
            assertFalse(prise[c], "chambre attribuee deux fois");
            prise[c] = true;
        }
    }

    /** Essaie toutes les affectations pour connaitre le vrai cout minimal. */
    private static int minimum(Groupe g, int[] s, int k) {
        if (k == s.length) return new Solution(s).calculerCout(g);
        int min = Integer.MAX_VALUE;
        for (int i = k; i < s.length; i++) {
            int t = s[k]; s[k] = s[i]; s[i] = t;
            min = Math.min(min, minimum(g, s, k + 1));
            t = s[k]; s[k] = s[i]; s[i] = t;
        }
        return min;
    }

    @Test
    void naiveDonneUneChambreAChacun() throws ProjetException {
        verifierPermutation(Solver.solutionNaive(aleatoire(20, 1).getPersonnes()), 20);
    }

    @Test
    void optimalPourLesPetitsGroupes() throws ProjetException {
        for (int graine = 0; graine < 50; graine++) {
            int n = 1 + graine % 7;
            Groupe g = aleatoire(n, graine);
            Solution s = SolverPrincipalOptimiser.resoudre(g.getPersonnes(), g.getMatriceRelations());
            verifierPermutation(s, n);
            assertEquals(minimum(g, Solver.ordreInitial(n), 0), s.calculerCout(g), "graine " + graine);
        }
    }

    @Test
    void grandGroupeJamaisPireQueNaive() throws ProjetException {
        Groupe g = aleatoire(60, 3);
        Solution s = SolverPrincipalOptimiser.resoudre(g.getPersonnes(), g.getMatriceRelations());
        verifierPermutation(s, 60);
        assertTrue(s.calculerCout(g) <= Solver.solutionNaive(g.getPersonnes()).calculerCout(g));
    }
}
