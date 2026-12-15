package projet.menu;


import projet.algo.Solver;
import projet.exceptions.PersonneSansPreferenceException;
import projet.modele.Groupe;
import projet.modele.Solution;
import projet.ui.Saisie;

public class MenuModeFichier extends Menu{

    private final static int NOMBREOPTION = 4;
    private Saisie saisie;
    private Solution solutionActuelle;
    private final String cheminFichier;
    private Groupe groupe;

    public MenuModeFichier(Saisie saisie, Groupe groupe, String cheminFichier)throws PersonneSansPreferenceException{
        super(saisie);
        this.groupe=groupe;
        this.cheminFichier=cheminFichier;
        solutionActuelle=Solver.SolutionNaive(groupe.getPersonnes());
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
        case 1:
            afficherAffectationEtCout();
            return false;
        case 2:
            resolutionAutomatique();
            return false;
        case 3:
            sauvegarder();
            return false;
        case 4:
            System.out.println("Au revoir !");
            return true;
        default:
            throw new IllegalStateException("Choix inattendu : " + choix);
    }
}

    /** Option 1 : affiche l'affectation actuelle et son cout. */
    private void afficherAffectationEtCout() {
        System.out.print(solutionActuelle.afficher(groupe));
        System.out.println("Cout de cette affectation (nombre de personnes jalouses) : "
                + solutionActuelle.calculerCout(groupe));
    }

    public void resolutionAutomatique(){
        System.out.println("methode non code");
    }

    public void sauvegarder(){
        System.out.println("methode non code");
    }
    
    public boolean estMemeFichier(String nomFichier){
        if(nomFichier.equals(cheminFichier)){
            return false;
        }
        return true;
    }

}
