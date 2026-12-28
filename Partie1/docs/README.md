# Diagrammes de classes

Les diagrammes montrent les principaux attributs et méthodes, pas tous.
La classe `SolverProf`, qui n'est pas utilisée par le programme, n'y figure pas.

## 1. Modèle et algorithmes
![Modèle et algorithmes](1_modele_et_algorithmes.png)

## 2. Menus, saisie et fichiers
`Groupe` et `Solution` sont détaillées dans le premier diagramme.

![Menus et fichiers](2_menus_et_fichiers.png)

## 3. Exceptions
![Exceptions](3_exceptions.png)

## Lecture des flèches

| Flèche | Sens |
|---|---|
| trait plein, triangle vide | héritage |
| losange plein | composition : l'objet contient les autres |
| losange vide | agrégation |
| trait plein, flèche | association : l'objet est conservé en attribut |
| pointillés, flèche | dépendance : l'objet est utilisé ou créé |

Les fichiers `.mmd` sont les sources des diagrammes, au format Mermaid.
