package projet.menu;

import java.util.Scanner;

import projet.modele.Groupe;
import projet.modele.Solution;
import projet.exceptions.*;
import projet.algo.Solver;


public class MenueModeManuel extends Menu {
    private  Groupe groupe;
    private Solution solutionActuelle;

    public MenueModeManuel(Scanner sc){
        super(sc);

    }

    protected void afficherOptions(){
        System.out.println("\n========================================");
        System.out.println("            MENU PRINCIPAL");
        System.out.println("========================================");
        System.out.println("1 - Ajouter les preferences d'une personne");
        System.out.println("2 - Ajouter une relation entre deux personnes");
        System.out.println("3 - Fin");
        System.out.print("Votre choix : ");
    }

    public boolean executer(int choix){
        switch (choix) {
                case 1:
                    try{
                        groupe.remplirPreferences(getScanner());
                    }catch(PersonneInconnueException e){
                        System.out.println(e.getMessage());
                    }catch(ChambresNonRempliesException e){
                        System.out.println(e.getMessage());
                    }
                    return true ;
                case 2:
                    groupe.saisirRelations(getScanner());
                    return true ;;
                case 3:
                    if (groupe.verifierPreferences() && groupe.chambreEstInitialisee()) {
                    try{
                        Solution solution= Solver.SolutionNaive(groupe.getPersonnes());
                        lancerMenuAffectation(getScanner(), solution);
                        sc.close();                
                    }catch(PersonneSansPreferenceException e){
                        System.out.println(e.getMessage());
                    }

                    }
                    return false ;
                default:
                    System.out.println("Choix invalide. Veuillez reessayer.");
            }
    }
    
}
