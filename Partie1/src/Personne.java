import java.util.Scanner;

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

    public void remplirePreference(Scanner sc){
        int input ;

        System.out.println("------ Saisie des preferences de la personne "+nom.toString()+" ------\n");
        for(int i=0;i<preferences.length;i++){
            do{
                System.out.println("Saisissez votre "+(i+1)+"eme preference ");
                input = sc.nextInt();
                if((input<0) || (input >preferences.length)) System.out.println("votre saisie est incorrecte \n Reessayez");
            }while((input<0) || (input >preferences.length));
            preferences[i] = input;
        }
    }

    public int[] getPreference(){
        return preferences;
    }

    public String toString(){
        StringBuffer str=new StringBuffer();
        for (int i=0; i<preferences.length; i++){
            str.append("preference numero: "+(i+1)+preferences[i]+"\n");
        }
        return "Nom personne: "+nom.toString()+"\n"+str.toString();
    }


}
