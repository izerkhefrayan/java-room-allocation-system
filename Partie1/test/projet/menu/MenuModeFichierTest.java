package projet.menu;

import static org.junit.jupiter.api.Assertions.*;
import static projet.outils.Console.simuler;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import projet.exceptions.ProjetException;
import projet.io.LecteurFichier;
import projet.modele.Groupe;

/** Mode fichier : les quatre options du menu. */
class MenuModeFichierTest {

    private static final String SOURCE = "test/fichiers/valides/sujet.txt";

    @TempDir
    Path dossier;

    private static String jouer(String... lignes) throws ProjetException {
        Groupe g = new LecteurFichier(SOURCE).lire();
        return simuler(s -> {
            try {
                new MenuModeFichier(s, g, SOURCE).lancer();
            } catch (ProjetException e) {
                fail(e);
            }
        }, lignes);
    }

    @Test
    void affichageAffectationEtCout() throws ProjetException {
        String sortie = jouer("1", "4");
        assertTrue(sortie.contains("A:c1\nB:c3\nC:c2\nD:c4"), sortie);
        assertTrue(sortie.contains("Cout de cette affectation"), sortie);
    }

    @Test
    void resolutionAutomatiqueTrouveLOptimum() throws ProjetException {
        // B n'aime personne : au mieux il est seul jaloux, ou personne ne l'est
        String sortie = jouer("2", "4");
        assertTrue(sortie.matches("(?s).*jalouses\\) : [01]\\b.*"), sortie);
    }

    @Test
    void choixInvalides() throws ProjetException {
        String sortie = jouer("7", "-1", "abc", "1.5", "4");
        assertTrue(sortie.contains("Votre choix doit etre"), sortie);
        assertTrue(sortie.contains("Saisie invalide"), sortie);
        assertTrue(sortie.contains("Au revoir"), sortie);
    }

    @Test
    void sauvegarde() throws ProjetException {
        Path f = dossier.resolve("s.txt");
        String sortie = jouer("3", f.toString(), "4");
        assertTrue(Files.isRegularFile(f), sortie);
    }

    @Test
    void sauvegardeEcrasementAccepte() throws ProjetException, IOException {
        Path f = Files.writeString(dossier.resolve("s.txt"), "ancien");
        jouer("3", f.toString(), "o", "4");
        assertTrue(Files.readString(f).contains("affectation("));
    }

    @Test
    void sauvegardeEcrasementRefuse() throws ProjetException, IOException {
        Path f = Files.writeString(dossier.resolve("s.txt"), "ancien");
        String sortie = jouer("3", f.toString(), "n", "4");
        assertEquals("ancien", Files.readString(f));
        assertTrue(sortie.contains("Sauvegarde annulee"), sortie);
    }

    @Test
    void refuseDEcraserLeFichierDuGroupe() throws ProjetException, IOException {
        String avant = Files.readString(Path.of(SOURCE));
        String sortie = jouer("3", "./" + SOURCE, "4");
        assertEquals(avant, Files.readString(Path.of(SOURCE)));
        assertTrue(sortie.contains("choisissez un autre nom"), sortie);
    }

    @Test
    void nomDeFichierVideOuImpossible() throws ProjetException {
        String sortie = jouer("3", "", "3", "a\0b", "3", dossier.toString(), "4");
        assertTrue(sortie.contains("rien saisi"), sortie);
        assertTrue(sortie.contains("n'est pas valide"), sortie);
        assertTrue(sortie.contains("Impossible d'ecrire"), sortie);
    }
}
