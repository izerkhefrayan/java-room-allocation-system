package projet.menu;
import projet.util.*;
import java.util.Scanner;

public abstract class Menu {

    private final Scanner sc;

    public Menu(Scanner sc){
        this.sc=sc;
    }

    protected Scanner getScanner(){
        return this.sc;
    }

    public final void lancer(){
        boolean fin;
        do{
            afficherOptions();
            int choixUtilisateur=lireChoix(1,getNombreOption());
            fin=executer(choixUtilisateur);
        }while(!fin);
    }

    protected abstract void afficherOptions();

    protected int lireChoix(int min, int max){
        int choix;
        System.out.println("Quel est votre choix ? (entier entre ("+min+") et ("+max+") )");
        choix=SaisieUtil.lireEntier(sc);
        while(choix<min || choix >max){
            System.out.println("votre choix doit etre un entier entre ("+min+") et ("+max+") )");
            choix=SaisieUtil.lireEntier(sc);
        }
        return choix;
    }

    protected abstract int getNombreOption();

    protected abstract boolean executer(int choix);


}
