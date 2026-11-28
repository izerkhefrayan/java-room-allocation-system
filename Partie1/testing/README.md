# Tests du projet

Ce dossier contient les tests du projet (`ProjectTests.java`). Ils n'utilisent
aucune bibliothèque externe (pas de JUnit) : les vérifications sont faites avec
des assertions écrites à la main.

Les sources et les tests sont compilés dans un dossier séparé (`out`). Aucun
fichier source du projet n'est modifié.

## Lancer les tests

Depuis la racine du dépôt (le dossier qui contient `Partie1`).

**Windows (PowerShell)**
```powershell
mkdir out -Force
$sources = Get-ChildItem Partie1\src -Recurse -Filter *.java | ForEach-Object FullName
javac -d out $sources Partie1\testing\ProjectTests.java
java -cp out ProjectTests
```

**Linux / macOS**
```sh
mkdir -p out
javac -d out $(find Partie1/src -name '*.java') Partie1/testing/ProjectTests.java
java -cp out ProjectTests
```

Il est aussi possible de lancer les tests depuis VS Code en cliquant sur
**Run** au-dessus de la méthode `main` de `ProjectTests.java`.

## Résultat attendu

La dernière ligne affichée doit être :

```
Passed 35 project tests.
```

Les messages « Saisie invalide… » et « La saisie ne peut pas etre vide… » qui
peuvent apparaître juste avant sont normaux : ils sont produits volontairement
par le test de la saisie (`SaisieUtil`) qui vérifie qu'une entrée invalide est
bien redemandée.

En cas d'échec, le programme s'arrête avec une `AssertionError` indiquant le
test concerné et les valeurs attendue et obtenue.

## Ce qui est testé

- Validation des noms de personnes (`NomPersonne`)
- Saisie et validation des préférences (`Personne`, `ChambreIllegalException`)
- Lecture des entrées utilisateur (`SaisieUtil`)
- Solution naïve (`Solver`)
- Échange de chambres, calcul du coût et affichage (`Solution`)
- Relations de jalousie symétriques (`GraphRelation`)
- Exceptions du projet
- Une session complète de l'application (`App`)