package optimisationtests;

import java.util.List;

import projet.algo.*;
import projet.modele.Personne;
import projet.modele.Solution;

/** Teste l'algorithme du sujet sur tous les scenarios de ListeScenarios. */
public class TestPrototype {

    private static final int K = 10_000; // nombre de tentatives d'echange
    private static final long GRAINE = 1;
    public static void main(String[] args) throws Exception {

        System.out.println("scenario |    n | naive | optimise | temps");
        int numero = 1;

        for (Scenario s : ListeScenarios.TOUS) {

            List<Personne> personnes = s.getPersonnes();

            boolean[][] deteste = s.getDeteste();
            Solution solNaive = Solver.SolutionNaive(personnes);

            long debut = System.nanoTime();
            Solution solOptimise = SolverPrincipalOptimiser.resoudre(personnes, deteste);
            long ms = (System.nanoTime() - debut) / 1_000_000;

            System.out.printf("%8d | %3d | %4d | %9d | %d ms%n",
            numero++, personnes.size(),
            s.cout(solNaive),
            s.cout(solOptimise),
            ms);
        }

    }

}