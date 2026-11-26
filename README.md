# 2D Game

Jeu de combat en 2D (Java + LibGDX) avec nos amis comme combattants.

**Le Tournoi de l'Olympe** : des dieux de l'Olympe se battent en rounds, à deux joueurs sur le même clavier. Pour l'instant, le jeu compte 2 combattants : Poséidon (joueur 1) et Zeus (joueur 2). Le jeu s'ouvre sur l'écran titre ; après le match, l'écran de victoire propose une revanche ou le retour au titre.

## Lancer le jeu

Il faut un JDK 17 ou plus récent.

```
./gradlew lwjgl3:run
```

Sur Mac, l'option `-XstartOnFirstThread` est ajoutée automatiquement par la tâche `run`.

## Les touches

Les touches sont données par leur **position** sur le clavier, avec les lettres d'un clavier AZERTY (LibGDX lit la position de la touche, pas la lettre imprimée).

| Action | Joueur 1 (à gauche) | Joueur 2 (à droite) |
|---|---|---|
| Haut / saut | Z | ↑ |
| Bas / accroupi | S | ↓ |
| Gauche | Q | ← |
| Droite | D | → |
| Poing léger / moyen / fort | R / T / Y | I / O / P |
| Pied léger / moyen / fort | F / G / H | K / L / M |
| Spécial | R et T en même temps | I et O en même temps |

Pour se garder, on recule. Un double appui sur avant ou sur arrière lance un dash.

### Les menus

| Action | Clavier | Manette |
|---|---|---|
| Valider (combattre, revanche) | Entrée | A |
| Pause pendant le combat (et reprendre) | Échap | Start |
| En pause : recommencer le match | Entrée | A |
| En pause, ou à la victoire : retour au titre | Retour arrière (⌫) | B |
| Sur l'écran titre : quitter | Échap | Start |

### À la manette Xbox

Le clavier et la manette marchent en même temps. La première manette branchée joue le joueur 1, la deuxième le joueur 2 ; on peut en brancher une en cours de partie.

| Action | Manette Xbox |
|---|---|
| Déplacement, saut, accroupi | croix ou stick gauche |
| Poing léger / moyen / fort | X / Y / RB |
| Pied léger / moyen / fort | A / B / RT |
| Spécial | X et Y en même temps |

## Mode debug et éditeur de boîtes

- **F1** : affiche ou cache le mode debug (boîtes de collision, état, numéro de tick).
- **F2** (quand le mode debug est allumé) : ouvre l'éditeur de boîtes. On y trace à la souris la hitbox de chaque coup, puis Ctrl+S l'écrit dans `coups.properties` du dieu. Les touches sont expliquées dans [docs/format-combattant.md](docs/format-combattant.md).

## Documentation

| Fichier | Contenu |
|---|---|
| [docs/GDD.md](docs/GDD.md) | le Game Design Document : règles, système de combat, état d'avancement |
| [docs/design-patterns.md](docs/design-patterns.md) | la justification des patrons de conception (où, pourquoi, alternative rejetée) |
| [docs/format-combattant.md](docs/format-combattant.md) | les fichiers d'un dieu (`fiche.properties`, `coups.properties`, planches, HUD) |
| [docs/fiche_poseidon.md](docs/fiche_poseidon.md), [docs/fiche_zeus.md](docs/fiche_zeus.md) | la fiche de chaque combattant |
| [docs/uml/etats-combattant.md](docs/uml/etats-combattant.md) | le diagramme d'états du combattant |

## Tests

```
./test.sh
```

Équivalent à `./gradlew check` : lance les tests JUnit, vérifie la couverture JaCoCo du modèle
(le code de la vue, dans `combat.vue`, n'en fait pas partie), et écrit le rapport de couverture
dans `core/build/reports/jacoco/test/html/`.

## Documentation du code

La Javadoc du modèle se génère avec :

```
./gradlew :core:javadoc
```

Le rapport est écrit dans `core/build/docs/javadoc/` (à ouvrir avec `index.html`). Les patrons
de conception du projet (État, Fabrique, Observateur, Stratégie…) sont justifiés, avec leur
alternative rejetée, dans [docs/design-patterns.md](docs/design-patterns.md).

## Qualité et Hooks Git

Pour garantir la stabilité du jeu et éviter de pousser du code cassé, un hook `pre-push` est disponible dans le dossier `hooks/`. Il exécute automatiquement `./gradlew test` avant chaque push.

Pour l'activer sur votre machine (à faire une seule fois après le clonage) :

```bash
git config core.hooksPath hooks
```