# 2D Game

Jeu de combat en 2D (Java + LibGDX) avec nos amis comme combattants.

## Lancer le jeu

Il faut un JDK 17 ou plus récent.

```
./gradlew lwjgl3:run
```

Sur Mac, l'option `-XstartOnFirstThread` est ajoutée automatiquement par la tâche `run`.

## Qualité et Hooks Git

Pour garantir la stabilité du jeu et éviter de pousser du code cassé, un hook `pre-push` est disponible dans le dossier `hooks/`. Il exécute automatiquement `./gradlew test` avant chaque push.

Pour l'activer sur votre machine (à faire une seule fois après le clonage) :

```bash
git config core.hooksPath hooks