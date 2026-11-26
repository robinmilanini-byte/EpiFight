# Game Design Document — v3

> Version 1 (lun. 2/11). Issue #4. Relu par : Robin (à faire).
> Version 2 (mer. 4/11). Relu par : Robin
> Version 3 (lun. 9/11). Relu par : Robin
> Version 4 (ven. 20/11). Mise à jour de l'état réel du jeu après les décisions de Maxim du 19/11 : le jeu compte **deux dieux** et les effets (#28, #29, #30) sont en suspens. Mise à jour par : Robin.
> Version 5 (jeu. 26/11). Mise à jour de l'état réel : écrans titre, pause et victoire (#37), HUD des rounds et du spécial (#38), zone spéciale, parallaxe et caméra rapprochée (#83), manettes Xbox (#47). Mise à jour par : Robin.
> Toutes les durées sont en **ticks** : 1 tick = 1/60 s. Les distances sont en **pixels du monde** (unités du modèle, pas de l'écran).
> Les valeurs marquées *provisoire* seront réglées en jouant (#21) et reportées ici.

## État d'avancement (jeu. 26/11)

Ce tableau dit où en est le jeu (relevé dans le code du dépôt). Le reste du document décrit le jeu voulu ; chaque partie indique ce qui est **fait**, **pas fait** ou **en suspens**.

| État | Contenu |
|---|---|
| **Fait** | boucle à pas fixe ; machine à états (dont le dash et l'état « à terre ») ; coups en données (`coups.properties` et `FabriqueCombattant`) ; collisions hitbox / hurtbox / pushbox ; rounds, chrono, K.O., temps écoulé, double K.O. ; garde ; gel (hitstop) ; 2 dieux jouables (Poséidon J1, Zeus J2) ; spécial en cinématique, une fois par round, avec sa zone (#38) ; écrans titre, pause et victoire, avec navigation (#37) ; HUD de combat (vie animée, portraits, rounds gagnés, spécial utilisé) ; annonces des rounds (« Round 1 », « Fight ! ») ; décor en parallaxe, caméra rapprochée qui tremble (#83) ; sons ; mode debug (F1) et éditeur de boîtes (F2) ; 2 joueurs au clavier ; manettes Xbox en plus du clavier (#47) |
| **Pas fait** | tampon et manipulations (§ 5.7) ; jauge divine et coup signature (§ 5.8) ; IA (§ 8) ; écran de sélection (décision : pas d'écran, les deux dieux sont imposés) ; compteur de combos dans le HUD |
| **En suspens** | effets ruée, projection et projectile (#28, #29, #30) ; Hermès et Arès, donc les 4 dieux (#33, #34) |

## 1. Pitch et univers

**Le Tournoi de l'Olympe** est un jeu de combat en 2D, un contre un, en rounds. Lors d'un banquet sur l'Olympe, Zeus gifle Poséidon devant tous les dieux. L'affront doit être réglé, et l'Olympe organise un tournoi où chaque dieu choisit son camp et se bat.

- **Les combattants** : 4 dieux de l'Olympe, incarnés par 4 personnes à Epitech, photographiés en costume (trident, éclair, sandales ailées…). Chaque dieu a son propre style de combat et un coup signature tiré de sa légende. **Pour l'instant, le jeu compte 2 dieux : Poséidon et Zeus** (les deux autres sont en suspens, § 6).
- **Inspirations** :

| Inspiration | Ce qu'on reprend |
|---|---|
| Mortal Kombat | personnages photographiés, projections, coup final après la victoire (Could) |
| Street Fighter | coups faibles / forts, manipulations (quart de cercle), frame data précise, jauge |
| Tekken | combats un contre un au rythme serré, personnages au style très marqué |
| Dragon Ball Z | projectiles d'énergie (la foudre de Zeus, les vagues de Poséidon) |

- **M.U.G.E.N** sert de modèle pour l'organisation : ticks, états, coups en données, boîtes par image. Ce n'est pas notre moteur : tout est écrit en Java avec LibGDX.
- **Décors** : une seule arène pour le POC, **la salle du banquet de l'Olympe**, là où la gifle a eu lieu. Ensuite (Could), un décor par dieu : le palais sous-marin de Poséidon, le sommet foudroyé de Zeus…

## 2. Modes

| Mode | Description | Priorité |
|---|---|---|
| Versus local | 2 joueurs sur le même clavier (manettes en bonus) | Must |
| Contre l'IA | Le joueur 1 contre l'ordinateur *(pas fait)* | Must (1 niveau) / Should (3 niveaux) |
| Debug | Pendant un match : boîtes, état, numéro de tick (touche F1). **Éditeur de boîtes** (touche F2 depuis le debug, #32) : on trace la hitbox d'un coup sur son image à la souris, Tab change de dieu | Must |
| Entraînement | Vie infinie, mannequin réglable, frame data et touches affichées | Could |
| Carte du tournoi | Enchaîner les combats contre les autres dieux | Could |

## 3. Contrôles

**Garde : on recule** (comme Street Fighter). Il n'y a pas de bouton de garde.

**6 boutons d'attaque** par joueur (modèle M.U.G.E.N / Street Fighter) : 3 poings (Léger, Moyen, Fort) et 3 pieds (Léger, Moyen, Fort).

Les touches sont données par leur **position physique** : LibGDX lit la position de la touche, pas la lettre imprimée.

| Action | Joueur 1 (à gauche) | Joueur 2 (à droite) |
|---|---|---|
| Haut / saut | Z (W) | ↑ |
| Bas / accroupi | S | ↓ |
| Gauche | Q (A) | ← |
| Droite | D | → |
| Poing Léger (LP) | R | I |
| Poing Moyen (MP) | T | O |
| Poing Fort (HP) | Y | P |
| Pied Léger (LK) | F | K |
| Pied Moyen (MK) | G | L |
| Pied Fort (HK) | H | M (;) |
| Spécial (provisoire, § 5.6) | R et T en même temps | I et O en même temps |

| Touche commune | Action |
|---|---|
| Échap | Pause pendant le combat ; quitter depuis le titre ; retour au titre depuis la victoire |
| Entrée | Valider dans les menus |
| F1 | Mode debug |
| F2 | Éditeur de boîtes (seulement quand le mode debug est allumé) |

- **Validation du Ghosting (#19) :** Cette disposition a été testée sur la machine de démo. En espaçant ainsi les zones (ZQSD + R/T/Y / F/G/H d'un côté et les flèches + I/O/P / K/L/M de l'autre), les conflits de matriçage (ghosting) sont évités, permettant à deux joueurs de se déplacer et d'attaquer simultanément sans touche perdue. *Mise à jour du 20/11 : ce test a été fait avec J/K/L pour les pieds du joueur 2, qui sont depuis passés sur K/L/M ; à revalider sur la machine de démo.*
- Le modèle ne connaît que des **touches abstraites** : haut, bas, gauche, droite, et les 6 types d'attaques. Le clavier, une manette et l'IA fournissent tous le même ensemble.
- Les directions sont traduites en **avant / arrière** selon l'orientation du combattant, avant d'être rangées dans le tampon.

## 4. Règles du match

| Règle | Valeur |
|---|---|
| Vie | 1000 points par défaut. Elle varie selon le dieu (§ 6) |
| Durée d'un round | 99 s, soit 5940 ticks. Le chrono affiché perd 1 toutes les 60 ticks |
| Rounds gagnants | 2 (premier à 2 points) |
| Intro de round (« Round 1… Combattez ! ») | 90 ticks : les combattants sont figés et le chrono est arrêté |
| Fin de round (après K.O. ou temps écoulé) | 240 ticks (4 s, réglage du 19/11) avant le round suivant : le gagnant fait sa victoire, puis sa provocation de round s'il en a une. La vie revient au maximum et les combattants retournent à leur place |
| Position de départ | Chacun à 150 px du centre de l'arène, face à face |

### Fin d'un round

Les règles sont vérifiées **à la fin du tick**, une fois que tout a bougé (étape « arbitre » de la boucle, § 5.1).

| Situation | Résultat du round |
|---|---|
| Un seul combattant a une vie ≤ 0 | **K.O.** : l'autre gagne le round (+1 point) |
| Les deux ont une vie ≤ 0 au même tick | **Double K.O.** : round nul, **chacun marque 1 point** |
| Chrono à 0, vies différentes | **Temps écoulé** : le plus haut **pourcentage** de vie gagne le round (+1 point) |
| Chrono à 0, pourcentages égaux | Round nul, **chacun marque 1 point** |

On compare des **pourcentages** parce que les dieux n'ont pas la même vie maximale : 600 sur 850 vaut mieux que 700 sur 1200.

### Fin du match

- Le premier à **2 points** gagne le match.
- Si les deux atteignent 2 points au même round (1–1 puis un nul), on joue un **round décisif**. Un nul n'y donne plus de point : le premier qui gagne un round gagne le match.
- Après **2 rounds décisifs nuls**, le match est déclaré **nul**. Un match dure donc au plus 5 rounds.

Exemples (à transformer en tests, #11) :

| Rounds | Score | Résultat |
|---|---|---|
| J1, J1 | 2–0 | J1 gagne |
| J1, J2, J2 | 1–2 | J2 gagne |
| J1, nul | 2–1 | J1 gagne (le nul lui donne son 2ᵉ point) |
| nul, J2 | 1–2 | J2 gagne |
| J1, J2, nul, J1 | 2–2 puis décisif | J1 gagne |
| nul, nul, nul, nul | 2–2 puis 2 décisifs nuls | match nul |

## 5. Système de combat

### 5.1 La boucle à pas fixe (#11)

Le modèle avance de **60 ticks par seconde**, quelle que soit la vitesse d'affichage. Chaque tick suit toujours le même ordre :

1. Chaque combattant lit ses touches et remplit son tampon. Il le fait **aussi pendant le gel**.
2. Si le jeu est gelé (hitstop), on décompte le gel et le tick s'arrête là.
3. Chaque combattant joue son tick : son état décide de la suite.
4. Collisions : hitbox contre hurtbox, puis pushbox contre pushbox.
5. Les projectiles avancent *(en suspens avec #28 : l'étape est prévue dans `Match`, mais rien ne s'y passe)*.
6. L'arbitre vérifie les règles du § 4 et prévient les écouteurs (HUD, sons).

### 5.2 Déplacements

| Valeur (référence : Poséidon, *provisoire*) | |
|---|---|
| Marche avant | 4 px/tick |
| Marche arrière | 3 px/tick |
| Saut | vitesse verticale initiale 15 px/tick, gravité 0,8 px/tick², environ 38 ticks en l'air |
| Saut avant / arrière | même saut, vitesse horizontale ±4 px/tick, fixée au départ du saut |
| Dash avant | 2 appuis sur avant en 12 ticks au plus ; 18 ticks à 9 px/tick (environ 160 px) |
| Dash arrière | 2 appuis sur arrière en 12 ticks au plus ; 15 ticks à 8 px/tick (120 px) |
| Largeur de l'arène | 1600 px, avec des murs aux deux bords |
| Écart maximal entre les combattants | 800 px : celui qui recule au-delà est retenu, l'autre ne bouge pas (#83). La caméra est rapprochée (zoom 0,7, vue de 1120 px) et les deux restent à l'écran |

- Il n'y a ni double saut, ni course, ni contrôle en l'air.
- **Dash** (#75, décision de Maxim du 19/11) : seulement depuis debout ou la marche (ni accroupi, ni en l'air). Pendant le dash, le combattant ne peut ni attaquer, ni se garder, ni se retourner. Une autre direction horizontale entre les deux appuis annule le dash.
- Les pushbox empêchent les combattants de se traverser. Celui qui avance pousse l'autre à la moitié de sa vitesse.
- Au sol, et hors coup ou hitstun, un combattant **se retourne automatiquement** vers l'adversaire.

### 5.3 Les coups (#13)

Un coup est **une donnée, pas une classe** : un même code lit les fiches de tous les dieux.

| Champ | Sens |
|---|---|
| démarrage | ticks avant que la hitbox apparaisse |
| actif | ticks pendant lesquels la hitbox peut toucher |
| récupération | ticks après l'actif, pendant lesquels le combattant ne peut rien faire |
| dégâts | points de vie retirés |
| hitstun | ticks pendant lesquels l'adversaire touché ne peut pas agir |
| blockstun | ticks pendant lesquels l'adversaire en garde ne peut pas agir |
| hitstop | ticks de gel des deux combattants à l'impact |
| hauteur | **haut**, **milieu** ou **bas** (§ 5.4) |
| repoussée | distance dont l'adversaire est repoussé (touché ou en garde) |
| effet | rien, ruée, projection ou projectile (§ 5.6) *(en suspens : cette valeur n'existe pas dans `coups.properties`, qui a 13 valeurs par coup)* |

- Une hitbox ne touche **qu'une fois** par coup.
- Si les deux combattants se touchent **au même tick**, les deux coups passent : chacun subit ses dégâts et son hitstun. C'est un échange.
- Un coup dans le vide va jusqu'au bout de sa récupération.

Frame data de référence de **Poséidon**, le polyvalent (*provisoire*, à remplacer par les fiches de Robin, #5) :

| Coup | Commande | Dém. | Actif | Récup. | Dégâts | Hitstun | Blockstun | Hitstop | Hauteur |
|---|---|---|---|---|---|---|---|---|---|
| Poing debout | Poing | 4 | 3 | 8 | 40 | 14 | 10 | 6 | milieu |
| Pied debout | Pied | 8 | 4 | 16 | 80 | 18 | 14 | 9 | milieu |
| Poing accroupi | Bas + Poing | 5 | 3 | 9 | 35 | 13 | 9 | 6 | bas |
| Pied accroupi | Bas + Pied | 9 | 4 | 20 | 70 | 17 | 13 | 8 | bas |
| Poing sauté | Poing en l'air | 5 | 6 | jusqu'à l'atterrissage | 50 | 15 | 11 | 7 | haut |
| Pied sauté | Pied en l'air | 7 | 6 | jusqu'à l'atterrissage | 75 | 17 | 13 | 8 | haut |

Un coup rapide fait moins mal qu'un coup lent. Un coup qui touche laisse un avantage (hitstun > actif restant + récupération) : c'est ce qui permet les combos.

**Réglage du 19/11 (#21, décision de Maxim)** : démarrage et récupération de tous les coups des deux dieux **25 % plus courts** (arrondis, minimum 1), et **dégâts 20 % plus faibles**. Les chiffres de référence sont ceux des fichiers `assets/combattants/<dieu>/coups.properties` ; le tableau ci-dessus garde les valeurs d'origine.

### 5.4 Garde

- Un combattant **se met en garde** quand il tient **arrière** au moment où une hitbox le touche, s'il est au sol et libre (debout, en marche ou accroupi : ni en coup, ni en hitstun).
- Garde **debout** (arrière) : bloque les coups **hauts** et **milieu**, et se fait toucher par les coups **bas**.
- Garde **accroupie** (bas-arrière) : bloque les coups **bas** et **milieu**, et se fait toucher par les coups **hauts** (sautés).
- En garde : **aucun dégât** en v1, blockstun, repoussée.
- Pas de garde en l'air.

### 5.5 Combos et gel

- Le **hitstop** gèle les deux combattants à l'impact. Le tampon continue de se remplir : on peut taper la manipulation suivante pendant le gel.
- Un **combo** est une suite de coups qui touchent alors que l'adversaire est encore en hitstun. Le HUD compte les coups à partir de 2.
- **Annulation** (Should) : un coup normal qui touche ou est bloqué peut être annulé en coup spécial pendant son actif ou son hitstop.
- Il n'y a pas de réduction des dégâts en combo en v1.

### 5.6 Coups spéciaux, projections, projectiles

- **Spécial seul** (ce qui existe aujourd'hui, *provisoire*) : le même code pour tous les dieux. On appuie sur **Poing léger et Poing moyen en même temps** (le bouton Spécial a été retiré, #63). Le combattant fait son animation de préparation, la **cinématique du dieu** passe en plein écran (voir `format-combattant.md`), puis le coup touche : il retire **40 % de la vie max** de l'adversaire. Les personnes peuvent le sortir sans connaître les manipulations.
- **Une seule fois par round** (#38) : après le spécial, les touches ne donnent plus rien jusqu'au round suivant. Le HUD affiche un rond « spécial utilisé » sous la barre de vie.
- **La zone spéciale** (#38) : pendant l'animation de préparation, un demi-cercle transparent se déploie autour du lanceur, jusqu'au rayon **300 px** (`Physique.RAYON_SPECIAL`). Si l'adversaire n'est plus dans la zone au bout de l'animation, le spécial est **raté** (annonce « spécial raté ! » et rien ne se passe).
- **Le spécial met à terre** (#21, décision de Maxim du 19/11) : 120 ticks de hitstun, 60 de chute puis 60 au sol. À terre, le combattant est **invulnérable** : les coups passent sans le toucher.
- **Quart de cercle avant + Spécial** (bas, bas-avant, avant, Spécial) : le **coup signature**. Il coûte la **jauge divine pleine**. *Pas fait : il manque le tampon et la jauge.*
- **Poséidon**, le polyvalent, a en plus les manipulations classiques sur Poing (quart de cercle + Poing, avant-bas-bas-avant + Poing). C'est le combattant de référence pour le tampon. *Pas fait (§ 5.7).*
- **Effets propres à chaque dieu** : *en suspens, #28, #29 et #30 sont mises en suspens depuis le 20/11 (les fichiers vides d'attente du paquet `combat.coup.effet` ont été retirés du dépôt ; à restaurer depuis l'historique git si les effets reviennent).* Leur conception reste ci-dessous :
  - **Projection** (le costaud, #29) : très courte portée (60 px), **ignore la garde**. Elle ne marche pas sur un adversaire en l'air, en hitstun ou en blockstun. Ratée, elle laisse une longue récupération.
  - **Projectile** (Zeus et Poséidon, #28) : une nouvelle entité avec sa propre hitbox, sa vitesse et sa durée. Un seul projectile par combattant à la fois. Deux projectiles qui se touchent s'annulent (Should).
  - **Ruée** (le rapide, #30) : le combattant avance pendant l'actif du coup.

### 5.7 Manipulations et tampon (#14)

*Pas fait (20/11) : le combattant ne lit que les touches directes. `InputBuffer` et `MoveMatcher` (paquet `combat.inputs`) existent avec leurs tests, mais il ne les utilise pas. Les règles ci-dessous sont celles visées.*

| Règle | Valeur |
|---|---|
| Historique du tampon | 30 ticks, uniquement les touches **appuyées** (pas maintenues) |
| Délai max d'un quart de cercle + bouton | 15 ticks entre la première direction et le bouton |
| Priorité de reconnaissance | signature > spéciaux à manipulation > Spécial seul > coups normaux |
| Après un coup reconnu | le tampon est vidé |
| Anti-« spécial accidentel » | la **dernière direction** du motif doit être **encore tenue** au moment du bouton |

### 5.8 Jauge divine

*Pas faite (20/11) : elle fait partie de ce qui reste de #38.*

| Événement | Jauge |
|---|---|
| Mon coup touche | +6 |
| Mon coup est bloqué | +3 |
| Je suis touché | +8 |
| Coup signature | −100 (il faut la jauge pleine) |

La jauge va de 0 à 100. Elle est **conservée d'un round à l'autre** et remise à 0 au début du match.

## 6. Le roster : les dieux de l'Olympe

Zeus et Poséidon, les deux rivaux, sont obligatoires. Les deux autres places sont des **propositions** à valider avec les amis. Chaque ami incarne le dieu dont l'archétype lui ressemble le plus. Les fiches complètes sont dans la partie docs. (#5, Robin) : surnom de la personne, signes distinctifs, stats, taille, coups, frame data, voix, couleur alternative.

**État au 20/11 : le jeu compte 2 dieux, Poséidon (J1) et Zeus (J2).** Il n'y a pas d'écran de sélection (décision de Maxim) : les deux dieux sont écrits dans `JeuCombat` et `FightScreen.DOSSIERS`. Hermès et Arès sont **en suspens** : ils n'ont ni fiche ni planches.

| Dieu | Archétype | Style | Vie | Marche avant | Coup spécial | Coup signature (exemple) |
|---|---|---|---|---|---|---|
| **Poséidon** | Polyvalent | un peu de tout, pas de vraie faiblesse | 1000 | 4 | vague (projectile) | coup de trident qui monte |
| **Zeus** | Zoneur | garde ses distances, faible de près | 900 | 3,5 | éclair (projectile) | foudre de l'Olympe (rayon) |
| **Hermès** (proposition, en suspens) | Rapide | attaque sans arrêt, coups courts | 850 | 5 | ruée des sandales ailées | ruée en plusieurs coups |
| **Arès** (proposition, en suspens) | Costaud | encaisse, lent | 1200 | 3 | projection | grande projection |

*La colonne « Coup spécial » est le projet de départ. En jeu, le spécial est la cinématique du § 5.6.*

- Le **premier combattant développé en entier** est Poséidon, le polyvalent : il utilise toutes les mécaniques de base. Les trois autres ajoutent chacun une nouveauté (projectile, ruée, projection), **en suspens avec #28, #29 et #30**.
- Une personne plus grande a une hurtbox plus grande et se fait donc toucher plus facilement. On compense par la vie ou la portée, au cas par cas dans la fiche.
- Miroir (même dieu des deux côtés) : le joueur 2 prend la **couleur alternative** (teinte du SpriteBatch).
- Les accessoires (trident, éclair, sandales, casque…) se préparent pour la séance photo (#22).
- Pas de données personnelles dans le jeu ni dans le dépôt : **un surnom suffit**. Les accords écrits sont notés dans le README (#3).

## 7. États du combattant (#12)

Chaque état décide de ce que le combattant peut faire et de sa boîte de corps (patron État). Le diagramme complet est dans `docs/uml/etats-combattant.md` (#41).

```mermaid
stateDiagram-v2
    [*] --> Debout
    Debout --> Marche : avant / arrière
    Marche --> Debout : relâché
    Debout --> Accroupi : bas
    Accroupi --> Debout : bas relâché
    Debout --> Saut : haut
    Marche --> Saut : haut
    Saut --> Debout : atterrissage
    Debout --> Attaque : bouton
    Marche --> Attaque : bouton
    Accroupi --> Attaque : bouton
    Saut --> AttaqueSautee : bouton
    AttaqueSautee --> Debout : atterrissage
    Attaque --> Debout : fin de récupération
    Debout --> Garde : touché en tenant arrière
    Marche --> Garde : touché en tenant arrière
    Accroupi --> Garde : touché en tenant bas-arrière
    Garde --> Debout : fin du blockstun
    Debout --> Touche : touché
    Marche --> Touche : touché
    Accroupi --> Touche : touché
    Attaque --> Touche : touché
    Saut --> Touche : touché
    Touche --> Debout : fin du hitstun (à terre : invulnérable jusqu'au bout)
    Touche --> KO : vie ≤ 0
    Debout --> Dash : double appui avant ou arrière
    Marche --> Dash : double appui avant ou arrière
    Dash --> Debout : fin du dash
    Debout --> Victoire : fin du match
    KO --> [*]
    Victoire --> [*]
```

## 8. IA (#35, #36)

*Pas fait (20/11) : aucun fichier d'IA dans le dépôt (les fichiers vides d'attente ont été retirés ; à restaurer depuis l'historique git).*

- L'IA ne triche pas : elle **appuie sur les mêmes touches abstraites** qu'un joueur et passe par le même tampon.
- **Patron Stratégie** : chaque style est une stratégie. **Patron de méthode** : l'ordre est commun à tous les styles (lire la situation → choisir une intention → produire les touches).

| Style | Comportement |
|---|---|
| Agressif | avance, attaque dès qu'il est à portée, enchaîne |
| Défensif | attend, garde quand un coup arrive, punit les coups ratés |
| À distance (Could) | garde ses distances, envoie des projectiles |

| Niveau | Temps de réaction | Erreurs |
|---|---|---|
| Facile | 30 ticks | se trompe souvent, ne garde qu'une fois sur 3 |
| Normal | 15 ticks | garde une fois sur 2 |
| Difficile | 6 ticks | garde presque toujours, punit |

Les niveaux sont équilibrés en faisant jouer l'IA contre l'IA sans fenêtre (#36).

## 9. Écrans et HUD (#37, #38)

Écrans : **Titre → Combat ⇄ Pause → Victoire**, puis retour au titre. Chaque écran est un `Screen` LibGDX (patron État) ; les écrans ne se connaissent pas entre eux, ils demandent leur destination à l'interface `NavigationEcrans`, implémentée par `JeuCombat`.

*État au 26/11 : les écrans titre, combat, pause et victoire sont faits (#37). Il n'y a **pas** d'écran de sélection (décision de Maxim) : le jeu propose toujours Poséidon (J1) contre Zeus (J2).*

- **Titre** : « LE COMBAT DE L'OLYMPE », les portraits des deux dieux et l'invitation à combattre ; Entrée ou A lance le combat, Échap ou Start quitte.
- **Pause** (Échap ou Start en combat) : Reprendre (Échap/Start), Recommencer le match (Entrée/A), Retour au titre (⌫/B). Pas de pause pendant le spécial ni après la fin du match.
- **Victoire** : le portrait et le nom du gagnant (ou « match nul ») ; Entrée ou A relance un combat (revanche), ⌫/B, Échap ou Start ramène au titre.

Croquis du HUD pendant un combat :

```
┌──────────────────────────────────────────────────────────────────────┐
│ [portrait] ZEUS                  99              POSÉIDON [portrait] │
│ ████████████████▒▒▒░░░░░    ●○         ○○    ░░░░████████████████████│
│ jauge ▰▰▰▰▱▱▱▱▱▱                                   ▱▱▱▱▱▱▰▰▰▰ jauge  │
│                                                                      │
│   3 COUPS !                                                          │
│                                                                      │
│              [J1]                         [J2]                       │
│ ════════════════════════════════════════════════════════════════════ │
└──────────────────────────────────────────────────────────────────────┘
  ████ vie   ▒▒▒ vie perdue qui s'efface lentement   ●○ rounds gagnés
```

*La jauge et le compteur « N COUPS ! » ne sont pas faits ; pas d'écran de sélection (décision).*

Le HUD est fait (#38) : barres de vie **animées** (la vie descend en douceur, la vie perdue reste en rouge puis s'efface, la barre et le portrait tremblent et rougissent quand on est touché, clignotement sous 25 % de vie, portrait gris au K.O.), portraits des dieux ; sous chaque barre, côté centre, **2 ronds** pour les rounds gagnés et un **rond de spécial** qui s'éteint quand le spécial du round est utilisé. Le chrono et les annonces (« Round 1 », « Fight ! », « … gagne le round ») sont dessinés au centre de l'arène. Il reste : la jauge divine et le compteur de combos.

- Les annonces des rounds viennent d'un **écouteur du match** (patron Observateur, `EcouteurMatch`) ; le HUD, lui, est mis à jour à chaque image avec l'état du modèle.
- Le HUD et les sons restent à brancher sur les événements « coup touché », « K.O. »… de l'Observateur.
- Effets : le **tremblement de la caméra** est fait (#83) sur les coups moyens, forts et le spécial ; restent le flash blanc sur le combattant touché (Should) et la voix des personnes.

## 10. Périmètre (MoSCoW)

| | Contenu |
|---|---|
| **Must** | boucle à pas fixe ; machine à états ; coups en données (frame data, hitstun, blockstun, hitstop) ; tampon et manipulations ; collisions hitbox / hurtbox / pushbox ; rounds, chrono, K.O., temps écoulé, double K.O. ; garde par recul haute / basse ; 2 dieux jouables, Poséidon et Zeus (les 4 dieux avec effets ruée, projection et projectile, plus un coup signature, sont en suspens) ; IA avec 2 styles ; écrans titre, sélection, combat, pause et victoire ; HUD complet ; mode debug ; 2 joueurs au clavier ; tests JUnit, couverture JaCoCo ≥ 80 % du modèle, Javadoc, UML, README |
| **Should** | 3 niveaux d'IA ; sons et voix des personnes ; flash et tremblement ; annulation normal → spécial ; projectiles qui s'annulent ; éditeur de boîtes dans le debug (fait, #32) ; CI GitHub Actions ; réglage de la frame data en jouant |
| **Could** | manettes ; mode entraînement complet ; IA « à distance » ; coup final après la victoire (façon MK) ; transformation façon DBZ ; foudre et vagues qui se rencontrent ; carte du tournoi ; un décor par dieu |
| **Won't** (pour ce POC) | jeu en ligne ; plus de 4 combattants ; mode histoire ; combat aérien (garde en l'air, juggles) ; réduction des dégâts en combo ; dégâts en garde ; menus Scene2D ; atlas généré par Gradle (#26 fermée le 20/11 : les planches PixelLab arrivent déjà assemblées, et l'atlas n'apporte rien pour deux combattants) |

## 11. Questions ouvertes

- Les deux autres dieux (Hermès et Arès, ou d'autres : Hadès, Athéna, Héphaïstos…) sont **en suspens**. Les reprend-on après le jalon, et quelle personne incarne quel dieu ? (#5, avec les amis)
- Les effets ruée, projection et projectile (#28, #29, #30) : reprise après le jalon, ou abandon ?
- Les touches résistent-elles au ghosting sur la machine de la démo, avec les pieds du joueur 2 sur K, L et M ? (#19)
- Quels décors après le POC ?
