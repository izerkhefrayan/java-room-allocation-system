import java.util.List;
import java.util.Scanner;
import java.util.ArrayList;

public class GraphRelation {
    private List<Personne> personnes ;//
    private int[][] matriceAdjacence ; 

    public GraphRelation(List<Personne> personnes, int n ){
        this.personnes = personnes;
        matriceAdjacence = new int[n][n];
        for(int i=0;i<n;i++){
            for(int j= n+1;j<n;j++){
                matriceAdjacence[i][i]=0;
                matriceAdjacence[i][j]=0;
                matriceAdjacence[j][i]=0;
            } 
        }
    }

    public GraphRelation( int n ){
        this.personnes = new ArrayList<Personne>();
        matriceAdjacence = new int[n][n];
        for(int i=0;i<n;i++){
            for(int j= n+1;j<n;j++){
                matriceAdjacence[i][i]=0;
                matriceAdjacence[i][j]=0;
                matriceAdjacence[j][i]=0;
            } 
        }
    }

    public void ajouterRelation(String A, String B){
        int i= NomPersonne.valueOf(A).ordinal();
        int j= NomPersonne.valueOf(B).ordinal();
        //verifier les entrées !!!!!!!!!!!!!!!!!!!!!!

        matriceAdjacence[i][j]= 1 ;
        matriceAdjacence[j][i]= 1 ; 

    }

    
    public void RemplireMariceAdjacence(Scanner sc){
        String car;
        for(int i=0; i<matriceAdjacence.length; i++){
            matriceAdjacence[i][i]=0;
        }
        for(int i=1; i<matriceAdjacence.length; i++){
            for(int j=0; j<i; j++){
                System.out.println("est ce que la personne "+ NomPersonne.values()[i] +"deteste la personne "+NomPersonne.values()[j]+" Y si oui , N si non");
                car = sc.nextLine();//A VERIFIER LA SAISIE !!!!!!!!!!!
                if(car.equals("Y")){
                    ajouterRelation(NomPersonne.values()[i].toString(), NomPersonne.values()[j].toString());
                }  
            }
        }
    }

    

    public List<Personne> getPersonnes(){
        return this.personnes;
    }

    public boolean estJaloux(int i, int j){
        if(matriceAdjacence[i][j]==1){
            return true;
        }
        return false;
    }

}
