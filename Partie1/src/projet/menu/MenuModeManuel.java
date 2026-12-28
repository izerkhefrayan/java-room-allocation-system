package projet.menu;

import java.util.List;


import projet.algo.Solver;
import projet.exceptions.PersonneException;
import projet.exceptions.PersonnePreferanceDejaDonneeException;
import projet.exceptions.PersonneSansPreferenceException;
import projet.exceptions.ProjetException;
import projet.exceptions.RelationInvalideException;
import projet.modele.Groupe;
import projet.modele.Solution;
import projet.ui.Saisie;

/**
 * Menu du mode manuel (sans fichier) : l'utilisateur tape les relations et les
 * preferences, puis on passe au menu d'affectation.
 */
public class MenuModeManuel extends Menu {

    private final Groupe groupe;

    /**
     * @param saisie pour lire ce que tape l'utilisateur
     * @param groupe le groupe a remplir, les personnes et les chambres ont deja leurs noms
     */
    public MenuModeManuel(Saisie saisie, Groupe groupe) {
        super(saisie);
        this.groupe = groupe;
    }

    @Override
    protected void afficherOptions() {
        System.out.println("\n========================================");
        System.out.println("            MENU PRINCIPAL");
        System.out.println("========================================");
        System.out.println("1 - Ajouter une relation entre deux personnes");
        System.out.println("2 - Ajouter les preferences d'une personne");
        System.out.println("3 - Fin");
    }

    @Override
    protected int getNombreOption() {
        return 3;
    }

    @Override
    protected boolean executer(int choix) {
        switch (choix) {
            case 1:
                try{
                    getSaisie().saisirRelations(groupe); 
                } catch (PersonneException e) {
                    System.out.println(e.getMessage());
                } catch( RelationInvalideException e){
                    System.out.println(e.getMessage());
                }
                return false;
            case 2:
                try {
                    try {
                        getSaisie().saisirPreferences(groupe);
                    } catch (PersonnePreferanceDejaDonneeException e) {
                        if (!getSaisie().lireOuiNon(e.getMessage() + " Les remplacer ?")) {
                            System.out.println("Preferences inchangees.");
                            return false;
                        }
                        groupe.remplirPreferences(e.getNom(), e.getChambres());   // on ecrase
                    }
                    System.out.println("Preferences ajoutees avec succes");
                } catch (ProjetException e) {
                    System.out.println(e.getMessage());
                }
                return false;
            case 3:
                return lancerAffectation();
            default:
                System.out.println("Choix invalide.");
                return false;
        }
    }

    /**
     * Option 3 : si tout le monde a ses preferences, on calcule la solution naive et on
     * ouvre le menu d'affectation. Sinon on affiche les noms de ceux a qui il en manque.
     *
     * @return true si le menu d'affectation a ete fait, false si il manque des choses
     */
    private boolean lancerAffectation() {
        List<String> PersonneAvecProblemes=groupe.verifierPreferences();
        if (!PersonneAvecProblemes.isEmpty()){
            System.out.println("toutes les preferances n'ont pas étaient remplies");
            System.out.println("il manque les preferances de : "+String.join(",", PersonneAvecProblemes)+ ".");
            return false;
        }
        if(!groupe.chambreEstInitialisee()) {
            System.out.println("toutes les chambres n'ont pas étaient initialisées");
            return false;
        }
        try {
            Solution solution = Solver.solutionNaive(groupe.getPersonnes());
            new MenuAffectation(getSaisie(), groupe, solution).lancer();
            return true;
        } catch (PersonneSansPreferenceException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }
}