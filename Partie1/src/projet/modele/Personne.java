package projet.modele;

import projet.exceptions.ChambreIllegalException;


/**
 * classe representant une personne voulant une chambre 
 * un joueur est representé par son nom et ses preferences 
 */


public class Personne {
    /** nom du joueur representée par un String 
     */
    private String nom;

    /**
     * Les preferences de chambre du joueur 
     * chaque pereference doit etre entre 1 et le nombre totale de joueurs 
     * */
    private int[] preferences;

    public Personne(String nom, int n ){
        this.nom=nom;
        preferences = new int[n];
        for(int i=0; i<n;i++) preferences[i]=-1;
    }

    public String getNom(){
        return nom;
    }
    
    public int[] getPreferences(){
        return this.preferences;
    }

    public String toString(){
        StringBuffer str=new StringBuffer();
        for (int i=0; i<preferences.length; i++){
            str.append("preference numero " + (i+1)+" : "+ preferences[i]+"\n");
        }
        return "Nom personne: "+nom+"\n"+str.toString();
    } 

    /**
     * Enregistre la chambre `chambre` comme preference de rang `rang`.
     * @throws ChambreIllegalException si la chambre est hors bornes ou deja presente dans les preferences
     */
    public void setPreference(int rang, int chambre) throws ChambreIllegalException {
        if (chambre < 0 || chambre >= preferences.length) {
            throw new ChambreIllegalException("numero de chambre invalide", rang);
        }
        for (int i = 0; i < rang; i++) {
            if (preferences[i] == chambre) {
                throw new ChambreIllegalException("la chambre fait deja partie des preferences", rang);
            }
        }
        preferences[rang] = chambre;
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

    public void setPreferences(int[] preferances){
        this.preferences=preferances;
    }


}
