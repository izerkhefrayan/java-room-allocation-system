package projet.util;

import java.util.Arrays;
import java.util.InputMismatchException;
import java.util.Scanner;
import projet.exceptions.SaisieInvalideException;

/**
 * Classe utilistaire faisant qui sert a traiter les saisies
 *  
 * SaisieUtil
 */

public final class SaisieUtil {
    /**
     * recupere la saisie de l'utilisateur dans le cas d'entier et le force a saisire un entier dans le cas d'un autre type
     * la methode vide bien le buffer a chaque fois en utilisante la methode nextLine
     * 
     * @param sc scanner peremettant de recuperer les saisies 
     * @return l'entier saisie par l'utilisateur 
     */
    public static int lireEntier(Scanner sc){
        while(true){
            try{
                int valeur = sc.nextInt();
                sc.nextLine();//passer a la ligne suivante (vider buffer);
                return valeur;
            }catch(InputMismatchException e){ //l'arguement entre n'est pas transformable en entier
                System.out.print("Saisie invalide. Veuillez entrer un nombre entier : ");
                sc.nextLine(); //rendre le scanner propore (les donnes recupere sont pas exploitable)
            }
        }
    }

    /**
     * Force l'utilisateur a saisir une chaine de caractere et retourne le premier caractere de la chaine 
     * la methode vide bien le buffer a chaque fois en utilisante la methode nextLine
     * 
     * @param sc scanner peremettant de recuperer les saisies 
     * @return retourne le premier caractere de la chaine lu 
     */

    public static String lirePremierMot(Scanner sc) {
        while (true) {
            String ligne = sc.nextLine().trim();
            if (!ligne.isEmpty()) { //saisie non vide
                return ligne.split("\\s")[0]; //lire que la premiere lettre du mot
            }
            System.out.print("La saisie ne peut pas etre vide. Reessayez : ");
        }
    }

    public static String[] lireNMots(Scanner sc, int n) throws SaisieInvalideException{
        String ligne = sc.nextLine().trim();
        String[] mots = ligne.split("\\s+");
        if (ligne.isEmpty() || mots.length != n) {
            if (n<mots.length) throw new SaisieInvalideException("Le nombre de mots saisies depasse "+n);
            else throw new SaisieInvalideException("Le nombre de mots saisie est insuffisant ");
        }
        return Arrays.copyOf(mots, n); //retourner excatement n elements
    }

        /**
     * Lit une ligne entiere (espaces internes conserves) et force l'utilisateur
     * a ne pas saisir une ligne vide.
     *
     * @param sc scanner permettant de recuperer les saisies
     * @return la ligne saisie, sans les espaces au debut et a la fin
     */
    /**
     * Lit une ligne entiere (espaces internes conserves).
     *
     * @param sc scanner permettant de recuperer les saisies
     * @return la ligne saisie, sans les espaces au debut et a la fin
     * @throws SaisieInvalideException si la ligne saisie est vide
     */
    public static String lireLigne(Scanner sc) throws SaisieInvalideException {
        String ligne = sc.nextLine().trim();
        if (ligne.isEmpty()) {
            throw new SaisieInvalideException("Vous n'avez rien saisi.");
        }
        return ligne;
    }
}
