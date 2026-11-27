package projet.modele;
import java.util.Scanner;
import java.util.Set;

import projet.exceptions.ChambreIllegalException;
import projet.util.SaisieUtil;

import java.util.HashSet;

/**
 * classe representant une personne voulant une chambre 
 * un joueur est representé par son nom et ses preferences 
 */


public class Personne {
    /** nom du joueur representée par une lettre de A à Z 
     * @see NomPersonne 
     */
    private NomPersonne nom;

    /**
     * Les preferences de chambre du joueur 
     * chaque pereference doit etre entre 1 et le nombre totale de joueurs 
     * */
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

    /**
     * Cette methode permet de recuperer les saisies de chambre de l'utilisateur et de les stocker dans le tableau preferences 
     * 
     * @param sc le scanner permettant de faire les saisies 
     * @param j indice a partir du quel en commence a remplire la preference 
     * @throws ChambreIllegalException si la chambre a deja été saisie dans la liste des prefrences ou bien si l'indice de chambre n'est pas entre 1 et le nombre totale de joueurs 
     * 
     * @see SaisieUtil 
     */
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

    /**
     * Verifie si toute les pereferences ont été saisies 
     * 
     * @return false si non et sors de la boucle , true si oui .
     */
    public boolean estComplete(){
        for(int i=0;i<preferences.length;i++){
            if(preferences[i]==-1) return false ;
        }
        return true;
    }


}
