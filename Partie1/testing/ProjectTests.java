import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import projet.App;
import projet.algo.Solver;
import projet.exceptions.ChambreIllegalException;
import projet.exceptions.PersonneInconnueException;
import projet.exceptions.PersonneSansPreferenceException;
import projet.exceptions.PreferencesInvalidesException;
import projet.exceptions.RelationInvalideException;
import projet.modele.GraphRelation;
import projet.modele.NomPersonne;
import projet.modele.Personne;
import projet.modele.Solution;
import projet.util.SaisieUtil;

/**
 * Tests du projet sans bibliothèque supplémentaire.
 * Depuis la racine du dépôt, compiler les sources puis lancer :
 *   mkdir -p /tmp/project-tests
 *   javac -d /tmp/project-tests $(find Partie1/src -name '*.java') Partie1/testing/ProjectTests.java
 *   java -cp /tmp/project-tests ProjectTests
 */
public class ProjectTests {
    private static int passed;

    // Lance tous les tests dans l'ordre et affiche le nombre de vérifications réussies.
    public static void main(String[] args) throws Exception {
        testNomPersonneValideLesNomsDuGroupe();
        testPersonneCommenceSansPreferences();
        testPersonneLitUnOrdreDePreferenceComplet();
        testPersonneRefuseLesPreferencesInvalides();
        testSaisieUtilRelitUneEntreeInvalide();
        testSolverUtiliseLaPremierePreferenceDisponible();
        testSolverRefuseLesPreferencesIncompletes();
        testSolutionPeutEchangerLesChambres();
        testSolutionCalculeLeCoutDesRelations();
        testSolutionToStringListeLesAttributions();
        testGraphRelationAjouteUneRelationSymetrique();
        testExceptionsExposentLeursMessagesEtIndices();
        testAppCompleteUneSessionEntiere();
        System.out.println("Passed " + passed + " project tests.");
    }

    ////////        .TESTS UNITAIRES.       ///////

    // Vérifie que les noms sont normalisés et limités aux personnes du groupe.
    private static void testNomPersonneValideLesNomsDuGroupe() throws Exception {
        assertEquals(NomPersonne.A, NomPersonne.personneValide(" a ", 3), "name should be trimmed and normalized");
        assertEquals(NomPersonne.C, NomPersonne.personneValide("C", 3), "last name in group should be accepted");
        boolean rejected = false;
        try {
            NomPersonne.personneValide("D", 3);
        } catch (PersonneInconnueException expected) {
            rejected = true;
        }
        assertTrue(rejected, "name outside group should be rejected");
    }

    // Vérifie qu'une nouvelle personne n'a pas encore de préférences et conserve son nom.
    private static void testPersonneCommenceSansPreferences() {
        Personne person = new Personne(NomPersonne.A, 3);
        assertArrayEquals(new int[] {-1, -1, -1}, person.getPreference(),
                "new person's preferences should be unfilled");
        assertEquals(NomPersonne.A, person.getNom(), "person name");
        assertTrue(!person.estComplete(), "new person's preferences should be incomplete");
    }

    // Vérifie que les préférences sont enregistrées dans l'ordre de saisie.
    private static void testPersonneLitUnOrdreDePreferenceComplet() throws Exception {
        Personne person = new Personne(NomPersonne.B, 3);
        person.remplirePreference(scanner("3\n1\n2\n"), 0);
        assertArrayEquals(new int[] {3, 1, 2}, person.getPreference(),
                "preference input should preserve the entered order");
        assertTrue(person.estComplete(), "complete preference order should be marked complete");
    }

    // Vérifie que les chambres hors limites et les doublons sont refusés.
    private static void testPersonneRefuseLesPreferencesInvalides() throws Exception {
        Personne duplicate = new Personne(NomPersonne.A, 3);
        boolean duplicateRejected = false;
        try {
            duplicate.remplirePreference(scanner("2\n2\n"), 0);
        } catch (ChambreIllegalException expected) {
            duplicateRejected = true;
            assertEquals(1, expected.getIndiceArret(), "duplicate should report its preference index");
        }
        assertTrue(duplicateRejected, "duplicate room should be rejected");

        Personne outOfRange = new Personne(NomPersonne.A, 3);
        boolean rangeRejected = false;
        try {
            outOfRange.remplirePreference(scanner("4\n"), 0);
        } catch (ChambreIllegalException expected) {
            rangeRejected = true;
            assertEquals(0, expected.getIndiceArret(), "invalid room should report its preference index");
        }
        assertTrue(rangeRejected, "room outside group size should be rejected");
    }

