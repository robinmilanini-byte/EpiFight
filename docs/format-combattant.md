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
| `animations.properties` | facultatif : les images clés des planches (lu par la vue, voir plus bas) |
| les 18 planches `.png` | 768×768 (3×3 images de 256×256), sauf `attente.png` en 256×256 |
| `touche_special_<adversaire>.png` | facultatif : remplace `touche_special.png` quand l'adversaire est ce dieu (exemple : `poseidon/touche_special_zeus.png`, Poséidon touché par l'éclair de Zeus) |
| `dash_avant.png`, `dash_arriere.png` | facultatifs : 3×3 images jouées une fois pendant le dash (#75). Sans elles, la marche avant accélérée (à l'envers en arrière) |
| `provocation_round.png` | facultatif : après 1 s de victoire, jouée quand le dieu gagne un **round** (`provocation.png` reste pour la fin du match). Sans elle, la victoire continue |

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

## animations.properties (facultatif)

Chaque dieu n'est pas dessiné pareil : l'image où le coup touche, ou celle où le
choc est reçu, change de place d'une planche à l'autre. Ce fichier donne ces numéros.
Il est lu par la vue (`ImagesCles`, dans `AnimationsCombattant`), pas par la Fabrique.

Les numéros comptent **à partir de 1** : 1 = la première image, 9 = la dernière
(3 × 3, lues ligne par ligne). Une clé absente, ou le fichier absent, garde la valeur
de Poséidon.

| Clé | Ce que c'est | Planche | Poséidon |
|---|---|---|---|
| `impact.poing_leger` | image où le coup touche (début de la phase active) | `poing.png` | 9 |
| `impact.poing_moyen` | idem | `poing_moyen.png` | 8 |
| `impact.poing_fort` | idem | `poing_fort.png` | 7 |
| `impact.pied_leger` | idem | `pied_leger.png` | 7 |
| `impact.pied_moyen` | idem | `pied_moyen.png` | 7 |
| `impact.pied_fort` | idem | `pied_fort.png` | 6 |
| `touche.bas` | première image du touché (le choc) | `touche_bas.png` | 4 |
| `touche.poing` | idem | `touche_poing.png` | 3 |
| `touche.pied` | idem | `touche_pied.png` | 4 |
| `touche.special` | idem | `touche_special.png` | 3 |

Exemple (Zeus) :

```properties
impact.poing_leger = 5
touche.poing = 2
```

Un numéro qui n'est pas un entier entre 1 et 9 lance une `IllegalArgumentException`,
par exemple `animations.properties : touche.bas doit être entre 1 et 9 : 0`.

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

## Cinématique du spécial (facultative)

Le coup spécial d'un dieu lance sa cinématique en plein écran, puis le coup touche.
Elle est rangée hors du dossier du combattant : `assets/cinematiques/<dieu>/`
(exemple : `assets/cinematiques/zeus/`). Sans ce dossier, on prend `assets/cinematiques/special/`.

| Fichier | Contenu |
|---|---|
| `000.jpg`, `001.jpg`… | les images, en 960×540, numérotées sans trou ; 1 image tous les 3 ticks (20 images par seconde) |
| `son.wav` | facultatif : le son, en WAV PCM 16 bits (pas le WAV « étendu ») |

Pour tirer les images d'une vidéo : 20 images par seconde, 960×540. 10 s de vidéo donnent 200 images.
