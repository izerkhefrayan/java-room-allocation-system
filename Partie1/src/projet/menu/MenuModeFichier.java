package projet.menu;
import java.util.Scanner;
import projet.modele.Groupe;
import projet.modele.Solution;

public class MenuModeFichier extends Menu{

    private final static int NOMBREOPTION = 4;
    private Groupe groupe;
    private Solution solutionActuelle;

    public MenuModeFichier(Scanner sc, Groupe groupe){
        super(sc);
        this.groupe=groupe;
    }

    public int nombreOption(){
        return 4;
    }

    public void afficherOptions() {
        System.out.println("\n===== MENU =====");
        System.out.println("1) Afficher l'affectation actuelle");
        System.out.println("2) Resolution automatique");
        System.out.println("3) Sauvegarder la solution actuelle");
        System.out.println("4) Fin");
    }

    public int getNombreOption(){
        return NOMBREOPTION;
    }

    public boolean executer(int choix){
        switch(choix){
            case 0:
                afficherAffectation();
                return true;
            case 1: 
                resolutionAutomatique();
                return true;
            case 2:
                sauvegarder();
                return false;
            default:
            System.out.println(" Au revoir !");
            return true;
        }

    }

    public void afficherAffectation (){
        System.out.println(solutionActuelle.afficher(groupe));
        System.out.println("le cout pour cette solution est le suivant: "+ solutionActuelle.calculerCout(groupe));
    }

    public void resolutionAutomatique(){
        System.out.println("methode non code");
    }

    public void sauvegarder(){
        System.out.println("methode non code");
    }
    

}
