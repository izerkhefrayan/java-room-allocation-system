package projet.menu;

import projet.exceptions.PersonneInconnueException;
import projet.modele.Groupe;
import projet.modele.Solution;
import projet.ui.*;

/**
 * Deuxieme menu du mode manuel : on part de la solution naive et l'utilisateur
 * echange des chambres a la main pour essayer de faire mieux.
 */
public class MenuAffectation extends Menu {

    private final Groupe groupe;
    /** l'affectation actuelle, elle change a chaque echange */
    private final Solution solution;

    /**
     * Prepare le menu et affiche la solution de depart.
     *
     * @param saisie   pour lire ce que tape l'utilisateur
     * @param groupe   le groupe deja complet
     * @param solution la solution de depart
     */
    public MenuAffectation(Saisie saisie, Groupe groupe, Solution solution) {
        super(saisie);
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

    /**
     * Option 1 : demande deux noms et echange leurs chambres. Si un des noms
     * n'existe pas on affiche l'erreur et rien ne change.
     */
    private void echangerChambres() {
        try {
            int i = groupe.getIndiceAPartirDeNomPersonne(getSaisie().lireNomPersonne("Nom de la premiere personne"));
            int j = groupe.getIndiceAPartirDeNomPersonne(getSaisie().lireNomPersonne("Nom de la deuxieme personne"));
            solution.echangerChambres(i, j);
        } catch (PersonneInconnueException e) {
            System.out.println(e.getMessage());
        }
    }
}