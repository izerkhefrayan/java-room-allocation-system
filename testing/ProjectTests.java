import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;



/**
 * Tests du projet sans bibliothèque supplémentaire.
 * Depuis la racine du dépôt, compiler avec :
 *   javac -d testing/classes Partie1/src/*.java testing/ProjectTests.java
 * Puis lancer les tests avec :
 *   java -cp testing/classes ProjectTests
 */

public class ProjectTests {
    private static int passed;

    // Lance tous les tests dans l'ordre et affiche le nombre de vérifications réussies.
    public static void main(String[] args) {
        testPersonneStartsWithoutPreferences();
        testPersonneReadsACompletePreferenceOrder();
        testSolverUsesFirstAvailablePreference();
        testSolverHandlesSinglePerson();
        testSolutionCanSwapRooms();
        testSolutionCountsJealousPeople();
        testSolutionToStringListsAssignments();
        testGraphRelationAcceptsInitializedPeople();
        testAppCompletesAFullSession();
        System.out.println("Passed " + passed + " project tests.");
    }






    ////////        .TESTS UNITAIRES.       ///////







    // Vérifie qu'une nouvelle personne n'a pas encore de préférences et conserve son nom.
    private static void testPersonneStartsWithoutPreferences() {
        Personne person = new Personne(NomPersonne.A, 3);
        assertArrayEquals(new int[] {-1, -1, -1}, person.getPreference(),
                "new person's preferences should be unfilled");
        assertEquals(NomPersonne.A, person.getNom(), "person name");
    }

    // Vérifie que les préférences sont enregistrées dans l'ordre de saisie.
    private static void testPersonneReadsACompletePreferenceOrder() {
        Personne person = new Personne(NomPersonne.B, 3);
        person.remplirePreference(scanner("3 1 2"));
        assertArrayEquals(new int[] {3, 1, 2}, person.getPreference(),
                "preference input should preserve the entered order");
    }

    // Vérifie que le solveur attribue à chacun sa première préférence encore disponible.
    private static void testSolverUsesFirstAvailablePreference() {
        List<Personne> people = peopleWithPreferences(
                new int[] {1, 2, 3}, new int[] {1, 3, 2}, new int[] {2, 1, 3});
        Solution solution = Solver.SolutionNaive(people);
        assertArrayEquals(new int[] {1, 3, 2}, assignedRooms(solution, people.size()),
                "solver should assign each person their first still-available preference");
    }

    // Vérifie que l'attribution fonctionne aussi avec une seule personne et une seule chambre.
    private static void testSolverHandlesSinglePerson() {
        List<Personne> people = peopleWithPreferences(new int[] {1});
        assertArrayEquals(new int[] {1}, assignedRooms(Solver.SolutionNaive(people), 1),
                "single person should receive their only room");
    }

    // Vérifie que l'échange entre deux personnes permute leurs chambres attribuées.
    private static void testSolutionCanSwapRooms() {
        Solution solution = new Solution(new int[] {2, 1, 3});
        solution.echangerChambres(0, 2);
        assertArrayEquals(new int[] {3, 1, 2}, assignedRooms(solution, 3),
                "swap should exchange the selected assignments");
    }

    // Vérifie le calcul des personnes jalouses pour deux attributions différentes.
    private static void testSolutionCountsJealousPeople() {
        List<Personne> people = peopleWithPreferences(
                new int[] {1, 2}, new int[] {1, 2});
        assertEquals(1, new Solution(new int[] {1, 2}).nombrePersonnesJalouses(people),
                "only the second person should be jealous in this assignment");
        List<Personne> distinctFirstChoices = peopleWithPreferences(
                new int[] {1, 2}, new int[] {2, 1});
        assertEquals(0, new Solution(new int[] {1, 2})
                        .nombrePersonnesJalouses(distinctFirstChoices),
                "no person should be jealous when each gets their first choice");
    }

    // Vérifie que le texte de la solution indique la chambre de chaque personne.
    private static void testSolutionToStringListsAssignments() {
        String result = new Solution(new int[] {2, 1}).toString();
        assertTrue(result.contains("Attribution de la chambre 2 a la personne A"),
                "solution text should include person A's room");
        assertTrue(result.contains("Attribution de la chambre 1 a la personne B"),
                "solution text should include person B's room");
    }

    // Vérifie que des relations valides entre des personnes initialisées peuvent être ajoutées.
    private static void testGraphRelationAcceptsInitializedPeople() {
        GraphRelation graph = new GraphRelation(2);
        graph.ajouterRelation("A", "B");
        graph.ajouterRelation("B", "A");
        assertPass("graph should accept valid symmetric relation insertions");
    }


    




    ////////        .TESTS D'INTEGRATION.          ///////








    // Simule une session complète de l'application dans la console.
    private static void testAppCompletesAFullSession() {
        // Sauvegarde les entrées et sorties standard pour les restaurer après le test.
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;

        // Capture les messages affichés par l'application afin de pouvoir les vérifier.
        ByteArrayOutputStream captured = new ByteArrayOutputStream();

        // Le scénario crée deux personnes, saisit leurs préférences, termine la saisie,
        // puis choisit l'option de fin dans le menu d'affectation.
        String input = "2\n1\nA\n1 2\n1\nB\n2 1\n3\n3\n";
        try {
            // Remplace le clavier par les réponses prédéfinies du scénario.
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));

            // Redirige temporairement les affichages de l'application vers le tampon.
            System.setOut(new PrintStream(captured, true));

            // Démarre le vrai programme comme si l'utilisateur venait de le lancer.
            App.main(new String[0]);
        } finally {
            // Restaure toujours les entrées et sorties, même si le programme rencontre une erreur.
            System.setIn(originalIn);
            System.setOut(originalOut);
        }

        // Convertit les messages capturés en texte pour rechercher les résultats attendus.
        String output = new String(captured.toByteArray(), StandardCharsets.UTF_8);

        // Confirme que l'application affiche les deux chambres de l'affectation initiale.
        assertTrue(output.contains("A:1") && output.contains("B:2"),
                "app should display the initial assignment");

        // Confirme que le choix de fin ferme bien la session de l'application.
        assertTrue(output.contains("Fin du programme."),
                "app should exit from the assignment menu");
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

    // Compare deux valeurs et indique les valeurs attendue et obtenue en cas d'échec.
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
