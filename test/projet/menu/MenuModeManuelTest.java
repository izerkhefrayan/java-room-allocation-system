package projet.menu;

import static org.junit.jupiter.api.Assertions.*;
import static projet.outils.Console.simuler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import projet.exceptions.ProjetException;
import projet.modele.Groupe;

/**
 * Mode manuel. Chaque chaine est une ligne tapee au clavier. Les scenarios
 * se terminent par "3" (fin de la saisie) puis "3" (fin de l'affectation).
 */
class MenuModeManuelTest {

    private Groupe groupe;

    @BeforeEach
    void creerGroupe() throws ProjetException {
        groupe = new Groupe(3);
        groupe.remplirNomsParDefaut();
    }

    private String jouer(String... lignes) {
        return simuler(s -> new MenuModeManuel(s, groupe).lancer(), lignes);
    }

    private int[] prefs(int i) {
        return groupe.getPersonne(i).getPreferences();
    }

    @Test
    void scenarioComplet() {
        String sortie = jouer(
                "1", "A", "B",
                "2", "A 1 2 3",
                "2", "B 1 3 2",
                "2", "C 3 2 1",
                "3",
                "2",               // cout
                "1", "A", "B",     // echange
                "3");
        assertTrue(groupe.estJaloux(0, 1));
        assertTrue(sortie.contains("A:1\nB:3\nC:2"), sortie);   // solution naive
        assertTrue(sortie.contains("Nombre de personnes jalouses : 1"), sortie);
        assertTrue(sortie.contains("A:3\nB:1\nC:2"), sortie);   // apres echange
    }

    @Test
    void plusieursEspacesAcceptes() {
        jouer("2", "  A    3   1 2  ", "2", "B 1 2 3", "2", "C 1 2 3", "3", "3");
        assertArrayEquals(new int[] {2, 0, 1}, prefs(0));
    }

    @Test
    void preferencesErroneesRefusees() {
        String sortie = jouer(
                "2", "Z 1 2 3",     // personne inconnue
                "2", "A 1 2",       // trop court
                "2", "A 1 2 3 1",   // trop long
                "2", "A 1 1 3",     // doublon
                "2", "A 1 2 9",     // chambre inconnue
                "3",                // refuse : il manque des preferences
                "2", "A 1 2 3", "2", "B 1 2 3", "2", "C 1 2 3", "3", "3");
        assertTrue(sortie.contains("inconnue"), sortie);
        assertTrue(sortie.contains("insuffisant"), sortie);
        assertTrue(sortie.contains("depasse"), sortie);
        assertTrue(sortie.contains("plusieurs fois"), sortie);
        assertTrue(sortie.contains("la chambre 9 n'existe pas"), sortie);
        assertTrue(sortie.contains("A (absentes)"), sortie);
    }

    @Test
    void relationsErroneesRefusees() {
        String sortie = jouer(
                "1", "A", "Z",
                "1", "A", "A",
                "1", "A", "B",
                "1", "B", "A",
                "2", "A 1 2 3", "2", "B 1 2 3", "2", "C 1 2 3", "3", "3");
        assertTrue(sortie.contains("inconnue"), sortie);
        assertTrue(sortie.contains("elle meme"), sortie);
        assertTrue(sortie.contains("existe deja"), sortie);
    }

    @Test
    void choixDeMenuInvalides() {
        String sortie = jouer(
                "7", "0", "abc", "1.5", "",
                "2", "A 1 2 3", "2", "B 1 2 3", "2", "C 1 2 3", "3", "3");
        assertTrue(sortie.contains("Votre choix doit etre"), sortie);
        assertTrue(sortie.contains("Saisie invalide"), sortie);
    }

    @Test
    void echangeAvecPersonneInconnue() {
        String sortie = jouer(
                "2", "A 1 2 3", "2", "B 1 2 3", "2", "C 1 2 3", "3",
                "1", "A", "Z",
                "3");
        assertTrue(sortie.contains("inconnue"), sortie);
        assertTrue(sortie.contains("Fin du programme"), sortie);
    }

    // ---- nouvelle fonctionnalite : ressaisie des preferences ----

    @Test
    void ressaisieAccepteeRemplaceLAncienne() {
        String sortie = jouer(
                "2", "A 1 2 3",
                "2", "A 3 2 1", "o",     // la ligne deja tapee est appliquee
                "2", "B 1 2 3", "2", "C 1 2 3", "3", "3");
        assertTrue(sortie.contains("Les remplacer ?"), sortie);
        assertFalse(sortie.contains("Saisie invalide"), sortie);
        assertArrayEquals(new int[] {2, 1, 0}, prefs(0));
    }

    @Test
    void ressaisieRefuseeGardeLAncienne() {
        String sortie = jouer(
                "2", "A 1 2 3",
                "2", "A 3 2 1", "n",
                "2", "B 1 2 3", "2", "C 1 2 3", "3", "3");
        assertTrue(sortie.contains("Preferences inchangees"), sortie);
        assertArrayEquals(new int[] {0, 1, 2}, prefs(0));
    }

    @Test
    void reponseAutreQueOuiOuNonRedemandee() {
        String sortie = jouer(
                "2", "A 1 2 3",
                "2", "A 3 2 1", "peutetre", "n",
                "2", "B 1 2 3", "2", "C 1 2 3", "3", "3");
        assertTrue(sortie.contains("Repondez par o ou n"), sortie);
    }

    @Test
    void ressaisieInvalideGardeLAncienne() {
        String sortie = jouer(
                "2", "A 1 2 3",
                "2", "A 3 3 1", "o",     // chambre 3 en double : refuse
                "2", "B 1 2 3", "2", "C 1 2 3", "3", "3");
        assertTrue(sortie.contains("plusieurs fois"), sortie);
        assertArrayEquals(new int[] {0, 1, 2}, prefs(0));
    }

    @Test
    void remplacerANeModifiePasB() {
        jouer("2", "A 1 2 3",
              "2", "B 2 1 3",
              "2", "A 3 2 1", "o",
              "2", "C 1 2 3", "3", "3");
        assertArrayEquals(new int[] {2, 1, 0}, prefs(0));
        assertArrayEquals(new int[] {1, 0, 2}, prefs(1));
    }

    @Test
    void choixInvalideDansLeMenuDAffectation() {
        String sortie = jouer(
                "2", "A 1 2 3", "2", "B 1 2 3", "2", "C 1 2 3", "3",
                "7", "abc", "3");
        assertTrue(sortie.contains("Votre choix doit etre"), sortie);
        assertTrue(sortie.contains("Saisie invalide"), sortie);
        assertTrue(sortie.contains("Fin du programme"), sortie);
    }
}
