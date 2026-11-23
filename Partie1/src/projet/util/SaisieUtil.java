package projet.util;

import java.util.InputMismatchException;
import java.util.Scanner;

public final class SaisieUtil {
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

    public static String lirePremierMot(Scanner sc) {
        while (true) {
            String ligne = sc.nextLine().trim();
            if (!ligne.isEmpty()) { //saisie non vide
                return ligne.split("\\s")[0]; //lire que la premiere lettre du mot
            }
            System.out.print("La saisie ne peut pas etre vide. Reessayez : ");
        }
    }
    
}
