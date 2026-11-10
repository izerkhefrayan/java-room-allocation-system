public class Solution {
    private int[] solution;

    public Solution(int n ){
        solution = new int[n];
    }

    public Solution(int[] solution){
        this.solution=solution;
    }

    public String toString(){
        StringBuffer buffer= new StringBuffer();
        buffer.append("la solution est : \n");

        for(int i=0;i<solution.length;i++){
            buffer.append("Attribution de la chambre "+solution[i]+" a la personne "+NomPersonne.values()[i].toString()+"\n");
        }

        return buffer.toString();
    }


}
