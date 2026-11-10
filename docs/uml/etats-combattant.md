# Diagramme d'états du combattant (#12)

Patron **État** : chaque état est une classe du paquet `combat.combattant` qui implémente `EtatCombattant`. À chaque tick, `Combattant.tick()` appelle `etat.tick(this)`, et l'état renvoie l'état suivant (lui-même s'il ne change pas). On n'utilise jamais de chaîne de caractères pour l'état.

```mermaid
stateDiagram-v2
    [*] --> Debout

    state "Libres au sol (EtatLibreAuSol)" as LibreAuSol {
        Debout --> Marche : avant ou arrière
        Marche --> Debout : direction relâchée (ou les deux)
        Debout --> Accroupi : bas
        Marche --> Accroupi : bas
        Accroupi --> Debout : bas relâché
        Accroupi --> Marche : bas relâché, direction tenue
    }

    Debout --> Saut : haut
    Marche --> Saut : haut (saut avant / arrière)
    Accroupi --> Saut : haut
    Saut --> Debout : atterrissage
    Saut --> AttaqueSautee : bouton
    AttaqueSautee --> Debout : atterrissage

    Debout --> Attaque : bouton
    Marche --> Attaque : bouton
    Accroupi --> Attaque : bouton (coup accroupi)
    Attaque --> Debout : fin de la récupération
    Attaque --> Accroupi : fin, coup accroupi et bas tenu

    LibreAuSol --> Garde : coup reçu en tenant arrière
    Garde --> Garde : coup reçu en tenant arrière
    Garde --> Debout : fin du blockstun
    Garde --> Accroupi : fin, garde accroupie et bas tenu

    LibreAuSol --> Touche : coup reçu
    Saut --> Touche : coup reçu (pas de garde en l'air)
    AttaqueSautee --> Touche : coup reçu
    Attaque --> Touche : coup reçu
    Garde --> Touche : coup reçu sans tenir arrière
    Touche --> Debout : fin du hitstun, au sol

    LibreAuSol --> KO : vie à 0
    Touche --> KO : vie à 0
    KO --> Debout : nouveau round

    Debout --> Victoire : fin du match (gagner())
    KO --> [*]
    Victoire --> [*]
```

## Ce que chaque état permet

| État | Se garder | Se retourner | Boîte de corps (hauteur) | Sortie |
|---|---|---|---|---|
| `Debout` | oui | oui | 200 | touches |
| `Marche` | oui | oui | 200 | touches ; avance 4 px/tick, recule 3 px/tick |
| `Accroupi` | oui | oui | 120 | touches |
| `Saut` | non | non | 150 | atterrissage (≈ 38 ticks en l'air) |
| `AttaqueSautee` | non | non | 150 | atterrissage |
| `Attaque` | non | non | 200 ou 120 | durée du coup (de 15 ticks pour le poing léger à 38 pour le pied fort) |
| `Garde` | oui | non | 200 ou 120 | fin du blockstun |
| `Touche` | non | non | 200 | fin du hitstun, une fois au sol |
| `KO` | non | non | 40 | nouveau round |
| `Victoire` | non | non | 200 | fin du match |

La largeur de la boîte de corps est de 80 px pour tous les états. Les chiffres sont dans `Physique` et dans `CoupsNormaux.POSEIDON` (provisoires, réglage en #21).

`Attaque` et `AttaqueSautee` jouent n'importe quel `Coup` (#13) : la durée et les frames actives viennent de sa `FrameData`. Le tick où le bouton est appuyé est le tick 1 du coup.

## Ordre de priorité dans un état libre au sol

1. **Bouton** (un des 6 : poing ou pied, léger, moyen ou fort) **qui vient d’être appuyé** : il faut appuyer à nouveau pour relancer un coup.
2. **Haut** tenu : saut.
3. **Bas** tenu : accroupi.
4. **Avant ou arrière** tenu : marche.
5. Sinon : debout.

## Viendra plus tard

- **Projeté** (#29) : projection subie, puis relevé ou K.O.
- **Hauteur des coups** (#13) : la garde debout se fait toucher par les coups bas, la garde accroupie par les coups sautés.
- Le **Match** (#16, #20) devra appeler `regarderVers(xAdversaire)` à chaque tick, et `subirCoup(...)` à la détection des collisions (#15).
