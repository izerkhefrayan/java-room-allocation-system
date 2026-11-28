# Organisation des chambres pour un voyage de groupe

Projet 2026-2027, Partie 1.

Membres du projet : 
  - Rayan Izerkhef
  - Mehdi Ait Taleb
  - Amir Barça

## Prérequis

- **JDK (Java Development Kit)** : il faut un JDK complet et pas seulement un
  JRE, car la commande `javac` est nécessaire pour compiler. Le projet a été
  développé et testé avec Java 25. Il n'utilise aucune fonctionnalité récente,
  donc une version plus ancienne (Java 11 ou plus) devrait suffire.
- **Aucune bibliothèque externe** : le projet n'utilise que la bibliothèque
  standard de Java. Il n'y a ni Maven, ni Gradle, ni JUnit à installer
  (le dossier `lib` n'est pas nécessaire).
- **Un terminal** : PowerShell sous Windows, ou un terminal sous Linux et
  macOS, pour lancer les commandes de compilation et d'exécution.

Pour vérifier que Java est bien installé, ces deux commandes doivent chacune
afficher un numéro de version :

```
java -version
javac -version
```

Si `javac` n'est pas reconnu, il faut installer un JDK (par exemple
Eclipse Temurin ou Oracle JDK) et vérifier qu'il est bien ajouté au `PATH`.

## Classe à exécuter

La méthode `main` se trouve dans la classe **`projet.App`**
(fichier `src/projet/App.java`).

## Arborescence du projet

```
Partie1/
├── README.md                          Ce fichier
├── src/                               Code source de l'application
│   └── projet/
│       ├── App.java                   Point d'entrée (main) et menus console
│       ├── algo/
│       │   └── Solver.java            Algorithme d'attribution (solution naïve)
│       ├── exceptions/
│       │   ├── ChambreIllegalException.java
│       │   ├── PersonneInconnueException.java
│       │   ├── PersonneSansPreferenceException.java
│       │   ├── PreferencesInvalidesException.java
│       │   └── RelationInvalideException.java
│       ├── modele/
│       │   ├── GraphRelation.java     Graphe des relations entre personnes
│       │   ├── NomPersonne.java       Énumération des noms (A à Z)
│       │   ├── Personne.java          Une personne et ses préférences
│       │   └── Solution.java          Une attribution de chambres
│       └── util/
│           └── SaisieUtil.java        Lecture sécurisée des saisies clavier
└── testing/
    ├── ProjectTests.java              Tests (sans bibliothèque externe)
    └── README.md                      Comment lancer les tests
```

## Les packages et leur utilité

Tout le code est dans le package racine `projet`, découpé en sous-packages
selon le rôle de chaque classe.

### `projet` (racine)
- **`App`** : classe principale. Elle gère le dialogue avec l'utilisateur en
  console : initialisation du groupe, menu de saisie (préférences, relations),
  puis menu d'affectation (échange de chambres, calcul du coût).

### `projet.modele`
Les données du problème.
- **`NomPersonne`** : énumération des noms possibles (A à Z). Elle vérifie
  qu'un nom saisi est valide et appartient bien au groupe.
- **`Personne`** : une personne, avec son nom et sa liste ordonnée de
  préférences de chambres (saisie et validation incluses).
- **`GraphRelation`** : graphe symétrique des relations entre personnes
  (qui est en relation avec qui).
- **`Solution`** : une attribution possible des chambres (une chambre par
  personne). Permet d'échanger deux chambres, de calculer le coût et
  d'afficher l'attribution.

### `projet.algo`
Les algorithmes.
- **`Solver`** : calcule une solution naïve, où chaque personne reçoit sa
  première préférence encore disponible.

### `projet.exceptions`
Les exceptions personnalisées, pour signaler précisément chaque erreur de
saisie ou de données.
- **`ChambreIllegalException`** : chambre hors limites ou déjà choisie
  (indique l'indice de la préférence concernée).
- **`PersonneInconnueException`** : nom de personne absent du groupe.
- **`PersonneSansPreferenceException`** : une personne n'a pas encore
  saisi toutes ses préférences.
- **`PreferencesInvalidesException`** : préférences saisies invalides.
- **`RelationInvalideException`** : relation interdite (par exemple une
  personne avec elle-même).

### `projet.util`
Les outils réutilisables.
- **`SaisieUtil`** : lecture du clavier qui redemande la saisie tant qu'elle
  est invalide (entier non valide, ligne vide).

## Compilation et exécution

Depuis le dossier `Partie1` (celui qui contient `src` et `testing`).

**Windows (PowerShell)**
```powershell
mkdir out -Force
$sources = Get-ChildItem src -Recurse -Filter *.java | ForEach-Object FullName
javac -d out $sources
java -cp out projet.App
```

**Linux / macOS**
```sh
mkdir -p out
javac -d out $(find src -name '*.java')
java -cp out projet.App
```

Le dossier `out` contient les fichiers compilés. Il peut être supprimé à tout
moment.

## Utilisation

1. Saisir le nombre de personnes du groupe.
2. Menu principal : ajouter les préférences de chaque personne (option 1),
   ajouter des relations entre deux personnes (option 2), puis terminer
   (option 3).
3. Une première solution naïve est affichée, puis le menu d'affectation
   permet d'échanger les chambres de deux personnes, d'afficher le nombre de
   personnes jalouses, ou de quitter.

## Tests

Les instructions pour lancer les tests sont dans
[`testing/README.md`](testing/README.md).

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
- Calcul du coût d'une solution (nombre de personnes jalouses)
- Affichage de l'attribution des chambres
- Menus interactifs en console

### Manquantes ou présentant des problèmes
- À ce stade du développement, les personnes sont nommées automatiquement
  (de A à Z) : le nom correspond à la lettre associée à son rang dans la liste.
  Cela pourra être modifié dans la partie 2.
- Le système gère au maximum 26 personnes. Cette limite pourra être assouplie
  selon l'évolution du projet.
