package projet.ui;
import java.util.List;
import java.util.Scanner;

import projet.modele.Groupe;
import projet.modele.Solution;

public class Affichage {

        /**
     * Affiche le résultat de la vérification des préférences.
     *
     * @param problemes liste retournée par Groupe.verifierPreferences() ;
     * vide si toutes les préférences sont complètes
     */
    public void afficherVerificationPreferences(List<String> problemes) {
        if (problemes.isEmpty()) {
            System.out.println("Verification terminee : chaque personne possede une liste complete de preferences.");
        } else {
            System.out.println("Probleme de preferences pour : " + String.join(", ", problemes) + ".");
            System.out.println("Veuillez completer les preferences avant de terminer.");
        }
    }

    public void afficherNomChambre(String nom, String chambre){
        System.out.println(nom+": "+chambre);
    }

    /** Affiche la solution au format A:1 (un couple personne:chambre). */
    public void afficherSolution(Solution solution, Groupe groupe) {
        System.out.println(solution.afficher(groupe));
    }

    public void afficherMenuAffectation(){
        System.out.println("\n========================================");
        System.out.println("          MENU D'AFFECTATION");
        System.out.println("========================================");
        System.out.println("1 - Echanger les chambres de deux personnes");
        System.out.println("2 - Afficher le nombre de personnes jalouses");
        System.out.println("3 - Fin");
    }

    public void afficherMessage(String message){
        System.out.println(message);
    }


}
