package projet.exceptions;

public class PersonneDoublonException extends Exception {

    private int indice; 

    public PersonneDoublonException(String nom, int indice){
        super("la personne suivante: "+nom+" est en doublon dans le groupe");
        this.indice=indice;
    }

    public PersonneDoublonException(){
        super("il existe au moins une personne en doublon dans le groupe");
    }

    public int getIndice(){
        return this.indice;
    }


}
