# Organisation des chambres pour un voyage de groupe

Projet 2026-2027, Partie 1.

## Classe à exécuter

La méthode `main` se trouve dans la classe **`projet.App`**
(fichier `Partie1/src/projet/App.java`).

## Compilation et exécution

Depuis la racine du dépôt (le dossier qui contient `Partie1`).

**Windows (PowerShell)**
```powershell
mkdir out -Force
$sources = Get-ChildItem Partie1\src -Recurse -Filter *.java | ForEach-Object FullName
javac -d out $sources
java -cp out projet.App
```

**Linux / macOS**
```sh
mkdir -p out
javac -d out $(find Partie1/src -name '*.java')
java -cp out projet.App
```

## Tests

Les instructions pour lancer les tests sont dans
[`Partie1/testing/README.md`](testing/README.md).

## Fonctionnalités

### Implémentées
- Saisie du nombre de personnes et initialisation des structures
- Saisie des préférences de chambres de chaque personne, avec vérification
  (chambre hors limites, doublons)
- Saisie des relations entre personnes (relation symétrique,
  refus des personnes inconnues et des relations avec soi-même)
- Calcul d'une solution naïve (chaque personne reçoit sa première préférence
  encore disponible)
- Échange des chambres entre deux personnes
- Calcul du coût d'une solution
- Affichage de l'attribution des chambres
- Menu interactif en console

### Manquantes ou présentant des problèmes
- A ce stade du developemment du projet la nomation des personnes se fait automatiquement 
(nom : A ->Z) le nom de la personne correspond a la lettre de l'alphabet associé a son ordre dans la liste de personnes , ce ci peut etre modifié dans la partie 2 
- Le systeme permet de gerer un nombre maximal de 26 personnes chose qui peut etre amené a etre plus flexible par la suite seloin l'evolution du projet 
