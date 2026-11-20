# Animations de Poséidon : prompts PixelLab

Ce document sert pour l'issue #23 (essai du pipeline), puis pour la #31 (animations dans la vue). Il liste **toutes les animations** de Poséidon, d'après les coups qui existent dans le code (`CoupsNormaux.POSEIDON` : 6 boutons × debout / accroupi / sauté) et d'après `docs/fiche_poseidon.md`. Pour chacune, il donne :

- le **prompt** à coller dans PixelLab (en anglais, PixelLab le comprend mieux) ;
- le **nombre d'images** ;
- la **durée de chaque image en ticks** (1 tick = 1/60 s), qui servira dans la #31.

## 1. Règles communes

- **Image de référence** : `sprites/poseidon/base.png` (256 × 256, Poséidon à mains nues, en garde). Il y a deux exceptions :
  - pour les **coups accroupis**, la référence est la dernière image de l'accroupi (`accroupi_3.png`) ;
  - pour les **coups sautés**, c'est l'image du sommet du saut (`saut_6.png`).
- **Même toile de 256 × 256** pour toutes ses images. On ne redimensionne jamais : l'échelle se fait dans le jeu.
- **De profil, tourné vers la droite.** Le jeu fait le miroir pour regarder à gauche.
- **Sur place** : le dessin ne se déplace pas dans la toile, c'est le modèle qui le fait avancer.
- **Fond transparent**, et **les pieds sur la même ligne** (sauf en l'air).
- **Pas d'arme en main** : il se bat à mains nues. Le trident n'apparaît, fait d'eau, que dans la victoire et les spéciaux.
- **L'eau grandit avec la puissance** : léger = quelques gouttes ; moyen = une éclaboussure ; fort = l'eau se rassemble pendant l'élan, puis une grosse gerbe à l'impact.
- **Nommage** (#26) : `sprites/poseidon/<animation>_<n>.png`. Attention : PixelLab compte à partir de 1, les fichiers à partir de 0. La « Frame 1 » de PixelLab devient donc `_0.png`.

## 2. Les images d'un coup suivent sa frame data

Un coup a 3 phases : **démarrage**, **actif** (il peut toucher) et **récupération**. On répartit les images sur ces phases, à environ **2 ticks par image** (30 images par seconde). **L'impact s'affiche donc exactement pendant que la hitbox est active.**

Exemple, le poing léger (4 / 3 / 8 = 15 ticks), en 8 images :

| Images | Phase | Durées (ticks) |
|---|---|---|
| 1-2 | démarrage (4) | 2, 2 |
| 3-4 | **actif** (3) : impact | 2, 1 |
| 5-8 | récupération (8) | 2, 2, 2, 2 |

Pour les **coups sautés**, il n'y a pas de récupération : la dernière image est **tenue jusqu'à l'atterrissage**.

## 3. Récapitulatif

| Animation | Images | Durées (ticks) | Priorité |
|---|---|---|---|
| `attente` | 12 | 4 chacune, boucle de 48 | Must |
| `marche_avant` | 8 | 3 chacune, boucle de 24 (en lévitation) | Must |
| `marche_arriere` | 8 | 4 chacune, boucle de 32 (en lévitation ; ou `marche_avant` jouée à l'envers) | Must |
| `accroupi` | 4 | 1, 1, 1, puis la 4 tenue | Must |
| `saut` | 12 | 3 chacune, la 12 tenue jusqu'au sol | Must |
| `garde_debout`, `garde_accroupie` | 4 | 2, 3, puis 3-4 en alternance (4 ticks) jusqu'à la fin du blockstun | Must |
| `touche` | 8 | étirées sur le hitstun du coup reçu (environ 2 chacune) | Must |
| `ko` | 12 | 3 chacune, la 12 tenue | Must |
| `victoire` | 12 | 4 chacune ; 1-6 une fois, puis 7-12 en boucle | Must |
| `poing_leger` | 8 | 2,2 \| 2,1 \| 2,2,2,2 | Must |
| `poing_moyen` | 12 | 2,2,2 \| 2,1 \| 2,2,2,2,2,1,1 | Should |
| `poing_fort` | 16 | 2,2,2,2,1 \| 2,2 \| 2 × 9 | Should |
| `pied_leger` | 8 | 3,2 \| 2,1 \| 3,3,2,2 | Should |
| `pied_moyen` | 12 | 2,2,2,2 \| 2,2 \| 3,3,3,3,2,2 | Must |
| `pied_fort` | 16 | 3,2,2,2,2 \| 3,2 \| 3,3,3,3,2,2,2,2,2 | Should |
| `poing_leger_accroupi` | 8 | 3,2 \| 2,1 \| 3,2,2,2 | Should |
| `poing_moyen_accroupi` | 12 | 3,2,2 \| 2,1 \| 2,2,2,2,2,2,1 | Should |
| `poing_fort_accroupi` | 16 | 2 × 5 \| 2,2 \| 3,3,2,2,2,2,2,2,2 | Should |
| `pied_leger_accroupi` | 8 | 3,2 \| 2,1 \| 3,3,3,2 | Should |
| `pied_moyen_accroupi` | 12 | 3,2,2,2 \| 2,2 \| 4,4,3,3,3,3 | Should |
| `pied_fort_accroupi` | 16 | 3,3,2,2,2 \| 3,2 \| 3,3,3,3,3,3,3,2,2 | Should |
| `poing_leger_saute` | 8 | 3,2 \| 2,2,2 \| 3,3, puis tenue | Should |
| `poing_moyen_saute` | 8 | 2,2,2 \| 2,2,2 \| 3, puis tenue | Should |
| `poing_fort_saute` | 8 | 2,2,2,2 \| 2,2,2 \| tenue | Should |
| `pied_leger_saute` | 8 | 3,2 \| 2,2,2 \| 3,3, puis tenue | Should |
| `pied_moyen_saute` | 8 | 3,2,2 \| 2,2,2 \| 3, puis tenue | Should |
| `pied_fort_saute` | 8 | 3,2,2,2 \| 2,2,2 \| tenue | Should |
| `trident_energie` | 12 | 2 × 6 \| 3 × 6 (le projectile part à l'image 7) | Could |
| `projectile_eau` | 8 | 3 chacune, en boucle | Could |
| `vague_ascendante` | 16 | 2,2,2 \| 2 × 6 \| 4,4,4,3,3,3,3 | Could |

Les durées sont écrites dans l'ordre « démarrage | actif | récupération ». Leur somme est égale à la durée du coup dans `CoupsNormaux`.

## 4. Les prompts

Chaque prompt est complet : il suffit de le copier-coller.

### États

**1. Attente** (`attente`) : 12 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, feet on the same ground line, no camera movement. Idle fighting stance, fists up, breathing, cape moving slightly. 12 frames, cyclic animation. Frame 1: exactly the reference pose. Frames 2-6: breathing in, chest rising, shoulders lifting slightly. Frame 7: top of the breath. Frames 8-12: breathing out, slowly back down, frame 12 leads smoothly into frame 1. Feet never move.
```

**2. Marche avant** (`marche_avant`) : 8 images, en lévitation
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, no camera movement. Water effects stay inside the canvas and never cover his face. Levitating glide forward toward the right, in place, the character stays centered in the canvas. Divine levitation: he floats about 10 pixels above the ground at a constant height, his feet never touch the ground, a swirling disc of sea water spins under his feet, the ground shadow stays on the ground below him. Fighting stance, fists up, body leaning slightly forward, cape flowing backward. 8 frames, cyclic animation. Frame 1: floating fighting stance. Frames 2-3: gliding forward, the front leg drifts forward, the back leg trails behind, cape flowing back. Frame 4: legs apart, gentle bob down of 1-2 pixels. Frames 5-6: the back leg drifts forward to rejoin the front leg, the water disc swirls. Frame 7: gentle bob up of 1-2 pixels. Frame 8: back to the floating fighting stance, leads smoothly into frame 1.
```

**3. Marche arrière** (`marche_arriere`) : 8 images, en lévitation. Facultatif : on peut aussi jouer la marche avant à l'envers.
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, no camera movement. Water effects stay inside the canvas and never cover his face. Levitating glide backward toward the left, in place, the character stays centered in the canvas and keeps facing right. Divine levitation: he floats about 10 pixels above the ground at a constant height, his feet never touch the ground, a swirling disc of sea water spins under his feet, the ground shadow stays on the ground below him. Fighting stance, fists up, body leaning slightly back, cape flowing forward. 8 frames, cyclic animation. Frame 1: floating fighting stance. Frames 2-3: gliding backward, the back leg drifts backward, the front leg follows, cape flowing forward. Frame 4: legs apart, gentle bob down of 1-2 pixels. Frames 5-6: the front leg drifts back to rejoin the back leg, the water disc swirls. Frame 7: gentle bob up of 1-2 pixels. Frame 8: back to the floating fighting stance, leads smoothly into frame 1.
```

**4. Accroupi** (`accroupi`) : 4 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, feet on the same ground line, no camera movement. Going from the fighting stance down to a low crouch, fists up. 4 frames. Frame 1: knees starting to bend. Frame 2: halfway down. Frame 3: almost fully crouched. Frame 4: fully crouched, guard up, this pose is held.
```

**5. Saut** (`saut`) : 12 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, no camera movement. Water effects stay inside the canvas and never cover his face. Jumping straight up and falling back, the character stays inside the canvas. 12 frames. Frames 1-2: pushing off the ground, knees bent, a burst of water splashing below his feet. Frames 3-5: rising, knees tucked, droplets falling below him. Frames 6-7: at the top of the jump, cape floating. Frames 8-10: falling, legs extending downward, cape lifting up. Frames 11-12: legs extended, ready to land, a few droplets around his feet.
```

**6. Garde debout** (`garde_debout`) : 4 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, feet on the same ground line, no camera movement. Blocking while standing. 4 frames. Frame 1: forearms snapping up, crossed in front of the face. Frame 2: absorbing the hit, body pushed back slightly. Frames 3-4: holding the guard firmly, tiny breathing movement between the two.
```

**7. Garde accroupie** (`garde_accroupie`) : 4 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, feet on the same ground line, no camera movement. Blocking while crouching low. 4 frames. Frame 1: crouched, forearms snapping up, crossed low in front of him. Frame 2: absorbing the hit, body pushed back slightly. Frames 3-4: holding the low guard firmly, tiny breathing movement between the two.
```

**8. Touché** (`touche`) : 8 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, feet on the same ground line, no camera movement. Getting hit in the face. 8 frames. Frames 1-2: impact, head snapping back, eyes shut. Frames 3-5: body recoiling backward, arms thrown out. Frames 6-8: regaining balance, back to the fighting stance at frame 8.
```

**9. K.O.** (`ko`) : 12 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, no camera movement. Knocked out, the character stays inside the canvas. 12 frames. Frames 1-3: hit hard, losing balance, head thrown back. Frames 4-7: falling backward. Frames 8-9: his back hits the ground. Frames 10-11: small bounce. Frame 12: lying still on his back on the ground, this pose is held.
```

**10. Victoire** (`victoire`) : 12 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, feet on the same ground line, no camera movement. Water effects stay inside the canvas and never cover his face. Victory. 12 frames. Frames 1-3: standing up straight, raising his fist to the sky. Frames 4-6: water swirls up around his hand and forms a golden trident made of water. Frames 7-12: holding the trident high, water swirling around him; frames 7 to 12 loop, frame 12 leads smoothly into frame 7.
```

### Coups debout

**11. Poing léger** (`poing_leger`) : 8 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, feet on the same ground line, no camera movement. Water effects stay inside the canvas and never cover his face. Fast jab with the front fist at head height, short and quick. 8 frames. Frames 1-2: wind-up, front fist pulling back slightly. Frames 3-4: impact, arm fully extended, a few small water droplets spraying from the fist. Frames 5-8: arm pulling back, droplets fading, frame 8 is exactly the fighting stance.
```

**12. Poing moyen** (`poing_moyen`) : 12 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, feet on the same ground line, no camera movement. Water effects stay inside the canvas and never cover his face. Strong straight punch with the front fist at chest height, shoulder turning. 12 frames. Frames 1-3: wind-up, shoulder pulling back. Frames 4-5: impact, arm fully extended, a medium water splash bursting from the fist. Frames 6-12: arm pulling back, splash fading, frame 12 is exactly the fighting stance.
```

**13. Poing fort** (`poing_fort`) : 16 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, feet on the same ground line, no camera movement. Water effects stay inside the canvas and never cover his face. Heavy hook punch, whole body turning, fist at head height. 16 frames. Frames 1-5: big wind-up, body twisting back, water gathering around the fist. Frames 6-7: impact, fist at full reach, a large powerful burst of water exploding forward. Frames 8-16: slowly recovering back to guard, water falling down and fading, frame 16 is exactly the fighting stance.
```

**14. Pied léger** (`pied_leger`) : 8 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, feet on the same ground line, no camera movement. Water effects stay inside the canvas and never cover his face. Quick low front kick at knee height. 8 frames. Frames 1-2: front knee lifting. Frames 3-4: impact, leg fully extended, a few small water droplets spraying from the foot. Frames 5-8: leg pulling back and foot landing, droplets fading, frame 8 is exactly the fighting stance.
```

**15. Pied moyen** (`pied_moyen`) : 12 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, feet on the same ground line, no camera movement. Water effects stay inside the canvas and never cover his face. Front kick to the stomach. 12 frames. Frames 1-4: front knee lifting high. Frames 5-6: impact, leg fully extended at stomach height, a medium water splash bursting from the foot. Frames 7-12: leg pulling back and foot landing, splash fading, frame 12 is exactly the fighting stance.
```

**16. Pied fort** (`pied_fort`) : 16 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, feet on the same ground line, no camera movement. Water effects stay inside the canvas and never cover his face. Powerful high roundhouse kick at head height. 16 frames. Frames 1-5: body turning, knee rising, water swirling around the leg. Frames 6-7: impact, leg fully extended at head height, a large powerful arc of water following the kick. Frames 8-16: leg coming down and body turning back, water falling and fading, frame 16 is exactly the fighting stance.
```

### Coups accroupis (image de référence : `accroupi_3.png`)

**17. Poing léger accroupi** (`poing_leger_accroupi`) : 8 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, feet on the same ground line, no camera movement. Water effects stay inside the canvas and never cover his face. Crouching quick jab, low, he stays crouched. 8 frames. Frames 1-2: wind-up. Frames 3-4: impact, arm fully extended low, a few small water droplets spraying from the fist. Frames 5-8: arm pulling back, droplets fading, frame 8 is exactly the crouching pose.
```

**18. Poing moyen accroupi** (`poing_moyen_accroupi`) : 12 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, feet on the same ground line, no camera movement. Water effects stay inside the canvas and never cover his face. Crouching strong punch forward, low, he stays crouched. 12 frames. Frames 1-3: wind-up. Frames 4-5: impact, arm fully extended low, a medium water splash bursting from the fist. Frames 6-12: arm pulling back, splash fading, frame 12 is exactly the crouching pose.
```

**19. Poing fort accroupi** (`poing_fort_accroupi`) : 16 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, feet on the same ground line, no camera movement. Water effects stay inside the canvas and never cover his face. Crouching heavy punch to the opponent's legs, he stays crouched. 16 frames. Frames 1-5: big wind-up, water gathering around the fist. Frames 6-7: impact, fist at full reach low, a large powerful burst of water exploding forward along the ground. Frames 8-16: slowly recovering, water falling and fading, frame 16 is exactly the crouching pose.
```

**20. Pied léger accroupi** (`pied_leger_accroupi`) : 8 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, feet on the same ground line, no camera movement. Water effects stay inside the canvas and never cover his face. Crouching short kick along the ground, he stays crouched. 8 frames. Frames 1-2: front leg pulling back. Frames 3-4: impact, leg extended along the floor, a few small water droplets splashing from the foot. Frames 5-8: leg pulling back, droplets fading, frame 8 is exactly the crouching pose.
```

**21. Pied moyen accroupi** (`pied_moyen_accroupi`) : 12 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, feet on the same ground line, no camera movement. Water effects stay inside the canvas and never cover his face. Crouching low kick, leg extended along the floor, he stays crouched. 12 frames. Frames 1-4: leg pulling back. Frames 5-6: impact, leg fully extended along the floor, a medium water splash spraying along the ground. Frames 7-12: leg pulling back, splash fading, frame 12 is exactly the crouching pose.
```

**22. Pied fort accroupi** (`pied_fort_accroupi`) : 16 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, feet on the same ground line, no camera movement. Water effects stay inside the canvas and never cover his face. Crouching leg sweep, spinning low on the floor, long reach. 16 frames. Frames 1-5: body turning low, water swirling around the leg. Frames 6-7: impact, leg sweeping at full reach, a large powerful wave of water sweeping along the ground. Frames 8-16: the spin ends, leg coming back, water falling and fading, frame 16 is exactly the crouching pose.
```

### Coups sautés (image de référence : `saut_6.png`)

**23. Poing léger sauté** (`poing_leger_saute`) : 8 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, no camera movement. Water effects stay inside the canvas and never cover his face. In the air, quick punch angled downward, he stays at the same height in the canvas. 8 frames. Frames 1-2: wind-up in the air. Frames 3-5: impact, arm fully extended downward, a few small water droplets spraying from the fist. Frames 6-8: arm slowly pulling back, droplets fading, frame 8 is held until landing.
```

**24. Poing moyen sauté** (`poing_moyen_saute`) : 8 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, no camera movement. Water effects stay inside the canvas and never cover his face. In the air, strong punch angled downward, he stays at the same height in the canvas. 8 frames. Frames 1-3: wind-up in the air. Frames 4-6: impact, arm fully extended downward, a medium water splash bursting from the fist. Frames 7-8: arm pulling back, splash fading, frame 8 is held until landing.
```

**25. Poing fort sauté** (`poing_fort_saute`) : 8 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, no camera movement. Water effects stay inside the canvas and never cover his face. In the air, heavy two-handed hammer fist downward, he stays at the same height in the canvas. 8 frames. Frames 1-4: both fists raised above the head, water gathering around them. Frames 5-7: fists smashing downward, a large powerful burst of water exploding below. Frame 8: fists low, water fading, held until landing.
```

**26. Pied léger sauté** (`pied_leger_saute`) : 8 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, no camera movement. Water effects stay inside the canvas and never cover his face. In the air, quick knee strike forward, he stays at the same height in the canvas. 8 frames. Frames 1-2: legs tucked. Frames 3-5: impact, knee thrust forward, a few small water droplets spraying from the knee. Frames 6-8: knee pulling back, droplets fading, frame 8 is held until landing.
```

**27. Pied moyen sauté** (`pied_moyen_saute`) : 8 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, no camera movement. Water effects stay inside the canvas and never cover his face. In the air, flying kick angled downward, he stays at the same height in the canvas. 8 frames. Frames 1-3: legs tucked. Frames 4-6: impact, leg fully extended downward, a medium water splash trailing from the foot. Frames 7-8: leg still extended, splash fading, frame 8 is held until landing.
```

**28. Pied fort sauté** (`pied_fort_saute`) : 8 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape, bare fists, no weapon. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, no camera movement. Water effects stay inside the canvas and never cover his face. In the air, powerful jump kick, both legs forward, he stays at the same height in the canvas. 8 frames. Frames 1-4: legs tucked, water swirling around the legs. Frames 5-7: impact, both legs fully extended forward, a large powerful burst of water exploding from the feet. Frame 8: legs still extended, water fading, held until landing.
```

### Spéciaux (Could, en suspens : bouton Spécial retiré dans #63, effets #28 mis en suspens le 20/11)

**29. Trident d'Énergie** (`trident_energie`) : 12 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, feet on the same ground line, no camera movement. Water effects stay inside the canvas and never cover his face. A trident made of water forms in his hands and he thrusts it forward. 12 frames. Frames 1-3: water swirling up into his hands. Frames 4-6: a trident made of water forms, he pulls it back. Frame 7: trident thrust forward, a blast of water energy leaves the tips. Frames 8-12: the trident dissolves into droplets, frame 12 is exactly the fighting stance.
```

**30. Projectile d'eau** (`projectile_eau`) : 8 images, toile de 64 × 64, sans le personnage
```
Pixel art, fighting game projectile, transparent background, side view, 64x64 canvas. A glowing ball of swirling sea water and teal energy, flying to the right, small trail behind it. 8 frames, cyclic animation: the water swirls inside the ball and the trail flickers, frame 8 leads smoothly into frame 1.
```

**31. Vague Ascendante** (`vague_ascendante`) : 16 images
```
Same character as the reference image: Poseidon, Greek sea god, short beard, spiked golden crown, teal and gold scale armor with shoulder plates, dark green cape. Side view facing right, fighting game sprite, pixel art, same proportions and colors, transparent background, 256x256 canvas, no camera movement. Water effects stay inside the canvas and never cover his face. Rising uppercut with a trident made of water, spinning upward in a column of water, the character stays inside the canvas. 16 frames. Frames 1-3: crouching, a trident of water forming in his hand. Frames 4-9: launching upward with the trident, spinning, a tall column of water rising around him. Frames 10-16: falling back down, the column collapsing, the trident fading, frame 16 lands in the fighting stance.
```

## 5. Vérifier une animation avant de l'exporter

1. Toutes les images sont-elles en **256 × 256** ?
2. Les **pieds** restent-ils sur la même ligne (sauf en l'air) ?
3. Le **visage, la couronne et les couleurs** sont-ils ceux de la référence ?
4. Pour un coup : les images d'**impact** montrent-elles bien le bras ou la jambe tendu au maximum ?
5. Pour une boucle : la dernière image s'enchaîne-t-elle avec la première ?
6. Pour la marche en lévitation : flotte-t-il **toujours à la même hauteur**, et l'ombre reste-t-elle au sol ?
