package projet.io;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import projet.exceptions.FichierDejaExistantException;
import projet.exceptions.FichierException;
import projet.modele.Groupe;
import projet.modele.Solution;

public class EcrivainSolution {

    private final String chemin;

    public EcrivainSolution(String chemin){
        this.chemin=chemin;
    }

        /**
     * @param groupe   le groupe (personnes, chambres, relations, preferences)
     * @param solution la solution a sauvegarder
     * @throws FichierException si le fichier ne peut pas etre cree ou ecrit
     */
    public void ecrire(Groupe groupe, Solution solution, boolean ecraser) throws FichierException {
        Path fichier = Paths.get(chemin);
        if (!ecraser && Files.isRegularFile(fichier)) {
            throw new FichierDejaExistantException(chemin);
        }
        try {
        Path parent = fichier.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }
    } catch (IOException e) {
        throw new FichierException("Impossible de creer le dossier de " + chemin + " : verifiez le chemin",e);
    }

    try (BufferedWriter bw = Files.newBufferedWriter(fichier)) {
        ecrirePersonnes(bw, groupe);
        ecrireChambres(bw, groupe);
        ecrireDetestes(bw, groupe);
        ecrirePreferences(bw, groupe);
        ecrireAffectations(bw, groupe, solution);
    } catch (IOException e) {
            throw new FichierException("Impossible d'ecrire dans le fichier " + chemin + " : verifiez que le chemin est valide et que vous avez le droit d'y ecrire", e);
    }
}

    private void ecrirePersonnes(BufferedWriter bw, Groupe groupe) throws IOException {
       for (int i = 0; i < groupe.getTailleGroupe(); i++) {
        ecrireLigne(bw, "personne", groupe.getPersonne(i).getNom());
        }
    }

    private void ecrireChambres(BufferedWriter bw, Groupe groupe) throws IOException {
        for (int i = 0; i < groupe.getTailleGroupe(); i++) {
            ecrireLigne(bw, "chambre", groupe.getChambre(i).getNom());
        }
    }

    private void ecrireDetestes(BufferedWriter bw, Groupe groupe) throws IOException {
        int n = groupe.getTailleGroupe();
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (groupe.estJaloux(i, j)) {
                    ecrireLigne(bw, "deteste", groupe.getPersonne(i).getNom(), groupe.getPersonne(j).getNom());
                }
            }
        }
    }

    private void ecrirePreferences(BufferedWriter bw, Groupe groupe) throws IOException {
        int n = groupe.getTailleGroupe();
        for (int i = 0; i < n; i++) {
            int[] prefs = groupe.getPersonne(i).getPreferences();
            String[] args = new String[n + 1];
            args[0] = groupe.getPersonne(i).getNom();           // la personne
            for (int k = 0; k < n; k++) {
                args[k + 1] = groupe.getChambre(prefs[k]).getNom();   // sa k-ieme preference
            }
            ecrireLigne(bw, "preferences", args);
        }
    }

    private void ecrireAffectations(BufferedWriter bw, Groupe groupe, Solution solution) throws IOException {
        for (int i = 0; i < groupe.getTailleGroupe(); i++) {
            String personne = groupe.getPersonne(i).getNom();
            String chambre = groupe.getChambre(solution.getChambreAttribuee(i)).getNom();
            ecrireLigne(bw, "affectation", personne, chambre);
        }
    }

    
    private void ecrireLigne(BufferedWriter bw, String motCle, String... args) throws IOException { // ...->nombre variable d'arguments
        bw.write(motCle + "(" + String.join(",", args) + ").");
        bw.newLine();
    }
    //BLANC

}
