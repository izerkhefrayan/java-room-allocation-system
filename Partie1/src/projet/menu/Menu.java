package projet.menu;
import projet.modele.Groupe;
import projet.modele.Solution;
import projet.ui.Saisie;

/**
 * La base commune a tous les menus : on affiche les options, on lit le choix, on
 * l'execute, et on recommence tant que l'utilisateur n'a pas fini.
 * Chaque menu dit juste quelles sont ses options et ce qu'elles font.
 */
public abstract class Menu {

    /** pour lire ce que tape l'utilisateur */
    private final Saisie saisie;

    /** @param saisie pour lire ce que tape l'utilisateur */
    public Menu(Saisie saisie){
        this.saisie=saisie;
    }

    /**
     * Lance le menu, on n'en sort que quand executer renvoie true.
     * C'est final pour que tous les menus marchent de la meme facon.
     */
    public final void lancer(){
        boolean fin = false;
        do{
            afficherOptions();
            int choixUtilisateur=saisie.lireChoix(1,getNombreOption());
            fin=executer(choixUtilisateur);
        }while(!fin);
    }

    /**
     * Affiche qui a quelle chambre, une personne par ligne.
     *
     * @param groupe   le groupe, pour les noms
     * @param solution la solution a afficher
     */
    protected void afficherAffectation(Groupe groupe, Solution solution) {
        for (int i = 0; i < groupe.getTailleGroupe(); i++) {
            String nomPersonne = groupe.getPersonne(i).getNom();
            String nomChambre = groupe.getChambre(solution.getChambreAttribuee(i)).getNom();
            System.out.println(nomPersonne + ":" + nomChambre);
        }
    }

    /** Affiche les options du menu. */
    protected abstract void afficherOptions();

    /** @return le nombre d'options, les choix vont de 1 a ce nombre */
    protected abstract int getNombreOption();

    /**
     * Fait ce que l'utilisateur a choisi.
     *
     * @param choix le numero de l'option
     * @return true si on quitte le menu, false pour le reafficher
     */
    protected abstract boolean executer(int choix);

    /** @return la saisie, pour les menus qui posent des questions */
    protected  Saisie getSaisie(){
        return this.saisie;
    }



}