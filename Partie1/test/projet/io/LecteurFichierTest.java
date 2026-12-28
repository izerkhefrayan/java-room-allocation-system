package projet.io;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import projet.exceptions.*;
import projet.modele.Groupe;

/** Mode fichier : lecture des fichiers valides et detection des erreurs. */
class LecteurFichierTest {

    private static Groupe lire(String fichier) throws ProjetException {
        return new LecteurFichier("test/fichiers/" + fichier).lire();
    }

    @ParameterizedTest
    @ValueSource(strings = {"simple.txt", "sujet.txt", "sans_relation.txt",
            "une_personne.txt", "lignes_vides_a_la_fin.txt"})
    void fichierValideAccepte(String nom) {
        assertDoesNotThrow(() -> lire("valides/" + nom));
    }

    @Test
    void contenuCorrectementCharge() throws ProjetException {
        Groupe g = lire("valides/simple.txt");
        assertEquals(3, g.getTailleGroupe());
        assertEquals("B", g.getPersonne(1).getNom());
        assertEquals("c2", g.getChambre(1).getNom());
        assertArrayEquals(new int[] {0, 2, 1}, g.getPersonne(1).getPreferences());
        assertTrue(g.estJaloux(0, 1));
        assertTrue(g.estJaloux(1, 0), "la relation doit etre symetrique");
        assertFalse(g.estJaloux(0, 2));
    }

    /** ligne = 0 : l'erreur concerne tout le fichier, aucun numero de ligne attendu. */
    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "point_manquant.txt,                LigneFichierException, 2",
        "parenthese_ouvrante.txt,           LigneFichierException, 2",
        "parenthese_fermante.txt,           LigneFichierException, 2",
        "parentheses_inversees.txt,         LigneFichierException, 2",
        "double_parenthese.txt,             LigneFichierException, 2",
        "texte_apres_parenthese.txt,        LigneFichierException, 2",
        "mot_cle_inconnu.txt,               LigneFichierException, 2",
        "nom_vide.txt,                      LigneFichierException, 2",
        "nom_non_alphanumerique.txt,        LigneFichierException, 2",
        "personne_deux_arguments.txt,       LigneFichierException, 2",
        "chambre_deux_arguments.txt,        LigneFichierException, 5",
        "deteste_un_argument.txt,           LigneFichierException, 7",
        "deteste_trois_arguments.txt,       LigneFichierException, 7",
        "personne_en_double.txt,            PersonneDoublonException, 2",
        "chambre_en_double.txt,             ChambreDoublonException, 5",
        "deteste_personne_inconnue.txt,     PersonneInconnueException, 7",
        "deteste_soi_meme.txt,              RelationInvalideException, 7",
        "deteste_en_double.txt,             RelationInvalideException, 8",
        "deteste_en_double_inverse.txt,     RelationInvalideException, 8",
        "preferences_personne_inconnue.txt, PersonneInconnueException, 9",
        "preferences_chambre_inconnue.txt,  ChambreIllegalException, 9",
        "preferences_chambre_en_double.txt, ChambreIllegalException, 9",
        "preferences_incompletes.txt,       LigneFichierException, 9",
        "preferences_trop_longues.txt,      LigneFichierException, 9",
        "preferences_en_double.txt,         PersonnePreferanceDejaDonneeException, 10",
        "ligne_vide_au_milieu.txt,          LigneFichierException, 4",
        "ordre_personne_apres_chambre.txt,  LigneFichierException, 4",
        "ordre_deteste_apres_preferences.txt, LigneFichierException, 10",
        "chambre_manquante.txt,             NombreChambresSuperieurPersonnesException, 6",
        "chambre_en_trop.txt,               NombreChambresSuperieurPersonnesException, 7",
        "preferences_manquantes.txt,        LigneFichierException, 0",
        "fichier_vide.txt,                  LigneFichierException, 0",
        "chambres_manquantes_fin.txt,       NombreChambresSuperieurPersonnesException, 0"
    })
    void erreurDetectee(String fichier, String type, int ligne) {
        // sans cela, un fichier de test absent pourrait faire reussir le test
        assertTrue(java.nio.file.Files.exists(java.nio.file.Path.of("test/fichiers/erreurs", fichier)));
        ProjetException e = assertThrows(ProjetException.class, () -> lire("erreurs/" + fichier));
        assertEquals(type, e.getClass().getSimpleName(), e.getMessage());
        if (ligne > 0) {
            assertTrue(e.getMessage().matches("(?s).*[Ll]igne " + ligne + "\\b.*"),
                    "numero de ligne " + ligne + " attendu dans : " + e.getMessage());
        }
    }

    /** Erreurs sans numero de ligne : on verifie que le message explique la cause. */
    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "preferences_manquantes.txt,  preferences de C",
        "fichier_vide.txt,            aucune personne",
        "chambres_manquantes_fin.txt, nombre de chambres"
    })
    void messageExpliqueLaCause(String fichier, String extrait) {
        ProjetException e = assertThrows(ProjetException.class, () -> lire("erreurs/" + fichier));
        assertTrue(e.getMessage().contains(extrait), e.getMessage());
    }

    @Test
    void fichierIntrouvable() {
        assertThrows(LigneFichierException.class, () -> lire("n_existe_pas.txt"));
    }
}
