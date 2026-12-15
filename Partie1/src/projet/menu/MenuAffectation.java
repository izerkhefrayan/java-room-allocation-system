package projet.menu;

import java.util.Scanner;

import projet.exceptions.PersonneInconnueException;
import projet.modele.Groupe;
import projet.modele.Solution;
import projet.util.SaisieUtil;

public class MenuAffectation extends Menu {

    private final Groupe groupe;
    private final Solution solution;

    public MenuAffectation(Scanner sc, Groupe groupe, Solution solution) {
        super(sc);
        this.groupe = groupe;
        this.solution = solution;
        System.out.println("\nPremiere solution naive :");
        System.out.println(solution.afficher(groupe));
    }

    @Override
    protected void afficherOptions() {
        System.out.println("\n========================================");
        System.out.println("          MENU D'AFFECTATION");
        System.out.println("========================================");
        System.out.println("1 - Echanger les chambres de deux personnes");
        System.out.println("2 - Afficher le nombre de personnes jalouses");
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
                echangerChambres();
                System.out.println(solution.afficher(groupe));
                return false;
            case 2:
                try {
                    System.out.println("Nombre de personnes jalouses : " + solution.calculerCout(groupe));
                } catch (IllegalArgumentException e) {
                    System.out.println("Erreur : " + e.getMessage());
                }
                System.out.println(solution.afficher(groupe));
                return false;
            case 3:
                System.out.println("Fin du programme.");
                return true;
            default:
                System.out.println("Choix invalide.");
                return false;
        }
    }

    private void echangerChambres() {
        try {
            System.out.print("Nom de la premiere personne : ");
            int i = groupe.getIndiceAPartirDeNomPersonne(SaisieUtil.lirePremierMot(getScanner()));
            System.out.print("Nom de la deuxieme personne : ");
            int j = groupe.getIndiceAPartirDeNomPersonne(SaisieUtil.lirePremierMot(getScanner()));
            solution.echangerChambres(i, j);
        } catch (PersonneInconnueException e) {
            System.out.println(e.getMessage());
        }
    }
}