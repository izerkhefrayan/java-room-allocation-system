package projet.modele;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import projet.exceptions.*;

/**
 * Le groupe qui part en voyage : les personnes, les chambres et qui deteste qui.
 * Chaque personne et chaque chambre a un indice (0 a n-1) qui correspond a son
 * ordre d'ajout. Les deux maps servent a retrouver cet indice a partir du nom.
 */
public class Groupe {
    /** Nombre max de personnes en mode manuel, vu qu'on les nomme de A a Z. */
    public static final int NB_MAX_NOMS_PAR_DEFAUT = 26;
    
    /** nombre de personnes (et donc de chambres) */
    private int taille;
    private List<Personne> personnes ;
    /** nom de la personne -> son indice dans la liste */
    private Map<String, Integer> nomPersonneIndice;
      /** les relations "ne s'aiment pas" */
    private GraphRelation graphe;
    private List<Chambre> chambres;
    /** nom de la chambre -> son indice dans la liste */
    private Map<String,Integer> nomChambreIndice;

    /**
     * Cree un groupe vide, il faut ensuite ajouter les personnes et les chambres.
     *
     * @param n nombre de personnes du groupe
     */
    public Groupe(int n){
        this.taille= n;
        this.personnes= new ArrayList<>();
        this.chambres= new ArrayList<>();
        this.graphe = new GraphRelation(n);
        this.nomPersonneIndice= new HashMap<>();
        this.nomChambreIndice= new HashMap<>();

    }
    

    /**
     * Recupere l'indice d'une personne a partir de son nom.
     *
     * @param nom nom de la personne
     * @return son indice
     * @throws PersonneInconnueException si personne ne porte ce nom
     */
    public int getIndiceAPartirDeNomPersonne(String nom) throws PersonneInconnueException{
        Integer i = nomPersonneIndice.get(nom);
        if (i==null) throw new PersonneInconnueException(nom);
        return i ; 
    }

    /**
     * Recupere l'indice d'une chambre a partir de son nom.
     *
     * @param nom nom de la chambre
     * @return son indice
     * @throws ChambreIllegalException si la chambre n'existe pas
     */
    public int getIndiceAPartirDeNomChambre(String nom) throws ChambreIllegalException{
        Integer i = nomChambreIndice.get(nom);
        if (i==null) throw new ChambreIllegalException("la chambre "+nom+" n'existe pas");
        return i ; 
    }

    /**
     * Regarde si deux personnes se detestent (voir GraphRelation).
     *
     * @param i indice de la premiere personne
     * @param j indice de la deuxieme personne
     * @return true si elles se detestent
     * @throws IllegalArgumentException si l'indice i n'existe pas
     */
    public boolean estJaloux(int i , int j) throws IllegalArgumentException{
        return graphe.estJaloux(i,j);
    }

    /** @return la liste des personnes, dans l'ordre des indices */
    public List<Personne> getPersonnes() {
        return this.personnes;
    }

    /** @param personnes la nouvelle liste de personnes */
    public void setPersonnes(List<Personne> personnes) {
        this.personnes = personnes;
    }

    /** @return le graphe des relations */ 
    public GraphRelation getGraphe() {
        return this.graphe;
    }

    /** @param graphe le nouveau graphe */
    public void setGraphe(GraphRelation graphe) {
        this.graphe = graphe;
    }

    /** @return la liste des chambres, dans l'ordre des indices */
    public List<Chambre> getChambres() {
        return this.chambres;
    }

    /**
     * @param i indice de la chambre
     * @return la chambre numero i
     */
    public Chambre getChambre(int i ){
        return chambres.get(i);
    }

    /** @return le nombre de personnes du groupe */
    public int getTailleGroupe(){
        return taille;
    }

    /** @param chambres la nouvelle liste de chambres */
    public void setChambres(List<Chambre> chambres) {
        this.chambres = chambres;
    }

    /** @return la map nom de personne -> indice */
    public Map<String, Integer> getNomPersonneIndice() {
        return this.nomPersonneIndice;
    }

    /** @param nomPersonneIndice la nouvelle map nom de personne -> indice */
    public void setNomPersonneIndice(Map<String, Integer> nomPersonneIndice) {
        this.nomPersonneIndice = nomPersonneIndice;
    }

    /** @return la map nom de chambre -> indice */
    public Map<String, Integer> getNomChambreIndice() {
        return this.nomChambreIndice;
    }

