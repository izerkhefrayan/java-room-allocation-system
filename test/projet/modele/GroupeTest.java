package projet.modele;

import static org.junit.jupiter.api.Assertions.*;
import static projet.outils.Console.simuler;

import org.junit.jupiter.api.Test;

/** Creation du groupe en mode manuel. */
class GroupeTest {

    @Test
    void nomsParDefaut() {
        Groupe[] g = new Groupe[1];
        simuler(s -> g[0] = s.saisirGroupe(), "26");
        assertEquals("A", g[0].getPersonne(0).getNom());
        assertEquals("Z", g[0].getPersonne(25).getNom());
        assertEquals("26", g[0].getChambre(25).getNom());
    }

    @Test
    void nombreDePersonnesInvalideRedemande() {
        Groupe[] g = new Groupe[1];
        String sortie = simuler(s -> g[0] = s.saisirGroupe(), "0", "-3", "27", "abc", "2");
        assertEquals(2, g[0].getTailleGroupe());
        assertTrue(sortie.contains("Nombre invalide"), sortie);
    }
}
