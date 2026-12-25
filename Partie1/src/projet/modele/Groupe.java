package projet.modele;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import projet.exceptions.*;

public class Groupe {
    public static final int NB_MAX_NOMS_PAR_DEFAUT = 26;

    private int taille;
    private List<Personne> personnes ;
    private Map<String, Integer> nomPersonneIndice;
    private GraphRelation graphe;
    private List<Chambre> chambres;
    private Map<String,Integer> nomChambreIndice;


    public Groupe(int n){
        this.taille= n;
        this.personnes= new ArrayList<>();
        this.chambres= new ArrayList<>();
        this.graphe = new GraphRelation(n);
        this.nomPersonneIndice= new HashMap<>();
        this.nomChambreIndice= new HashMap<>();

    }
    

    /**recup le numero de la personne a partir de son nom
     * 
     * @param nom 
     * @return
     */
    public int getIndiceAPartirDeNomPersonne(String nom) throws PersonneInconnueException{
        Integer i = nomPersonneIndice.get(nom);
        if (i==null) throw new PersonneInconnueException(nom);
        return i ; 
    }

    public int getIndiceAPartirDeNomChambre(String nom) throws ChambreIllegalException{
        Integer i = nomChambreIndice.get(nom);
        if (i==null) throw new ChambreIllegalException("la chambre "+nom+" n'existe pas");
        return i ; 
    }

    public boolean estJaloux(int i , int j) throws IllegalArgumentException{
        return graphe.estJaloux(i,j);
    }


    public List<Personne> getPersonnes() {
        return this.personnes;
    }

    public void setPersonnes(List<Personne> personnes) {
        this.personnes = personnes;
    }

    public GraphRelation getGraphe() {
        return this.graphe;
    }

    public void setGraphe(GraphRelation graphe) {
        this.graphe = graphe;
    }

    public List<Chambre> getChambres() {
        return this.chambres;
    }

    public Chambre getChambre(int i ){
        return chambres.get(i);
    }

    public int getTailleGroupe(){
        return taille;
    }

    public void setChambres(List<Chambre> chambres) {
        this.chambres = chambres;
    }

    public Map<String, Integer> getNomPersonneIndice() {
        return this.nomPersonneIndice;
    }

    public void setNomPersonneIndice(Map<String, Integer> nomPersonneIndice) {
        this.nomPersonneIndice = nomPersonneIndice;
    }

    public Map<String, Integer> getNomChambreIndice() {
        return this.nomChambreIndice;
    }

    public void setNomChambreIndice(Map<String, Integer> nomChambreIndice) {
        this.nomChambreIndice = nomChambreIndice;
    } 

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
 * Remplit les preferences d'une personne a partir des noms de chambres,
 * de la plus preferee a la moins preferee. //menu manuel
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
     * Remplit les preferences de toutes les personnes du groupe. Mode fichier 
     * @param preferencesParPersonne nom de la personne -> ses chambres, de la plus preferee a la moins preferee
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



    //remplir les chmabre et les rajotue a la liste MODE Fichier  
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

    public void remplirChambres(List<String> chambres) throws ChambreException{
        for (String chambre: chambres){
            remplirChambres(chambre);
        }
    }


        /**
     * Ajoute une personne au groupe.
     *
     * @param nom nom de la personne
     * @throws PersonneException si une personne porte déjà ce nom
     *                           ou si le groupe a déjà toutes ses personnes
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
     * Ajoute plusieurs personnes au groupe, dans l'ordre de la liste.
     *
     * @param noms noms des personnes
     * @throws PersonneException 
     */
    public void remplirPersonnes(List<String> noms) throws PersonneException {
        for (String nom : noms) {
            remplirPersonnes(nom);   // réutilise la version pour un nom
        }
    }

    /**
     * Ajoute une relation entre deux personnes.
     *
     * @param nom1 nom de la personne 1
     * @param nom2 nom de la deuxième personne
     * @throws PersonneInconnueException si un des deux noms est inconnu
     * @throws RelationInvalideException si la relation a saisir est incorrect
     */
    public void ajouterRelation(String nom1, String nom2) throws PersonneInconnueException, RelationInvalideException {
        graphe.ajouterRelation(getIndiceAPartirDeNomPersonne(nom1), getIndiceAPartirDeNomPersonne(nom2));
    }

    /** 
     *
     * @param relations liste de paires de noms {nom1, nom2}
     * @throws PersonneInconnueException si un des noms est inconnu
     * @throws RelationInvalideException si une relation est invalide (personne avec elle-meme, doublon)
     */
    public void ajouterRelations(List<String[]> relations)
            throws PersonneInconnueException, RelationInvalideException {
        for (String[] paire : relations) {
            ajouterRelation(paire[0], paire[1]);
        }
    }


    public boolean chambreEstInitialisee(){
        if(chambres.size()==personnes.size()){
            return true;
        }
        return false;
    }

        /** Matrice symetrique : m[i][j] = true si les personnes i et j se detestent. */
    public boolean[][] getMatriceRelations() {
        boolean[][] m = new boolean[taille][taille];
        for (int i = 0; i < taille; i++) {
            for (int j : graphe.getVoisins(i)) {
                m[i][j] = true;
            }
        }
        return m;
    }

    public void remplirNomsParDefaut() throws PersonneException, ChambreException {
        for (int i = 0; i < taille; i++) {
            remplirPersonnes(String.valueOf((char) ('A' + i)));
            remplirChambres(String.valueOf(i + 1));
        }
    }

    
}
