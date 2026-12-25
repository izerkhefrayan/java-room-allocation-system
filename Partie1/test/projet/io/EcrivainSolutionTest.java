package projet.io;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import projet.exceptions.*;
import projet.modele.Groupe;
import projet.modele.Solution;

/** Mode fichier : sauvegarde de la solution. */
class EcrivainSolutionTest {

    @TempDir
    Path dossier;

    private final Solution solution = new Solution(new int[] {0, 1, 2, 3});

    private static Groupe groupe() throws ProjetException {
        return new LecteurFichier("test/fichiers/valides/sujet.txt").lire();
    }

    @Test
    void formatDuFichierSauvegarde() throws ProjetException, IOException {
        Path sortie = dossier.resolve("s.txt");
        new EcrivainSolution(sortie.toString()).ecrire(groupe(), solution, false);

        List<String> attendu = new java.util.ArrayList<>(
                Files.readAllLines(Path.of("test/fichiers/valides/sujet.txt")));
        attendu.addAll(List.of("affectation(A,c1).", "affectation(B,c2).",
                "affectation(C,c3).", "affectation(D,c4)."));
        assertEquals(attendu, Files.readAllLines(sortie));
    }

    @Test
    void refuseDEcraserSansAutorisation() throws IOException {
        Path sortie = Files.writeString(dossier.resolve("s.txt"), "ancien");
        assertThrows(FichierDejaExistantException.class,
                () -> new EcrivainSolution(sortie.toString()).ecrire(groupe(), solution, false));
        assertEquals("ancien", Files.readString(sortie));
    }

    @Test
    void ecraseSiAutorise() throws ProjetException, IOException {
        Path sortie = Files.writeString(dossier.resolve("s.txt"), "ancien");
        new EcrivainSolution(sortie.toString()).ecrire(groupe(), solution, true);
        assertTrue(Files.readString(sortie).startsWith("personne(A)."));
    }

    @Test
    void creeLesDossiersManquants() throws ProjetException {
        Path sortie = dossier.resolve("a/b/s.txt");
        new EcrivainSolution(sortie.toString()).ecrire(groupe(), solution, false);
        assertTrue(Files.isRegularFile(sortie));
    }

    @Test
    void cheminQuiEstUnDossier() {
        assertThrows(FichierException.class,
                () -> new EcrivainSolution(dossier.toString()).ecrire(groupe(), solution, false));
    }
}