    /** @param nomChambreIndice la nouvelle map nom de chambre -> indice */
    public void setNomChambreIndice(Map<String, Integer> nomChambreIndice) {
        this.nomChambreIndice = nomChambreIndice;
    } 

    /**
     * @param i indice de la personne
     * @return la personne numero i
     */
    public Personne getPersonne(int i ){
        return personnes.get(i);
    }

    /**
     * Verifier que chaque personne possede sa liste de preference qui est complete
     * les personnes a default de preferences sont affichées avec leur probleme ("absente" ou "incomplete")
     * 
     * @return true -> si toutes les preferences sont completes pour chaque personnes 
     *         false -> si il existe au moins une personne avec une liste de preferences non complete
     */
    public List<String> verifierPreferences() {
        List<String> personnesAvecProbleme = new ArrayList<>();

        for (Personne personne : personnes) {
            int[] preferences = personne.getPreferences();
            boolean[] dejaSaisie = new boolean[personnes.size() + 1];
            boolean auMoinsUnePreference = false;
            boolean complete = true;

            for (int preference : preferences) {
                if (preference != -1) {
                    auMoinsUnePreference = true;
                }

                if (preference < 0 || preference > personnes.size()-1
                        || dejaSaisie[preference]) {
                    complete = false;
                } else {
                    dejaSaisie[preference] = true;
                }
            }

            if (!complete) {
                String etat = auMoinsUnePreference ? "incompletes ou invalides" : "absentes";
                personnesAvecProbleme.add(personne.getNom() + " (" + etat + ")");
            }
        }
        return personnesAvecProbleme;
    }
    

    /**
     * Remplit les preferences d'une seule personne.
     *
     * @param nomPersonne  nom de la personne
     * @param nomsChambres noms des chambres, de la preferee a la moins aimee
     * @throws PersonneInconnueException si la personne n'existe pas
     * @throws ChambreIllegalException si une chambre n'existe pas ou est donnee deux fois
     * @throws PreferencesInvalidesException si il n'y a pas le bon nombre de chambres
     * @throws ChambresNonRempliesException si les chambres du groupe ne sont pas encore creees
     */
    public void remplirPreferences(String nomPersonne, String[] nomsChambres)
            throws PersonneInconnueException, ChambreIllegalException, PreferencesInvalidesException, ChambresNonRempliesException {

        if (!chambreEstInitialisee()) {
            throw new ChambresNonRempliesException("les chambres n'ont pas été initialisées completement");
        }

        int indicePersonne = getIndiceAPartirDeNomPersonne(nomPersonne);  
        int n = chambres.size();

        if (nomsChambres.length != n) {
            throw new PreferencesInvalidesException("Il faut " + n + " chambres pour " + nomPersonne  + ", mais " + nomsChambres.length + " ont ete donnees");
        }

        int[] preferance = new int[n];
        boolean[] dejaVue = new boolean[n];
        for (int k = 0; k < n; k++) {
            int indiceChambre = getIndiceAPartirDeNomChambre(nomsChambres[k]);   // leve ChambreIllegalException
            if (dejaVue[indiceChambre]) {
                throw new ChambreIllegalException("La chambre " + nomsChambres[k] + " apparait plusieurs fois dans les preferences de " + nomPersonne);
            }
            dejaVue[indiceChambre] = true;
            preferance[k] = indiceChambre;      
        }
        personnes.get(indicePersonne).setPreferences(preferance);
    }

    /**
     * Remplit les preferences de tout le monde d'un coup (mode fichier).
     *
     * @param preferencesParPersonne nom de la personne -> ses chambres, de la preferee a la moins aimee
     * @throws PersonneException si une personne n'existe pas
     * @throws ChambreException si une chambre n'existe pas ou est donnee deux fois
     * @throws PreferencesException si une personne n'a pas de preferences ou pas le bon nombre
     * @throws ChambresNonRempliesException si les chambres du groupe ne sont pas encore creees
     */
    public void remplirPreferences(Map<String, String[]> preferencesParPersonne)
            throws PersonneException, ChambreException,
                PreferencesException, ChambresNonRempliesException{

        for (Personne p : personnes) {
            String[] nomsChambres = preferencesParPersonne.get(p.getNom());
            if (nomsChambres == null) {
                throw new PersonneSansPreferenceException(p.getNom());   // personne absente de la map
            }
            remplirPreferences(p.getNom(), nomsChambres);                // la methode pour une personne
        }
    }


