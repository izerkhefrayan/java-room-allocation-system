package projet.util;

import java.util.Arrays;
import java.util.Scanner;
import projet.exceptions.SaisieInvalideException;

/**
 * Classe utilistaire faisant qui sert a traiter les saisies
 *  
 * SaisieUtil
 */

public final class SaisieUtil {
       
    /**
     * Lit un nombre entier et redemande tant que la ligne n'en est pas un.
     *
     * @param sc scanner permettant de recuperer les saisies
     * @return l'entier saisi par l'utilisateur
     */
    public static int lireEntier(Scanner sc) {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) { // la ligne n'est pas un entier
                System.out.print("Saisie invalide. Veuillez entrer un seul nombre entier : ");
            }
        }
    }

    /**
         * Force l'utilisateur a saisir une chaine de caractere et retourne le premier mot de la chaine
     * la methode vide bien le buffer a chaque fois en utilisante la methode nextLine
     * 
     * @param sc scanner peremettant de recuperer les saisies 
     * @return le premier mot de la ligne
     */

    public static String lirePremierMot(Scanner sc) {
        while (true) {
            String ligne = sc.nextLine().trim();
            if (!ligne.isEmpty()) { //saisie non vide
                return ligne.split("\\s")[0]; //garder que le premier mot
            }
            System.out.print("La saisie ne peut pas etre vide. Reessayez : ");
        }
    }

    /**
     * Lit une ligne et la coupe en mots, il en faut exactement n. Plusieurs espaces entre
     * deux mots ca marche aussi. Ici on ne redemande pas, c'est le menu qui affiche l'erreur.
     *
     * @param sc scanner permettant de recuperer les saisies
     * @param n  nombre de mots attendus
     * @return les n mots de la ligne
     * @throws SaisieInvalideException si il y a trop de mots ou pas assez
     */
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