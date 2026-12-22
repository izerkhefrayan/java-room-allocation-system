package optimisationtests;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import projet.modele.Personne;
import projet.modele.Solution;

/** Un scenario de test : les personnes (avec leurs preferences) et qui deteste qui. */
public class Scenario {

    private final List<Personne> personnes;
    /** deteste[i][j] = true si les personnes i et j se detestent (matrice symetrique). */
    private final boolean[][] deteste;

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

    public List<Personne> getPersonnes() {
        return personnes;
    }

    public boolean[][] getDeteste() {
        return deteste;
    }
}