    /**
     * Ajoute une chambre au groupe.
     *
     * @param nom nom de la chambre
     * @throws ChambreIllegalException si la chambre existe deja ou si on a deja toutes les chambres
     */
    public void remplirChambres(String nom) throws ChambreIllegalException {
        if (chambres.size() >= taille) {
            throw new ChambreIllegalException("toutes les chambres ont deja ete saisies");
        }
        if (nomChambreIndice.containsKey(nom)) {
            throw new ChambreIllegalException("la chambre " + nom + " existe deja");
        }
        nomChambreIndice.put(nom, chambres.size());
        chambres.add(new Chambre(nom));
    }

    /**
     * Ajoute plusieurs chambres, dans l'ordre de la liste.
     *
     * @param chambres noms des chambres
     * @throws ChambreException si une des chambres ne peut pas etre ajoutee
     */ 
    public void remplirChambres(List<String> chambres) throws ChambreException{
        for (String chambre: chambres){
            remplirChambres(chambre);
        }
    }


    /**
     * Ajoute une personne au groupe. Pour l'instant elle n'a pas de preferences.
     *
     * @param nom nom de la personne
     * @throws PersonneException si le nom est deja pris ou si le groupe est complet
     */
    public void remplirPersonnes(String nom) throws PersonneException {
        if (personnes.size() >= taille) {
            throw new PersonnesCompletesException();
        }
        if (nomPersonneIndice.containsKey(nom)) {
            throw new PersonneDoublonException("la personne " + nom + " existe deja");
        }
        nomPersonneIndice.put(nom, personnes.size());
        personnes.add(new Personne(nom, taille));
    }

    /**
     * Ajoute plusieurs personnes, dans l'ordre de la liste.
     *
     * @param noms noms des personnes
     * @throws PersonneException si une des personnes ne peut pas etre ajoutee
     */
    public void remplirPersonnes(List<String> noms) throws PersonneException {
        for (String nom : noms) {
            remplirPersonnes(nom);   // réutilise la version pour un nom
        }
    }

    /**
     * Ajoute une relation "ne s'aiment pas" entre deux personnes.
     *
     * @param nom1 nom de la premiere personne
     * @param nom2 nom de la deuxieme personne
     * @throws PersonneInconnueException si un des deux noms est inconnu
     * @throws RelationInvalideException si c'est deux fois la meme personne ou si la relation existe deja
     */
    public void ajouterRelation(String nom1, String nom2) throws PersonneInconnueException, RelationInvalideException {
        graphe.ajouterRelation(getIndiceAPartirDeNomPersonne(nom1), getIndiceAPartirDeNomPersonne(nom2));
    }

    /**
     * Ajoute plusieurs relations (mode fichier).
     *
     * @param relations liste de paires {nom1, nom2}
     * @throws PersonneInconnueException si un des noms est inconnu
     * @throws RelationInvalideException si une des relations est invalide
     */
    public void ajouterRelations(List<String[]> relations)
            throws PersonneInconnueException, RelationInvalideException {
        for (String[] paire : relations) {
            ajouterRelation(paire[0], paire[1]);
        }
    }

    /**
     * Verifie qu'il y a autant de chambres que de personnes.
     *
     * @return true si c'est le cas
     */
    public boolean chambreEstInitialisee(){
        if(chambres.size()==personnes.size()){
            return true;
        }
        return false;
    }

    /**
     * Donne le graphe sous forme de matrice, c'est ce que le solveur utilise.
     *
     * @return une matrice m ou m[i][j] est vrai si i et j se detestent
     */
    public boolean[][] getMatriceRelations() {
        boolean[][] m = new boolean[taille][taille];
        for (int i = 0; i < taille; i++) {
            for (int j : graphe.getVoisins(i)) {
                m[i][j] = true;
            }
        }
        return m;
    }

    /**
     * Donne des noms automatiques : A, B, C... pour les personnes et 1, 2, 3... pour
     * les chambres. Utilise en mode manuel, donc avec 26 personnes max.
     *
     * @throws PersonneException si le groupe a deja des personnes
     * @throws ChambreException si le groupe a deja des chambres
     */
    public void remplirNomsParDefaut() throws PersonneException, ChambreException {
        for (int i = 0; i < taille; i++) {
            remplirPersonnes(String.valueOf((char) ('A' + i)));
            remplirChambres(String.valueOf(i + 1));
        }
    }
    
}
