# Fiche Combattant — Zeus

Ce document détaille la conception, la frame data, les attaques et les spécificités de **Zeus** (le Zoneur). Toutes les durées sont en **ticks** (1 tick = 1/60 s) et les distances en **pixels du monde** (GDD § 5.3).

## 1. Identité

* **Personne associé :** Martin la claque
* **Dieu :** Zeus
* **Archétype :** Zoneur (garde ses distances, faible de près)
* **Surnom :** Le Maître de la Foudre
* **Signes distinctifs :** Chevelure argentée électrique, lévitation légère lors des postures, éclairs crépitants autour des mains.

## 2. Statistiques

* **Vie :** 900 points (compensé par sa capacité à tenir l'adversaire à distance)
* **Vitesse de marche avant :** 3.5 px/tick
* **Vitesse de marche arrière :** 3 px/tick
* **Hauteur de saut :** Vitesse verticale initiale 14 px/tick, gravité 0.8 px/tick² (~36 ticks en l'air)
* **Taille réelle / en pixels :** 1m75 / 175 px de hauteur (hurtbox : 48x175 px)

## 3. Coups Normaux & Frame Data

> **Valeurs d'origine.** Depuis le réglage du 19/11 (#21, décision de Maxim), le démarrage et la récupération sont 25 % plus courts et les dégâts 20 % plus faibles. Les valeurs en jeu sont dans `assets/combattants/<dieu>/coups.properties`.

| Coup | Commande | Dém. | Actif | Récup. | Dégâts | Hitstun | Blockstun | Hitstop | Hauteur | Repoussée | Effet |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Poing debout | Poing | 5 | 3 | 10 | 35 | 13 | 9 | 6 | milieu | 25 px | rien |
| Pied debout | Pied | 9 | 4 | 18 | 70 | 16 | 12 | 8 | milieu | 40 px | rien |
| Poing accroupi | Bas + Poing | 6 | 3 | 11 | 30 | 12 | 8 | 5 | bas | 20 px | rien |
| Pied accroupi | Bas + Pied | 10 | 4 | 21 | 65 | 15 | 11 | 7 | bas | 35 px | rien |
| Poing sauté | Poing en l'air | 6 | 5 | atterrissage | 45 | 14 | 10 | 6 | haut | 30 px | rien |
| Pied sauté | Pied en l'air | 8 | 5 | atterrissage | 70 | 16 | 12 | 8 | haut | 45 px | rien |

## 4. Coups Spéciaux & Signature (est susceptible d'être modifié)

> **État au 20/11.** Le projectile (#28) et la jauge ne sont pas faits : le spécial en jeu est la cinématique du dieu (Poing léger et Poing moyen ensemble, 40 % de la vie, met à terre), la même pour tous. La signature n'existe pas encore. Cette partie reste le projet de départ.

* **Coup Spécial (Spécial seul) :** *Éclair Foudroyant*
  * **Description :** Projette une étincelle électrique rapide traversant le terrain à haute vitesse.
  * **Frame data :** Démarrage: 10 ticks, Actif: jusqu'à impact/sortie, Récupération: 22 ticks.
  * **Effet :** Projectile (1 seul à la fois). Dégâts : 50, Hitstun : 18, Blockstun : 14.
* **Coup Signature (Quart de cercle avant + Spécial) :** *Jugement de la Foudre*
  * **Condition :** Coûte 100 de jauge (jauge pleine).
  * **Description :** Libère un rayon d'énergie pur traversant toute l'arène horizontalement.
  * **Frame data :** Démarrage: 8 ticks, Actif: 15 ticks, Récupération: 30 ticks.
  * **Effet :** Rayon à haute priorité. Dégâts : 210, Hitstun : 35, Blockstun : 22.

## 5. Voix & Déclinaisons (est susceptible d'être modifié)

* **Cri d'attaque :** « Subis la foudre ! »
* **Cri de K.O. :** « La lumière... s'éteint... »
* **Phrase de victoire :** « Le ciel obéit à mon seul commandement. »
* **Couleur alternative (Joueur 2 / Miroir) :** Teinte violette / améthyste électrique.

## 6. Liste des Animations à Produire (~42 images)

1. **Neutre & Déplacements (19 images) :**
   * Idle (6 images - animation de lévitation subtile)
   * Marche avant (4 images)
   * Marche arrière (4 images)
   * Saut / Chute (3 images)
   * Accroupi (2 images)
2. **Attaques Normales (12 images) :**
   * Poing / Pied debout (4 images)
   * Poing / Pied accroupi (4 images)
   * Poing / Pied sauté (4 images)
3. **Spéciaux & Coups de Grâce (5 images) :**
   * Tir d'Éclair (2 images) + Sprite Projectile (1 image)
   * Rayon Jugement de la Foudre (2 images)
4. **Réactions & États (6 images) :**
   * Garde haute / basse (2 images)
   * Hitstun / Touché (2 images)
   * K.O. / Sol (1 image)
   * Pose de Victoire (1 image)