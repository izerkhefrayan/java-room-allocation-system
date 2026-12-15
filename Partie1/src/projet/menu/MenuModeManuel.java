package projet.menu;

import java.util.Scanner;

import projet.algo.Solver;
import projet.exceptions.ChambresNonRempliesException;
import projet.exceptions.PersonneInconnueException;
import projet.exceptions.PersonneSansPreferenceException;
import projet.modele.Groupe;
import projet.modele.Solution;

public class MenuModeManuel extends Menu {

    private final Groupe groupe;

    public MenuModeManuel(Scanner sc, Groupe groupe) {
        super(sc);
        this.groupe = groupe;
    }

    @Override
    protected void afficherOptions() {
        System.out.println("\n========================================");
        System.out.println("            MENU PRINCIPAL");
        System.out.println("========================================");
        System.out.println("1 - Ajouter les preferences d'une personne");
        System.out.println("2 - Ajouter une relation entre deux personnes");
        System.out.println("3 - Terminer la saisie et calculer une solution");
    }

    @Override
    protected int getNombreOption() {
        return 3;
    }

    @Override
    protected boolean executer(int choix) {
        switch (choix) {
            case 1:
                try {
                    groupe.remplirPreferences(getScanner());
                } catch (PersonneInconnueException | ChambresNonRempliesException e) {
                    System.out.println(e.getMessage());
                }
                return false;
            case 2:
                groupe.saisirRelations(getScanner());
                return false;
            case 3:
                return lancerAffectation();
            default:
                System.out.println("Choix invalide.");
                return false;
        }
    }

    /** @return true si le menu d'affectation a ete lance (et termine), false si la saisie n'est pas prete */
    private boolean lancerAffectation() {
        if (!groupe.verifierPreferences() || !groupe.chambreEstInitialisee()) {
            return false; // on reste dans le menu principal
        }
        try {
            Solution solution = Solver.SolutionNaive(groupe.getPersonnes());
            new MenuAffectation(getScanner(), groupe, solution).lancer();
            return true;
        } catch (PersonneSansPreferenceException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }
}