package projet.modele;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import projet.exceptions.ProjetException;
import projet.io.LecteurFichier;

/** Calcul du cout, avec les deux exemples du sujet (partie 1). */
class SolutionTest {

    private static Groupe groupe() throws ProjetException {
        return new LecteurFichier("test/fichiers/valides/sujet.txt").lire();
    }

    @Test
    void premiereAffectationDuSujet() throws ProjetException {
        assertEquals(1, new Solution(new int[] {0, 1, 2, 3}).calculerCout(groupe()));
    }

    @Test
    void deuxiemeAffectationDuSujet() throws ProjetException {
        assertEquals(2, new Solution(new int[] {1, 0, 2, 3}).calculerCout(groupe()));
    }

    @Test
    void echange() {
        Solution s = new Solution(new int[] {0, 1, 2});
        s.echangerChambres(0, 2);
        assertEquals(2, s.getChambreAttribuee(0));
        assertEquals(0, s.getChambreAttribuee(2));
    }
}
