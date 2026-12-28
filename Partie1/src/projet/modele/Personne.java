package projet.modele;

import projet.exceptions.ChambreIllegalException;




/** Une personne du groupe, avec son nom et ses preferences de chambres. */
public class Personne {
    /** nom du joueur representée par un String*/
    private String nom;

    /**
     * Les indices des chambres (0 a n-1), de la preferee a la moins aimee.
     * -1 veut dire que la preference n'est pas encore donnee.
     */
    private int[] preferences;

    /**
     * Cree une personne qui n'a pas encore de preferences.
     *
     * @param nom nom de la personne
     * @param n   nombre de chambres a classer
     */
    public Personne(String nom, int n ){
        this.nom=nom;
        preferences = new int[n];
        for(int i=0; i<n;i++) preferences[i]=-1;
    }

    /** @return le nom de la personne */
    public String getNom(){
        return nom;
    }
    
    /** @return les indices des chambres, la preferee en premier */
    public int[] getPreferences(){
        return this.preferences;
    }

    /** @return le nom et les preferences une par une, surtout utile pour debugger */
    public String toString(){
        StringBuffer str=new StringBuffer();
        for (int i=0; i<preferences.length; i++){
            str.append("preference numero " + (i+1)+" : "+ preferences[i]+"\n");
        }
        return "Nom personne: "+nom+"\n"+str.toString();
    } 

    /**
     * Enregistre une seule preference.
     *
     * @param rang    position dans la liste (0 = la preferee)
     * @param chambre indice de la chambre
     * @throws ChambreIllegalException si la chambre n'existe pas ou si elle est deja avant dans la liste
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
     * Verifie si toutes les preferences ont ete donnees.
     *
     * @return false des qu'il en manque une, true sinon
     */

    public boolean estComplete(){
        for(int i=0;i<preferences.length;i++){
            if(preferences[i]==-1) return false ;
        }
        return true;
    }

    /**
     * Remplace toutes les preferences d'un coup. Les chambres doivent deja etre
     * verifiees avant (c'est Groupe qui s'en occupe).
     *
     * @param preferances indices des chambres, la preferee en premier
     */
    public void setPreferences(int[] preferances){
        this.preferences=preferances;
    }
}