    // Vérifie que la saisie numérique recommence après une entrée non entière.
    private static void testSaisieUtilRelitUneEntreeInvalide() {
        assertEquals(42, SaisieUtil.lireEntier(scanner("not-a-number\n42\n")),
                "integer reader should retry invalid input");
        assertEquals("Alice", SaisieUtil.lirePremierMot(scanner("  \n Alice Martin \n")),
                "word reader should skip blank lines and return the first word");
    }

    // Vérifie que le solveur attribue à chacun sa première préférence encore disponible.
    private static void testSolverUtiliseLaPremierePreferenceDisponible() throws Exception {
        List<Personne> people = peopleWithPreferences(
                new int[] {1, 2, 3}, new int[] {1, 3, 2}, new int[] {2, 1, 3});
        Solution solution = Solver.SolutionNaive(people);
        assertArrayEquals(new int[] {1, 3, 2}, assignedRooms(solution, people.size()),
                "solver should assign each person their first still-available preference");
    }

    // Vérifie que le solveur signale une personne dont les préférences ne sont pas complètes.
    private static void testSolverRefuseLesPreferencesIncompletes() {
        List<Personne> people = peopleWithPreferences(new int[] {1, -1}, new int[] {1, 2});
        boolean rejected = false;
        try {
            Solver.SolutionNaive(people);
        } catch (PersonneSansPreferenceException expected) {
            rejected = true;
        }
        assertTrue(rejected, "solver should reject incomplete preferences");
    }

    // Vérifie que l'échange entre deux personnes permute leurs chambres attribuées.
    private static void testSolutionPeutEchangerLesChambres() {
        Solution solution = new Solution(new int[] {2, 1, 3});
        solution.echangerChambres(0, 2);
        assertArrayEquals(new int[] {3, 1, 2}, assignedRooms(solution, 3),
                "swap should exchange the selected assignments");
    }

    // Vérifie le calcul du coût quand une chambre préférée est attribuée à une personne jalousée.
    private static void testSolutionCalculeLeCoutDesRelations() throws Exception {
        List<Personne> people = peopleWithPreferences(new int[] {1, 2}, new int[] {1, 2});
        GraphRelation graph = new GraphRelation(people, 2);
        graph.ajouterRelation("A", "B");
        assertEquals(1, new Solution(new int[] {1, 2}).calculerCout(graph),
                "only the second person should incur a cost in this assignment");

        List<Personne> distinctFirstChoices = peopleWithPreferences(
                new int[] {1, 2}, new int[] {2, 1});
        GraphRelation noRelations = new GraphRelation(distinctFirstChoices, 2);
        assertEquals(0, new Solution(new int[] {1, 2}).calculerCout(noRelations),
                "preferred assignments should have zero cost");
    }

    // Vérifie que le texte de la solution indique la chambre de chaque personne.
    private static void testSolutionToStringListeLesAttributions() {
        String result = new Solution(new int[] {2, 1}).toString();
        assertTrue(result.contains("Attribution de la chambre 2 a la personne A"),
                "solution text should include person A's room");
        assertTrue(result.contains("Attribution de la chambre 1 a la personne B"),
                "solution text should include person B's room");
    }

