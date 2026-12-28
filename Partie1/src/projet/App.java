package projet;

import java.util.NoSuchElementException;
import java.util.Scanner;

import projet.exceptions.ProjetException;
import projet.io.LecteurFichier;
import projet.menu.MenuModeFichier;
import projet.menu.MenuModeManuel;
import projet.modele.Groupe;
import projet.ui.Saisie;

public class App {

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            Saisie saisie = new Saisie(sc);
            if (args.length > 0) {
                lancerModeFichier(args[0], saisie);
            } else {
                lancerModeManuel(saisie);
            }
        }catch (NoSuchElementException e) {
            System.out.println("\nSaisie interrompue : fin du programme.");
        }
    }

    private static void lancerModeFichier(String chemin, Saisie saisie) {
        try {
            Groupe groupe = new LecteurFichier(chemin).lire();
            new MenuModeFichier(saisie, groupe, chemin).lancer();
        } catch (ProjetException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private static void lancerModeManuel(Saisie saisie) {
        new MenuModeManuel(saisie, saisie.saisirGroupe()).lancer();
    }
}