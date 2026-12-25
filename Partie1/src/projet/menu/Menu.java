package projet.menu;
import projet.modele.Groupe;
import projet.modele.Solution;
import projet.ui.Saisie;

public abstract class Menu {

    private final Saisie saisie;

    public Menu(Saisie saisie){
        this.saisie=saisie;
    }

    public final void lancer(){
        boolean fin = false;
        do{
            afficherOptions();
            int choixUtilisateur=saisie.lireChoix(1,getNombreOption());
            fin=executer(choixUtilisateur);
        }while(!fin);
    }

    protected void afficherAffectation(Groupe groupe, Solution solution) {
        for (int i = 0; i < groupe.getTailleGroupe(); i++) {
            String nomPersonne = groupe.getPersonne(i).getNom();
            String nomChambre = groupe.getChambre(solution.getChambreAttribuee(i)).getNom();
            System.out.println(nomPersonne + ":" + nomChambre);
        }
    }

    protected abstract void afficherOptions();

    protected abstract int getNombreOption();

    protected abstract boolean executer(int choix);

    protected  Saisie getSaisie(){
        return this.saisie;
    }



}
