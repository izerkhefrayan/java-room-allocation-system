package projet.io;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import projet.modele.Chambre;
import projet.modele.Groupe;
import projet.modele.Personne;
import projet.exceptions.*;
/**
 * Lit un fichier de description de groupe, verifie son contenu et sa validité
 * puis construit le Groupe correspondant.
 */
public class LecteurFichier {

    private String chemin;

    // infos memorisees pendant la lecture
    private List<String> personnes ;
    private List<String> chambres ;
    private List<String[]> detestes;
    private Map<String, String[]> preferences;  // personne -> chambres dans l ordre

    public LecteurFichier(String chemin) {
        this.chemin = chemin;
        this.personnes=new ArrayList<>();
        this.chambres=new ArrayList<>();
        this.detestes=new ArrayList<>();
        this.preferences=new HashMap<>();
    }

    /** Point d'entree : lit, verifie, puis construit et retourne un groupe. */
    public Groupe lire() throws ProjetException{
        lireEtVerifier();
        return construireGroupe();
    }

    // etape 1 : lecture et verification

    private void lireEtVerifier() throws ProjetException {
        Categorie derniere = Categorie.PERSONNE;
        int numeroLigne = 0;

        //JAVA ferme automatiquement le flux meme si une exception est declanché 
        try (BufferedReader br = new BufferedReader(new FileReader(chemin))) {
            String ligne;
            while ((ligne = br.readLine()) != null) {
                numeroLigne++;
                Categorie courante = FormatLigne.verifier(ligne, numeroLigne);

                if (courante.compareTo(derniere) < 0) { //vrai ssi courante < derniere (exemple Chambre -> Personne ! fuux)
                    throw new LigneFichierException("Ligne " + numeroLigne + " : les lignes " + courante.getMotCle() + "\" doivent etre placees avant les lignes \"" + derniere.getMotCle() + " ");
                }
                derniere = courante;

                String[] args = FormatLigne.getArguments(ligne);
                switch (courante) {
                    case PERSONNE:    traiterPersonne(args, numeroLigne);    
                        break;
                    case CHAMBRE:     traiterChambre(args, numeroLigne);
                        break;
                    case DETESTE:     traiterDeteste(args, numeroLigne);
                        break;
                    case PREFERENCES: traiterPreferences(args, numeroLigne); 
                        break;
                }
            }
        } catch (IOException e) {
            throw new LigneFichierException("Impossible de lire le fichier \"" + chemin
                    + "\" : verifiez le nom et l'emplacement du fichier");
        }

        verifierFinDeFichier();
    }

    private void traiterPersonne(String[] args, int ligne) throws PersonneDoublonException{
        if (personnes.contains(args[0])) {
            throw new PersonneDoublonException("Ligne " + ligne + " : la personne " + args[0] + " est deja definie");
        }
        personnes.add(args[0]);
    }

    private void traiterChambre(String[] args, int ligne)
        throws ChambreDoublonException, NombreChambresSuperieurPersonnesException{
        if (chambres.contains(args[0])) {
            throw new ChambreDoublonException("Ligne " + ligne + " : la chambre \"" + args[0] + "\" est deja definie");
        }
        if (chambres.size() >= personnes.size()) {
            throw new NombreChambresSuperieurPersonnesException();
        }
        chambres.add(args[0]);
    }

private void traiterDeteste(String[] args, int ligne) throws PersonneInconnueException, RelationInvalideException {
    String a = args[0];
    String b = args[1];

    if (!personnes.contains(a)) {
        throw new PersonneInconnueException(a,ligne);
    }
    if (!personnes.contains(b)) {
        throw new PersonneInconnueException(b,ligne);
    }
    if (a.equals(b)) {
        throw new RelationInvalideException("Ligne " + ligne + " : une personne ne peut pas se detester elle-meme (" + a + ")");
    }
    if (relationDejaDeclaree(a, b)) {
        throw new RelationInvalideException("Ligne " + ligne + " : la relation entre " + a + " et "
                + b + "a deja ete declaree (deteste(x,y) et deteste(y,x) sont equivalents)");
    }
    detestes.add(new String[]{a, b});
}

/*si deja {a,b} alors {b,a} invalide*/
    private boolean relationDejaDeclaree(String a, String b) {
    for (String[] paire : detestes) {
        if ((paire[0].equals(a) && paire[1].equals(b)) || (paire[0].equals(b) && paire[1].equals(a))) {
            return true;
        }
    }
    return false;
    }

    private void traiterPreferences(String[] args, int ligne) throws LigneFichierException,
        PersonneInconnueException, PersonnePreferanceDejaDonneeException, ChambreIllegalException{
    int n = personnes.size();

    String nom = args[0];
    if (!personnes.contains(nom)) {
        throw new PersonneInconnueException("Ligne " + ligne + " : " + nom + " n'est pas une personne du groupe");
    }
    if (preferences.containsKey(nom)) {
        throw new PersonnePreferanceDejaDonneeException("Ligne " + ligne + " : les preferences de " + nom + "ont deja ete donnees");
    }
    if (args.length != n + 1) {
        throw new LigneFichierException("Ligne " + ligne + " : il faut donner la personne suivie de ses " + n
                + " chambres, mais " + (args.length - 1) + " chambre(s) ont ete donnees");
    }

    Set<String> dejaVues = new HashSet<>();
    String[] choix = new String[n];
    for (int k = 0; k < n; k++) {
        String chambre = args[k + 1];
        if (!chambres.contains(chambre)) {
            throw new ChambreIllegalException("Ligne " + ligne + " : " + chambre + "\" n'est pas une chambre definie");
        } 
        if (!dejaVues.add(chambre)) {   // add renvoie false si l'element etait deja present
            throw new ChambreIllegalException("Ligne " + ligne + " : la chambre " + chambre
                    + " apparait plusieurs fois dans les preferences de " + nom + " ");
        }
        choix[k] = chambre; //le tableau de la liste des preferance Construit
    }
    preferences.put(nom, choix);
}

    private void verifierFinDeFichier() throws FichierException, ChambreException, PersonneException{
    if (personnes.isEmpty()) {
        throw new PersonneInconnueException("Le fichier ne definit aucune personne");
    }
    if (chambres.size() != personnes.size()) {
        throw new NombreChambresSuperieurPersonnesException();
    }
    for (String nom : personnes) {
        if (!preferences.containsKey(nom)) {
            throw new LigneFichierException("Les preferences de " + nom + " ne sont pas definies dans le fichier");
        }
    }
}

private Groupe construireGroupe() throws ProjetException {
    int n = personnes.size();

    List<Personne> listePersonnes = new ArrayList<>();
    for (String nom : personnes) {
        listePersonnes.add(new Personne(nom, n));
    }
    List<Chambre> listeChambres = new ArrayList<>();
    for (String nom : chambres) {
        listeChambres.add(new Chambre(nom));
    }

    Groupe groupe = new Groupe(listePersonnes, listeChambres);

    for (Personne p : listePersonnes) {
        int[] pref = p.getPreferences();
        String[] choix = preferences.get(p.getNom());
        for (int k = 0; k < n; k++) {
            pref[k] = groupe.getIndiceAPartirDeNomChambre(choix[k]) + 1; // chambres numerotees de 1 a n
        }
    }
    for (String[] paire : detestes) {
        int i = groupe.getIndiceAPartirDeNomPersonne(paire[0]);
        int j = groupe.getIndiceAPartirDeNomPersonne(paire[1]);
        groupe.getGraphe().ajouterRelation(i, j);
    }
    return groupe;
}

}