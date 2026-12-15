package projet;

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
/* 
package projet;

import java.io.IOException;
import java.util.Scanner;

import projet.menu.Menu;
import projet.menu.MenuModeFichier;
import projet.menu.MenuModeManuel;
import projet.modele.Groupe;
import projet.util.SaisieUtil;

public class App {

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            Menu menu;

            if (args.length > 0) {
                // Mode fichier : args[0] est le chemin du fichier
                Groupe groupe;
                try {
                    groupe = chargerGroupeDepuisFichier(args[0]);
                } catch (IOException e) {
                    System.out.println("Impossible de lire le fichier " + args[0] + " : " + e.getMessage());
                    return;
                }
                menu = new MenuModeFichier(sc, groupe);
            } else {
                // Mode manuel : saisie au clavier
                Groupe groupe = creerGroupeManuellement(sc);
                menu = new MenuModeManuel(sc, groupe);
            }

            menu.lancer();
        }
    }

    //Construit le groupe en interrogeant l'utilisateur (mode manuel). 
    private static Groupe creerGroupeManuellement(Scanner sc) {
        System.out.print("Entrer le nombre de personnes presentes dans le groupe : ");
        int n = SaisieUtil.lireEntier(sc);
        while (n < 1) {
            System.out.print("Nombre invalide. Entrez un nombre superieur ou egal a 1 : ");
            n = SaisieUtil.lireEntier(sc);
        }
        Groupe groupe = new Groupe(n);
        groupe.remplirPersonnes(sc);
        groupe.remplirChambres(sc);
        return groupe;
    }

    // Construit le groupe a partir d'un fichier (mode fichier). A coder. 
    private static Groupe chargerGroupeDepuisFichier(String chemin) throws IOException {
        // TODO : lire le fichier, creer le Groupe, remplir personnes, chambres, relations et preferences
        throw new UnsupportedOperationException("lecture de fichier non codee");
    }
}
 */