package projet;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.Test;

/** Lancement du programme avec ou sans fichier en argument. */
class AppTest {

    private static String lancer(String clavier, String... args) {
        InputStream entree = System.in;
        PrintStream sortie = System.out;
        ByteArrayOutputStream tampon = new ByteArrayOutputStream();
        System.setIn(new ByteArrayInputStream(clavier.getBytes()));
        System.setOut(new PrintStream(tampon, true));
        try {
            App.main(args);
        } finally {
            System.setIn(entree);
            System.setOut(sortie);
        }
        return tampon.toString();
    }

    @Test
    void fichierErroneArreteLeProgrammeAvecLaLigne() {
        String sortie = lancer("", "test/fichiers/erreurs/point_manquant.txt");
        assertTrue(sortie.contains("Erreur"), sortie);
        assertTrue(sortie.contains("ligne 2"), sortie);
        assertFalse(sortie.contains("MENU"), sortie);
    }

    @Test
    void fichierValideOuvreLeMenuAQuatreOptions() {
        String sortie = lancer("4\n", "test/fichiers/valides/simple.txt");
        assertTrue(sortie.contains("4) Fin"), sortie);
    }

    @Test
    void sansArgumentLanceLeModeManuel() {
        String sortie = lancer("1\n3\n2\nA 1\n3\n3\n");
        assertTrue(sortie.contains("MENU PRINCIPAL"), sortie);
        assertTrue(sortie.contains("A:1"), sortie);
    }
}
