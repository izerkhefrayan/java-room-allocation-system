import java.util.Scanner;

public class Personne {
    private NomPersonne nom;
    private int[] preferences;

    public Personne(NomPersonne nom, int n ){
        this.nom=nom;
        preferences = new int[n];
        for(int i=0; i<n;i++) preferences[i]=-1;
    }

    public void remplirePreference(Scanner sc){
        int input ;
        boolean[] dejaSaisie = new boolean[preferences.length + 1];

        System.out.println("------ Saisie des preferences de la personne "+nom.toString()+" ------\n");
        for(int i=0;i<preferences.length;i++){
            do{
                System.out.println("Saisissez votre "+(i+1)+"eme preference (entre 1 et "
                        +preferences.length+") ");
                input = sc.nextInt();
                if(input<1 || input>preferences.length || dejaSaisie[input]) {
                    System.out.println("Preference invalide ou deja saisie. Reessayez.");
                }
            }while(input<1 || input>preferences.length || dejaSaisie[input]);
            preferences[i] = input;
            dejaSaisie[input] = true;
        }
    }

    public NomPersonne getNom(){
        return nom;
    }

    public int[] getPreference(){
        return preferences;
    }


}
