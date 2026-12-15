package projet.menu;
import projet.util.*;
import java.util.Scanner;
import projet.ui.*;

public abstract class Menu {

    private final Saisie saisie;

    public Menu(Saisie saisie){
        this.saisie=saisie;
    }



    public final void lancer(){
        boolean fin;
        do{
            afficherOptions();
            int choixUtilisateur=saisie.lireChoix(1,getNombreOption());
            fin=executer(choixUtilisateur);
        }while(!fin);
    }

    protected abstract void afficherOptions();


    protected abstract int getNombreOption();

    protected abstract boolean executer(int choix);

    protected  Saisie getSaisie(){
        return this.saisie;
    }



}