    // Vérifie que le graphe conserve les relations dans les deux sens et refuse les relations invalides.
    private static void testGraphRelationAjouteUneRelationSymetrique() throws Exception {
        GraphRelation graph = new GraphRelation(3);
        graph.ajouterRelation("A", "C");
        assertTrue(graph.estJaloux(0, 2), "relation should exist from A to C");
        assertTrue(graph.estJaloux(2, 0), "relation should be symmetric");
        assertTrue(!graph.estJaloux(0, 1), "unrelated pair should remain unconnected");
        graph.ajouterRelation("A", "C");
        assertEquals(1, graph.getVoisins(0).size(), "duplicate relation should not duplicate a neighbor");

        boolean unknownRejected = false;
        try {
            graph.ajouterRelation("A", "D");
        } catch (PersonneInconnueException expected) {
            unknownRejected = true;
        }
        assertTrue(unknownRejected, "relation to a person outside the group should be rejected");

        boolean selfRelationRejected = false;
        try {
            graph.ajouterRelation("B", "B");
        } catch (RelationInvalideException expected) {
            selfRelationRejected = true;
        }
        assertTrue(selfRelationRejected, "self relation should be rejected");
    }

    // Vérifie les constructeurs et accesseurs des exceptions du projet.
    private static void testExceptionsExposentLeursMessagesEtIndices() {
        assertEquals(2, new ChambreIllegalException("bad", 2).getIndiceArret(), "illegal room index accessor");
        assertTrue(new PersonneInconnueException("Q").getMessage().contains("Q"),
                "unknown person message should include the name");
        assertTrue(new PersonneSansPreferenceException("A").getMessage().contains("A"),
                "missing preference message should include the name");
        assertEquals("la preference saisie est invalide", new PreferencesInvalidesException().getMessage(),
                "default invalid preference message");
        assertEquals("La relation est invalide ", new RelationInvalideException().getMessage(),
                "default invalid relation message");
    }

    ////////        .TESTS D'INTEGRATION.          ///////

    // Simule une session complète de l'application dans la console.
    private static void testAppCompleteUneSessionEntiere() throws Exception {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        String input = "2\n1\nA\n1\n2\n1\nB\n2\n1\n3\n3\n";
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(captured, true, "UTF-8"));
            App.main(new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }

        String output = new String(captured.toByteArray(), StandardCharsets.UTF_8);
        assertTrue(output.contains("Structures initialisees pour 2 personnes."),
                "app should initialize the requested group");
        assertTrue(output.contains("Attribution de la chambre 1 a la personne A"),
                "app should display the initial assignment");
        assertTrue(output.contains("Fin du programme."), "app should exit from the assignment menu");
    }

    ////////        .HELPER METHODS.        ///////

    // Crée des personnes avec les listes de préférences fournies pour les tests.
    private static List<Personne> peopleWithPreferences(int[]... preferences) {
        List<Personne> people = new ArrayList<>();
        for (int i = 0; i < preferences.length; i++) {
            Personne person = new Personne(NomPersonne.values()[i], preferences.length);
            System.arraycopy(preferences[i], 0, person.getPreference(), 0, preferences[i].length);
            people.add(person);
        }
        return people;
    }

    // Récupère les chambres attribuées dans un tableau pour faciliter la comparaison.
    private static int[] assignedRooms(Solution solution, int count) {
        int[] rooms = new int[count];
        for (int i = 0; i < count; i++) rooms[i] = solution.getChambreAttribuee(i);
        return rooms;
    }

    // Crée un scanner qui lit les données de test depuis une chaîne de caractères.
    private static Scanner scanner(String input) {
        return new Scanner(input);
    }

    // Compare deux tableaux d'entiers et signale les valeurs attendues et obtenues en cas d'écart.
    private static void assertArrayEquals(int[] expected, int[] actual, String message) {
        if (!Arrays.equals(expected, actual)) {
            throw new AssertionError(message + ": expected " + Arrays.toString(expected)
                    + " but got " + Arrays.toString(actual));
        }
        assertPass(message);
    }

    // Compare deux valeurs et indique les valeurs attendue et obtenue en cas d'écart.
    private static void assertEquals(Object expected, Object actual, String message) {
        if (!expected.equals(actual)) {
            throw new AssertionError(message + ": expected " + expected + " but got " + actual);
        }
        assertPass(message);
    }

    // Fait échouer le test si la condition demandée est fausse.
    private static void assertTrue(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        assertPass(message);
    }

    // Incrémente le compteur après la réussite d'une vérification.
    private static void assertPass(String message) {
        passed++;
    }
}
