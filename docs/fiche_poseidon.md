# Fiche Combattant — Poséidon

Ce document détaille la conception, la frame data, les attaques et les spécificités de **Poséidon** (le Polyvalent). toutes les durées sont en **ticks** (1 tick = 1/60 s) et les distances en **pixels du monde** (GDD § 5.3).

## 1. Identité

* **Personne associé :** Theo caillou
* **Dieu :** Poséidon
* **Archétype :** Polyvalent (un peu de tout, pas de vraie faiblesse)
* **Surnom :** Le Capitaine des Mers
* **Signes distinctifs :** Barbe fournie, trident stylisé en pixel art, mouvements fluides et équilibrés.

## 2. Statistiques

* **Vie :** 1000 points
* **Vitesse de marche avant :** 4 px/tick
* **Vitesse de marche arrière :** 3 px/tick
* **Hauteur de saut :** Vitesse verticale initiale 15 px/tick, gravité 0.8 px/tick² (~38 ticks en l'air)
* **Taille réelle / en pixels :** 1m80 / 180 px de hauteur (hurtbox standard : 50x180 px)

## 3. Coups Normaux & Frame Data

> **Valeurs d'origine.** Depuis le réglage du 19/11 (#21, décision de Maxim), le démarrage et la récupération sont 25 % plus courts et les dégâts 20 % plus faibles. Les valeurs en jeu sont dans `assets/combattants/<dieu>/coups.properties`.

| Coup | Commande | Dém. | Actif | Récup. | Dégâts | Hitstun | Blockstun | Hitstop | Hauteur | Repoussée | Effet |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Poing debout | Poing | 4 | 3 | 8 | 40 | 14 | 10 | 6 | milieu | 20 px | rien |
| Pied debout | Pied | 8 | 4 | 16 | 80 | 18 | 14 | 9 | milieu | 35 px | rien |
| Poing accroupi | Bas + Poing | 5 | 3 | 9 | 35 | 13 | 9 | 6 | bas | 15 px | rien |
| Pied accroupi | Bas + Pied | 9 | 4 | 20 | 70 | 17 | 13 | 8 | bas | 30 px | rien |
| Poing sauté | Poing en l'air | 5 | 6 | atterrissage | 50 | 15 | 11 | 7 | haut | 25 px | rien |
| Pied sauté | Pied en l'air | 7 | 6 | atterrissage | 75 | 17 | 13 | 8 | haut | 40 px | rien |

## 4. Coups Spéciaux & Signature (est susceptible d'être modifié)

> **État au 20/11.** Le projectile (#28) et la jauge ne sont pas faits : le spécial en jeu est la cinématique du dieu (Poing léger et Poing moyen ensemble, 40 % de la vie, met à terre), la même pour tous. La signature n'existe pas encore. Cette partie reste le projet de départ.

* **Coup Spécial (Spécial seul) :** *Trident d'Énergie*
  * **Description :** Envoie un projectile d'eau/énergie droit devant.
  * **Frame data :** Démarrage: 12 ticks, Actif: jusqu'à impact/sortie, Récupération: 18 ticks.
  * **Effet :** Projectile (1 seul présent à la fois à l'écran). Dégâts : 60, Hitstun : 16, Blockstun : 12.
* **Coup Signature (Quart de cercle avant + Spécial) :** *Vague Ascendante*
  * **Condition :** Coûte 100 de jauge (jauge pleine).
  * **Description :** Un coup de trident ascendant qui monte en tournoyant, idéal en anti-air ou fin de combo.
  * **Frame data :** Démarrage: 6 ticks, Actif: 12 ticks, Récupération: 24 ticks (atterrissage).
  * **Effet :** Dégâts : 180, Hitstun : 30, Blockstun : 20.

## 5. Voix & Déclinaisons (est susceptible d'être modifié)

* **Cri d'attaque :** « Tremble sous les eaux ! »
* **Cri de K.O. :** « Le flot se retire... »
* **Phrase de victoire :** « L'océan reprend toujours son dû. »
* **Couleur alternative (Joueur 2 / Miroir) :** Teinte cyan / bleu azur lumineuse.

## 6. Liste des Animations à Produire (~42 images)

1. **Neutre & Déplacements (19 images) :**
   * Idle (6 images)
   * Marche avant (4 images)
   * Marche arrière (4 images)
   * Saut / Chute (3 images)
   * Accroupi (2 images)
2. **Attaques Normales (12 images) :**
   * Poing / Pied debout (4 images)
   * Poing / Pied accroupi (4 images)
   * Poing / Pied sauté (4 images)
3. **Spéciaux & Coups de Grâce (5 images) :**
   * Lancer de Trident (2 images) + Sprite Projectile (1 image)
   * Vague Ascendante (2 images)
4. **Réactions & États (6 images) :**
   * Garde haute / basse (2 images)
   * Hitstun / Touché (2 images)
   * K.O. / Sol (1 image)
   * Pose de Victoire (1 image)