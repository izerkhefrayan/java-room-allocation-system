package projet.modele;


public class Chambre{
    private String nomChambre;

    public Chambre(String nom){
        this.nomChambre = nom;
    }

    public boolean equals(Object ch){
        if(!(ch instanceof Chambre)){
            return false;
        }else{
            return ((Chambre)ch).nomChambre.equals(nomChambre);
        }

    }

    public String getNom(){
        return this.nomChambre;
    }


    public String toString(){
        return nomChambre;
    }
} 
