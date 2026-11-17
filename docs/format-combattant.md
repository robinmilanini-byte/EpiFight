# Format d'un combattant (issue #27)

Ce document décrit les fichiers qu'il faut écrire pour ajouter un dieu au jeu.
`FabriqueCombattant` les lit et construit le combattant. On ajoute un dieu
sans toucher au code Java.

## Les fichiers

Un dossier par dieu : `assets/combattants/<dieu>/` (exemple : `assets/combattants/poseidon/`).

| Fichier | Contenu |
|---|---|
| `fiche.properties` | le nom, la vie et les vitesses (le record `Statistiques`) |
| `coups.properties` | les 18 coups normaux (le record `CoupsNormaux`) |

Format `java.util.Properties` : une ligne `cle = valeur`, `#` pour un commentaire.
Les nombres à virgule s'écrivent avec un **point** (`3.5`, pas `3,5`).
Le fichier est lu en **UTF-8** (pour les accents de `Poséidon`).

## fiche.properties

| Clé | Type | Règle | Champ de `Statistiques` | Poséidon |
|---|---|---|---|---|
| `nom` | texte | pas vide | `nom` | Poséidon |
| `vie` | entier | > 0 | `vieMax` | 1000 |
| `vitesse_avant` | nombre à virgule | > 0, en unités par tick | `vitesseAvant` | 4 |
| `vitesse_arriere` | nombre à virgule | > 0, en unités par tick | `vitesseArriere` | 3 |

Exemple :

```properties
nom = Poséidon
vie = 1000
vitesse_avant = 4
vitesse_arriere = 3
```

## coups.properties

Une ligne par coup, soit 18 lignes : 6 boutons × 3 positions.

La clé s'écrit `<bouton>.<position>` :

- bouton : `poing_leger`, `poing_moyen`, `poing_fort`, `pied_leger`, `pied_moyen`, `pied_fort` ;
- position : `debout`, `accroupi`, `saute`.

La valeur contient **13 valeurs séparées par des virgules, toujours dans cet ordre** :

| n° | Valeur | Type | Règle | Où elle va |
|---|---|---|---|---|
| 1 | démarrage | entier, en ticks | ≥ 1 | `FrameData.demarrage` |
| 2 | actif | entier, en ticks | ≥ 1 | `FrameData.actif` |
| 3 | récupération | entier, en ticks | ≥ 0 (0 pour un coup sauté) | `FrameData.recuperation` |
| 4 | dégâts | entier | ≥ 0 | `Coup.degats` |
| 5 | hitstun | entier, en ticks | ≥ 0 | `FrameData.hitstun` |
| 6 | blockstun | entier, en ticks | ≥ 0 | `FrameData.blockstun` |
| 7 | hitstop | entier, en ticks | ≥ 0 | `FrameData.hitstop` |
| 8 | recul | entier | ≥ 0 | `Coup.recul` |
| 9 | hauteur | `HAUT`, `MILIEU` ou `BAS` | une des trois | `Coup.hauteur` |
| 10 | hitbox x | nombre à virgule | distance devant le corps | `Boite.x` |
| 11 | hitbox y | nombre à virgule | hauteur au-dessus des pieds | `Boite.y` |
| 12 | hitbox largeur | nombre à virgule | > 0 | `Boite.largeur` |
| 13 | hitbox hauteur | nombre à virgule | > 0 | `Boite.hauteur` |

L'ordre est le même que dans le tableau en commentaire de `CoupsNormaux.POSEIDON`.

Exemple (les trois coups du poing léger de Poséidon) :

```properties
#                    dém act réc dégâts hitstun blockstun hitstop recul hauteur  x   y   larg haut
poing_leger.debout   = 4, 3, 8,  40, 14, 10, 6, 15, MILIEU, 30, 140, 50, 20
poing_leger.accroupi = 5, 3, 9,  35, 13, 9,  6, 15, BAS,    30, 80,  50, 20
poing_leger.saute    = 5, 6, 0,  50, 15, 11, 7, 15, HAUT,   20, 70,  50, 25
```

Les espaces autour des virgules sont ignorés.

## Erreurs

La Fabrique refuse un dieu mal écrit et lance une `IllegalArgumentException`
dont le message dit **où** est le problème :

| Problème | Exemple de message |
|---|---|
| clé absente | `fiche.properties : il manque la clé vie` |
| nombre illisible | `fiche.properties : vie n'est pas un entier : mille` |
| valeur absurde | celui de `Statistiques`, par exemple `vieMax doit être > 0 : 0` |
| coup absent | `coups.properties : il manque le coup pied_fort.saute` |
| mauvais nombre de valeurs | `coups.properties : poing_leger.debout a 12 valeurs au lieu de 13` |
| nombre illisible dans un coup | `coups.properties : poing_leger.debout (valeur n° 4) n'est pas un entier : quarante` |
| hauteur inconnue | `coups.properties : poing_leger.debout, hauteur inconnue : MILIEUX` |

## Qui lit quoi

- **La vue** (`Gdx.files.internal`) ouvre les fichiers et passe leur texte à la Fabrique.
- **La Fabrique** (modèle, sans LibGDX) transforme ce texte en `Statistiques` et en
  `CoupsNormaux`, puis en `Combattant`. On peut donc la tester sans fenêtre.
