package projet.io;
//!!!!! ecrit aps claude par encore verifie !!!!!!!!!!!
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import projet.exceptions.LigneFichierException;
import projet.modele.Groupe;

/**
 * Lit un fichier de description de groupe, verifie son contenu et sa validité
 * puis construit le Groupe correspondant.
 */
public class LecteurFichier {

    private String chemin;

    // infos memorisees pendant la lecture
    private List<String> personnes 
    private List<String> chambres 
    private List<String[]> detestes 
    private Map<String, String[]> preferences  // personne -> chambres dans l'ordre

    public LecteurFichier(String chemin) {
        this.chemin = chemin;
        this.personnes=new ArrayList<>();
        this.chambres=new ArrayList<>();
        this.detestes=new ArrayList<>();
        this.preferences=new HashMap<>();
    }

    /** Point d'entree : lit, verifie, puis construit. */
    public Groupe lire() throws LigneFichierException {
        lireEtVerifier();
        return construireGroupe();
    }

    // ---------- etape 1 : lecture et verification ----------

    private void lireEtVerifier() throws LigneFichierException {
        Categorie derniere = Categorie.PERSONNE;
        int numeroLigne = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(chemin))) {
            String ligne;
            while ((ligne = br.readLine()) != null) {
                numeroLigne++;
                if (ligne.trim().isEmpty()) continue; // ligne vide : on ignore

                Categorie courante = FormatLigne.verifier(ligne, numeroLigne);

                if (courante.compareTo(derniere) < 0) {
                    throw new LigneFichierException("Ligne " + numeroLigne + " : les lignes \""
                            + courante.getMotCle() + "\" doivent etre placees avant les lignes \""
                            + derniere.getMotCle() + "\"");
                }
                derniere = courante;

                String[] args = FormatLigne.getArguments(ligne);
                switch (courante) {
                    case PERSONNE:    traiterPersonne(args, numeroLigne);    break;
                    case CHAMBRE:     traiterChambre(args, numeroLigne);     break;
                    case DETESTE:     traiterDeteste(args, numeroLigne);     break;
                    case PREFERENCES: traiterPreferences(args, numeroLigne); break;
                }
            }
        } catch (IOException e) {
            throw new LigneFichierException("Impossible de lire le fichier \"" + chemin
                    + "\" : verifiez le nom et l'emplacement du fichier");
        }

        verifierFinDeFichier();
    }

    private void traiterPersonne(String[] args, int ligne) throws LigneFichierException {
        if (personnes.contains(args[0])) {
            throw new LigneFichierException("Ligne " + ligne + " : la personne \"" + args[0] + "\" est deja definie");
        }
        personnes.add(args[0]);
    }

    private void traiterChambre(String[] args, int ligne) throws LigneFichierException {
        if (chambres.contains(args[0])) {
            throw new LigneFichierException("Ligne " + ligne + " : la chambre \"" + args[0] + "\" est deja definie");
        }
        if (chambres.size() >= personnes.size()) {
            throw new LigneFichierException("Ligne " + ligne + " : il y a plus de chambres que de personnes");
        }
        chambres.add(args[0]);
    }

    private void traiterDeteste(String[] args, int ligne) throws LigneFichierException {
        // a faire : les 2 personnes existent, sont differentes, relation pas deja presente (dans les 2 sens)
    }

    private void traiterPreferences(String[] args, int ligne) throws LigneFichierException {
        // a faire : n+1 arguments, 1er = personne connue sans preferences deja donnees,
        //           les autres = chambres connues, sans repetition
    }

    private void verifierFinDeFichier() throws LigneFichierException {
        // a faire : autant de chambres que de personnes, chaque personne a ses preferences
    }

    // ---------- etape 2 : construction ----------

    private Groupe construireGroupe() {
        // a completer quand le modele de ton binome sera stable :
        // convertir les noms en indices, creer le Groupe, ajouter les relations et les preferences
        return null;
    }
}