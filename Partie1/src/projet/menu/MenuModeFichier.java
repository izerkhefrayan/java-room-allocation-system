package projet.menu;


import java.nio.file.InvalidPathException;
import java.nio.file.Paths;

import projet.algo.Solver;
import projet.exceptions.FichierDejaExistantException;
import projet.exceptions.PersonneSansPreferenceException;
import projet.exceptions.ProjetException;
import projet.io.EcrivainSolution;
import projet.modele.Groupe;
import projet.modele.Solution;
import projet.ui.Saisie;
import java.nio.file.Files;
import java.nio.file.Path;
import projet.algo.SolverPrincipalOptimiser;

public class MenuModeFichier extends Menu{

    private final static int NOMBREOPTION = 4;
    private Saisie saisie;
    private Solution solutionActuelle;
    private final String cheminFichier;
    private Groupe groupe;
    private static final String DOSSIER_SAUVEGARDES = "sauvegardes";

    public MenuModeFichier(Saisie saisie, Groupe groupe, String cheminFichier)throws PersonneSansPreferenceException{
        super(saisie);
        this.groupe=groupe;
        this.cheminFichier=cheminFichier;
        solutionActuelle=Solver.solutionNaive(groupe.getPersonnes());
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
        System.out.println("Recherche en cours...");
        try {
            Solution nouvelle = SolverPrincipalOptimiser.resoudre(
                    groupe.getPersonnes(), groupe.getMatriceRelations());
            if (nouvelle.calculerCout(groupe) < solutionActuelle.calculerCout(groupe)) {
                solutionActuelle = nouvelle;
            }
            afficherAffectationEtCout();
        } catch (PersonneSansPreferenceException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    /**
     * Option 3 : demande un nom de fichier (different de celui du groupe) et y
     * enregistre la solution actuelle. Si le fichier existe deja, demande
     * confirmation avant de le remplacer.
     */
    private void sauvegarder() {
        try {
            String nom = getSaisie().lireNomFichier("Nom du fichier de sauvegarde : ");
            if (estMemeFichier(nom)) {
                System.out.println("Ce fichier est celui qui decrit le groupe : "
                        + "choisissez un autre nom pour la sauvegarde.");
                return;
            }

            EcrivainSolution ecrivain = new EcrivainSolution(nom);
            try {
                ecrivain.ecrire(groupe, solutionActuelle, false);
            } catch (FichierDejaExistantException e) {
                if (!getSaisie().lireOuiNon(e.getMessage() + " L'ecraser ?")) {
                    System.out.println("Sauvegarde annulee.");
                    return;
                }
                ecrivain.ecrire(groupe, solutionActuelle, true);
            }
            System.out.println("Solution sauvegardee dans " + nom);
        } catch (ProjetException e) {
            System.out.println("Erreur : " + e.getMessage());
        } catch (InvalidPathException e) {
            System.out.println("Le nom de fichier " + e.getInput() + " n'est pas valide.");
        }
    }
    
    /**
     * Verifie si le nom donne designe le fichier qui decrit le groupe.
     * Les deux chemins sont ramenes a leur forme absolue avant comparaison,
     * @param nomFichier le nom saisi par l'utilisateur
     * @return true si c'est le fichier source, false sinon
     */
    private boolean estMemeFichier(String nomFichier) throws InvalidPathException {
        return Paths.get(nomFichier).toAbsolutePath().normalize()
                .equals(Paths.get(cheminFichier).toAbsolutePath().normalize());
    }

    

}
