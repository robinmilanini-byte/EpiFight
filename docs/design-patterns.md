# Les patrons de conception du projet

> Réponse au retour du pédago : « La justification des design patterns et leur compréhension
> restent à renforcer. » Ce document rassemble, pour chaque patron utilisé : **où** il se
> trouve dans le code, **pourquoi** on l'a choisi et **quelle alternative** a été rejetée.
>
> Un patron n'est pas un but : on ne l'utilise que s'il simplifie le code. Voici ceux qui
> sont réellement dans le projet ; d'autres viendront si les issues en suspens reviennent
> (la Stratégie de l'IA, #35 et #36, GDD § 8).

## La séparation modèle / vue (le fond du design)

Le projet sépare deux mondes :

- le **modèle** (`combat.moteur`, `combat.combattant`, `combat.coup`, `combat.collision`,
  `combat.inputs`) : il ne connaît **aucune classe LibGDX**. Il se compile et se teste
  sans fenêtre, en JUnit avec JaCoCo ;
- la **vue** (`combat.vue`, `combat.vue.ecrans`) : les seuls endroits où LibGDX est appelé.
  Elle lit le modèle, elle ne l'écrit qu'à travers ses méthodes.

C'est cette frontière qui a rendu possibles : la machine à états nette, les tests sans écran,
le seuil de couverture sur le modèle seul (le code « fenêtre » est exclu de JaCoCo, avec
justification dans `core/build.gradle`), et la lecture des données des dieux sans dépendre
d'un moteur. Les patrons ci-dessous en découlent.

## 1. Patron État — le combattant (`combat.combattant`)

**Où** : `EtatCombattant` (interface), implémentée par les 11 états `Debout`, `Marche`, `Accroupi`,
`Saut`, `Attaque`, `AttaqueSautee`, `Dash`, `Garde`, `Touche`, `KO`, `Victoire`.
« À terre » n'est pas un état : c'est le cas `Touche(hitstun, aTerre)` du hitstun d'un coup qui fait
tomber (le combattant est allongé et invulnérable jusqu'à la fin du hitstun).
Le diagramme complet est dans [`uml/etats-combattant.md`](uml/etats-combattant.md).

**Pourquoi** : à chaque tick, le comportement du combattant dépend entièrement de son état
(et les règles changent d'un état à l'autre : on ne se retourne pas en garde, on ne se garde
pas en l'air, la boîte de corps change…). Répartir tout cela en classes d'état :

- élimine les cascades de `if` / `switch` : chaque état écrit **son** tick et décide
  **lui-même** de la transition suivante (`etat.tick(combattant)` renvoie l'état d'après) ;
- encapsule ce qui varie par état : l'état annonce ses droits (`peutSeGarder()`,
  `peutSeRetourner()`) et sa boîte de corps, plutôt que des drapeaux éparpillés ;
- rend les tests possibles état par état (état ciblé par `SourceModifiable` : `DeplacementTest`,
  `DashTest`, `SautTest`, `CoupRecuTest`, `AttaqueTest`…), indépendants les uns des autres.

**La partie commune** (au sol et libre) : `EtatLibreAuSol` factorise `attaqueOuSaut()`,
`dash()` et `accroupiOuDash()`, qui fixent la priorité bouton > saut > accroupi > dash,
n'écrite qu'à un seul endroit pour `Debout` et `Marche`.

**Alternative rejetée** : un `enum Pose` + un grand `switch` dans `Combattant`. L'enum
existe (c'est le vocabulaire que la vue et les sons lisent), mais pas comme moteur du
comportement : le switch aurait fini à mille lignes, chaque état aurait dû lire des drapeaux
globaux, et les tests auraient dû passer par des scénarios complets plutôt que par un état ciblé.

## 2. Patron Fabrique (+ coups en données) — les dieux (`FabriqueCombattant`)

**Où** : `FabriqueCombattant`, alimenté par `assets/combattants/<dieu>/fiche.properties`
et `coups.properties` (format : [`format-combattant.md`](format-combattant.md)).

**Pourquoi** : les dieux ne diffèrent que par leurs **données** (nom, vie, vitesses, 18 coups
avec leur frame data, planches d'images). La Fabrique transforme ces fichiers en objets,
dans un seul code qui sert à tous les dieux :

- ajouter un dieu (Hermès, Arès…) ne demande **aucune ligne de Java** : des fichiers ;
- les coups restent éditables par des non développeurs, et l'**éditeur de boîtes** (#32,
  touche F2) réécrit exactement le même format : on peut retuner un coup puis recharger le jeu ;
- la Fabrique reçoit une `String`, pas un chemin : c'est la vue qui lit les fichiers avec
  LibGDX. Le modèle reste testable (`FabriqueCombattantTest` passe les textes directement),
  et une valeur fausse dans un fichier produit une erreur qui nomme le fichier, la clé et
  la valeur.

**Alternative rejetée — l'héritage `Poséidon extends Combattant`, `Zeus extends Combattant`**
(retour du pédago) : évaluée et rejetée, volontairement.

- C'est un héritage **sans polymorphisme utile** : les deux sous-classes n'auraient aucune
  méthode à redéfinir — tout ce qui change (vie, vitesses, frame data) est de la donnée, pas
  du comportement. On aurait des classes coquille vide, qui cacheraient en plus où se règle
  réellement un dieu : dans `fiche.properties`.
- Elle mélange **réglage et code** : la frame data se règle en jouant (#21). Dans un fichier,
  c'est instantané et possible pour tout le monde ; dans un `.java`, il faut recompiler.
- Les sous-classes se multiplieraient avec le roster (quatre dieux prévus) pour n'apporter
  rien que la Fabrique ne fait déjà.

Si un jour un dieu a un **comportement** inédit (par exemple une IA à part), l'héritage ou
un patron Stratégie prendra sens : on hérite quand quelque chose « varie par code », pas
quand il varie par données.

## 3. Patron Observateur — les événements du match (`combat.moteur`)

**Où** : `EcouteurMatch` (interface, méthodes par défaut vides) ; `Match#ajouterEcouteur()`.

**Pourquoi** : le match produit des événements que plusieurs acteurs veulent connaître
(« Round 1 », « Combattez ! », fin de round, fin de match…), mais le modèle **ne doit pas
connaître la vue**. L'Observateur inverse la dépendance : le match (le sujet) prévient des
écouteurs abonnés, sans savoir ce qu'ils en font.

- Les méthodes ont des **corps vides par défaut** : un écouteur n'écrit que ce qui
  l'intéresse (l'écran de combat n'écrit que `debutRound`, `debutCombat`, `finRound`,
  `finMatch` pour afficher les annonces).
- On raccroche un nouvel acteur sans toucher au modèle : les sons brancheront les leurs, et
  les suites du HUD (#38 : compteur de combos) viendront en nouvelles méthodes par défaut.

**Alternative rejetée** : la vue scrutant des valeurs chaque image (polling). Ça marche pour
la vie du HUD (qui lit bien `combattant.vie()`), mais un **événement** (le round vient de
débuter, double K.O.) ne se voit pas dans des valeurs : s'il arrive entre deux regards ou
qu'on le rate, il est perdu. On tire ce qui est un état, on pousse ce qui est un événement.

## 4. Patron Stratégie — les sources d'entrées (`SourceEntrees`)

**Où** : `SourceEntrees` (interface, une méthode `touchesAppuyees()`), implémentée par le
clavier et les manettes (`ClavierDeuxJoueurs`, `ManetteXbox`, réunies par
`SourceEntrees.reunion()`) et par `SourceModifiable`, la source des tests.

**Pourquoi** : le modèle ne doit jamais savoir **d'où** viennent les touches. Toutes les
sources donnent le même ensemble de touches abstraites (`EntreeJeu`) :

- clavier et manette marchent **en même temps** sans code spécial (#47) : la source d'un
  joueur est la réunion des siennes (`reunion()`, petit patron Composite) ;
- les tests injectent une source pilotée à la main : `SourceModifiable` appuie et relâche
  des touches pour diriger un combattant sans clavier ni fenêtre ;
- l'IA, quand elle viendra, sera une `SourceEntrees` comme les autres (GDD § 8) : elle
  n'aura **aucun** accès spécial au modèle.

**Alternative rejetée** : une lecture du clavier au cœur du modèle. Impossible ensuite de
faire jouer un script sans la vraie fenêtre, et le modèle aurait dépendu de LibGDX.

Dans les écrans, la même idée existe sous une autre forme : `CommandesMenu` est une façade
qui unifie le clavier et toutes les manettes branchées derrière trois commandes (`valider`,
`retour`, `pause`), avec `FrontMontant` qui repère l'instant de l'appui (vrai une seule
image, au moment où le bouton passe de relâché à appuyé — sinon tenir A valide en boucle).

## 5. L'horloge injectée — `BouclePasFixe`

**Où** : `BouclePasFixe(Runnable tick)` ; l'écran de combat lui passe `match::tick`.

**Pourquoi** : la conversion du temps des images en ticks de 1/60 s est une mécanique
délicate, qui n'est pas de la logique de jeu (tirelire en entiers pour ne pas perdre de
ticks, `DELTA_MAX` pour ne pas rattraper d'un coup après un gel de la machine). La garder
hors du modèle (`Match` ne sait pas qu'elle existe) et la tester seule (`BouclePasFixeTest`
lui fait jouer des deltas réels, dont des images sans tick) garde les deux côtés simples.

**Alternative rejetée** : compter « combien de ticks faut-il jouer ? » à l'intérieur de
`Match.tick()`. La logique des règles aurait été mélangée à la mécanique d'horloge, et il
n'aurait plus été possible de tester « 3 ticks pour 2 images » sans faire tourner un match.

## Ce document est vivant

Chaque nouveau patron a sa place ici : une section « où / pourquoi / alternative rejetée »,
comme les précédentes — pas un nom de patron apposé à côté d'une classe.
