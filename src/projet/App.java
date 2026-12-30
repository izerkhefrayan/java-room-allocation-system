package projet;

import java.util.NoSuchElementException;
import java.util.Scanner;

import projet.exceptions.ProjetException;
import projet.io.LecteurFichier;
import projet.menu.MenuModeFichier;
import projet.menu.MenuModeManuel;
import projet.modele.Groupe;
import projet.ui.Saisie;

/**
 * La classe principale, c'est elle qu'on lance.
 *
 * Si on donne un fichier en argument on passe en mode fichier, sinon en mode manuel
 * (on tape tout au clavier).
 */
public class App {

    /**
     * Le Scanner est cree une seule fois ici et il est ferme tout seul a la fin.
     *
     * @param args le chemin du fichier du groupe, ou rien pour le mode manuel
     */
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

    /**
     * Lit le fichier puis lance le menu. Si le fichier a un probleme on affiche l'erreur
     * et le programme s'arrete.
     *
     * @param chemin le chemin du fichier du groupe
     * @param saisie pour lire ce que tape l'utilisateur
     */
    private static void lancerModeFichier(String chemin, Saisie saisie) {
        try {
            Groupe groupe = new LecteurFichier(chemin).lire();
            new MenuModeFichier(saisie, groupe, chemin).lancer();
        } catch (ProjetException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    /**
     * Demande le groupe au clavier puis lance le menu.
     *
     * @param saisie pour lire ce que tape l'utilisateur
     */
    private static void lancerModeManuel(Saisie saisie) {
        new MenuModeManuel(saisie, saisie.saisirGroupe()).lancer();
    }
}