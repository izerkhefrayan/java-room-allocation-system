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
import projet.algo.SolverPrincipalOptimiser;

/**
 * Menu du mode fichier : afficher l'affectation, chercher une meilleure solution,
 * sauvegarder ou quitter. Au debut la solution est la naive.
 */
public class MenuModeFichier extends Menu{

    private final static int NOMBREOPTION = 4;
    /** la meilleure solution trouvee pour l'instant */
    private Solution solutionActuelle;
    /** le fichier du groupe, pour ne pas l'ecraser en sauvegardant */
    private final String cheminFichier;
    private Groupe groupe;

    /**
     * Prepare le menu avec la solution naive comme point de depart.
     *
     * @param saisie        pour lire ce que tape l'utilisateur
     * @param groupe        le groupe lu dans le fichier
     * @param cheminFichier le chemin de ce fichier
     * @throws PersonneSansPreferenceException si une personne n'a pas toutes ses preferences
     */
    public MenuModeFichier(Saisie saisie, Groupe groupe, String cheminFichier)throws PersonneSansPreferenceException{
        super(saisie);
        this.groupe=groupe;
        this.cheminFichier=cheminFichier;
        solutionActuelle=Solver.solutionNaive(groupe.getPersonnes());
    }

    @Override
    public void afficherOptions() {
        System.out.println("\n===== MENU =====");
        System.out.println("1) Afficher l'affectation actuelle");
        System.out.println("2) Resolution automatique");
        System.out.println("3) Sauvegarder la solution actuelle");
        System.out.println("4) Fin");
    }

    @Override
    public int getNombreOption(){
        return NOMBREOPTION;
    }

    @Override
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

    /**
     * Option 2 : lance notre algorithme. On garde la nouvelle solution seulement si elle
     * est meilleure, comme ca relancer l'option ne peut pas faire perdre une bonne solution.
     */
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
     * Option 3 : enregistre la solution actuelle dans un fichier. On refuse le fichier du
     * groupe, et si le fichier existe deja on demande avant de l'ecraser.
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
     * Regarde si l'utilisateur a donne le fichier du groupe. On compare les chemins
     * absolus, sinon "a.txt" et "./a.txt" auraient l'air differents.
     *
     * @param nomFichier le nom tape par l'utilisateur
     * @return true si c'est le fichier du groupe
     * @throws InvalidPathException si le nom contient des caracteres interdits
     */
    private boolean estMemeFichier(String nomFichier) throws InvalidPathException {
        return Paths.get(nomFichier).toAbsolutePath().normalize()
                .equals(Paths.get(cheminFichier).toAbsolutePath().normalize());
    }

    

}