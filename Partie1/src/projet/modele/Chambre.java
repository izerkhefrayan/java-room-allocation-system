package projet.modele;

/** Une chambre du voyage, elle a juste un nom. */
public class Chambre{
    /** nom de la chambre */
    private String nomChambre;

    /** @param nom le nom de la chambre */
    public Chambre(String nom){
        this.nomChambre = nom;
    }

    /**
     * Deux chambres sont egales si elles ont le meme nom.
     *
     * @param ch l'objet a comparer
     * @return true si c'est une chambre avec le meme nom
     */
    public boolean equals(Object ch){
        if(!(ch instanceof Chambre)){
            return false;
        }else{
            return ((Chambre)ch).nomChambre.equals(nomChambre);
        }

    }

    /** @return le nom de la chambre */
    public String getNom(){
        return this.nomChambre;
    }

    /** @return le nom de la chambre, pour l'affichage */
    public String toString(){
        return nomChambre;
    }
} 
