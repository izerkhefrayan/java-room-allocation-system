package projet.modele;
import java.util.Scanner;
import java.util.Set;

import projet.exceptions.ChambreIllegalException;
import projet.util.SaisieUtil;

import java.util.HashSet;


public class Personne {
    private NomPersonne nom;
    private int[] preferences;

    public Personne(NomPersonne nom, int n ){
        this.nom=nom;
        preferences = new int[n];
        for(int i=0; i<n;i++) preferences[i]=-1;
    }

    public NomPersonne getNom(){
        return nom;
    }

    public NomPersonne getNomPersonne(){
        return this.nom;
    }
    public int[] getPereferences(){
        return this.preferences;
    }

    public void remplirePreference(Scanner sc, int j) throws ChambreIllegalException{
        int input ;
        Set<Integer> listeChambre=new HashSet<Integer>();

        //Recharger les preferences deja saisie par l'utilisateur
        for(int i=0;i<j;i++) listeChambre.add(preferences[i]);

        System.out.println("------ Saisie des preferences de la personne "+nom.toString()+" ------\n");
        for(int i=j;i<preferences.length;i++){
            
            System.out.println("Saisissez votre "+(i+1)+"eme preference ");
            input = SaisieUtil.lireEntier(sc);
            //chambre : 1->n 
            if((input<1) || (input >preferences.length)) throw new ChambreIllegalException(i);
            if(listeChambre.contains(input)) throw new ChambreIllegalException("la chambre saisie fait deja partie des preferences \n veillez ajouter une autre chambre ",i);
            preferences[i] = input;
            listeChambre.add(input);
        }
    }

    public int[] getPreference(){
        return preferences;
    }

    public String toString(){
        StringBuffer str=new StringBuffer();
        for (int i=0; i<preferences.length; i++){
            str.append("preference numero " + (i+1)+" : "+ preferences[i]+"\n");
        }
        return "Nom personne: "+nom.toString()+"\n"+str.toString();
    } 

    public boolean estComplete(){
        for(int i=0;i<preferences.length;i++){
            if(preferences[i]==-1) return false ;
        }
        return true;
    }


}
