# Tests

Tests unitaires et d'intégration avec JUnit 5.

## Exécution

Placer `junit-platform-console-standalone` (renommé `junit.jar`) dans le dossier `lib`.
Depuis la racine du projet (celle qui contient `src` et `test`), sous Windows :

    javac -encoding UTF-8 -d bin -cp lib\junit.jar (Get-ChildItem -Recurse src,test -Filter *.java).FullName
    java -jar lib\junit.jar execute -cp bin --scan-classpath

Sous Linux ou macOS :

    javac -encoding UTF-8 -d bin -cp lib/junit.jar $(find src test -name "*.java")
    java -jar lib/junit.jar execute -cp bin --scan-classpath

Les tests doivent être lancés depuis la racine, car ils lisent `test/fichiers/`.

## Ce qui est testé

| Classe | Contenu |
|---|---|
| `AppTest` | lancement avec un fichier correct, erroné, ou sans argument |
| `LecteurFichierTest` | fichiers corrects et erronés : type d'erreur, numéro de ligne, message |
| `EcrivainSolutionTest` | contenu sauvegardé, écrasement, dossiers manquants |
| `MenuModeFichierTest` | les quatre options du menu |
| `MenuModeManuelTest` | saisies, erreurs, échange, remplacement des préférences |
| `SolutionTest` | calcul du coût sur les exemples du sujet |
| `SolverTest` | résultat comparé à l'optimum (jusqu'à 7 personnes) et à la solution naïve |
| `GroupeTest` | noms par défaut et nombre de personnes |

Le dossier `fichiers/valides` contient des fichiers corrects, `fichiers/erreurs` des
fichiers avec une erreur volontaire, indiquée par leur nom.
La classe `outils/Console` simule les saisies au clavier.