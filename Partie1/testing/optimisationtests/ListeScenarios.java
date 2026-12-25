package optimisationtests;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import projet.modele.Personne;
import projet.modele.Solution;

/** Les scenarios de test, toujours les memes. */
public class ListeScenarios {

    public static final List<Scenario> TOUS = List.of(
        //               n   densite popularite graine
        /*Scenario.generer(100, 0.30, 1, 1),    // cas de base
        Scenario.generer(26,  0.30, 1, 1),    // petit groupe
        Scenario.generer(50,  0.30, 1, 1),    // groupe moyen
        Scenario.generer(200, 0.30, 1, 1),    // grand groupe
        Scenario.generer(100, 0.05, 1, 1),    // peu d'ennemis
        Scenario.generer(100, 0.70, 1, 1),    // beaucoup d'ennemis
        Scenario.generer(100, 0.30, 0, 1),    // gouts au hasard
        Scenario.generer(100, 0.30, 10, 1),   // gouts presque identiques
        Scenario.generer(500, 0.30, 10, 1),   // gouts presque identiques
        Scenario.generer(500, 0.70, 10, 1),   // gouts presque identiques
        Scenario.generer(500, 0.30, 0, 1),    // gouts presque identiques
        Scenario.generer(500, 0.15, 1, 1),
        Scenario.generer(1000, 0.30, 10, 1),   // gouts presque identiques
        Scenario.generer(1000, 0.70, 10, 1),   // gouts presque identiques
        Scenario.generer(1000, 0.30, 0, 1),    // gouts presque identiques
        Scenario.generer(1000, 0.15, 1, 1),
        Scenario.genererCoutZero(100,  0.30, 0, 1),   // naif : 19
        Scenario.genererCoutZero(100,  0.30, 1, 1),   // naif : 72*/
        Scenario.genererCoutZero(400,  0.30, 1, 1)   // naif : 169
    );
}