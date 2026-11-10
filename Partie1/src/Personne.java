import java.util.Scanner;

public class Personne {
    private NomPersonne nom;
    private int[] preferences;

    public Personne(NomPersonne nom, int n ){
        this.nom=nom;
        preferences = new int[n];
        for(int i=0; i<n;i++) preferences[i]=-1;
    }

    public void remplirePreference(){
        Scanner sc = new Scanner(System.in);
        int input ;
        for(int i=0;i<preferences.length;i++){
            do{
                System.out.println("Saisissez votre "+(i+1)+"eme preference ");
                input = sc.nextInt();
                if((input<0) || (input >preferences.length)) System.out.println("votre saisie est incorrecte \n Reessayez");
            }while((input<0) || (input >preferences.length));
        }

        sc.close();
    }

    public int[] getPreference(){
        return preferences;
    }


}
