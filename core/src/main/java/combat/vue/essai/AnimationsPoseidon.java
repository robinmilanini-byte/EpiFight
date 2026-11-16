// AnimationsPoseidon.java — essai de l'issue #23 (sprites de Poséidon)
// Package : combat.vue.essai
// Rôle : charge les planches de Poséidon et choisit l'image à dessiner selon l'état du combattant
package combat.vue.essai;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import combat.combattant.Accroupi;
import combat.combattant.Attaque;
import combat.combattant.AttaqueSautee;
import combat.combattant.Combattant;
import combat.combattant.EtatCombattant;
import combat.combattant.KO;
import combat.combattant.Marche;
import combat.combattant.Physique;
import combat.combattant.Saut;
import combat.combattant.Touche;
import combat.combattant.Victoire;
import combat.coup.Coup;
import combat.coup.CoupsDUnBouton;
import combat.coup.CoupsNormaux;
import combat.coup.FrameData;
import combat.coup.Hauteur;
import combat.inputs.EntreeJeu;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Essai (#23) : les animations de Poséidon, lues dans {@code assets/combattants/poseidon/}.
 *
 * <p>Chaque fichier est une planche PixelLab : des images de 256 × 256 rangées en grille, ligne
 * par ligne. Cette classe ne fait que <em>regarder</em> le combattant (son état, son tick) pour
 * choisir une image : le modèle ne sait rien des dessins.</p>
 */
public class AnimationsPoseidon implements Disposable {

    /** Taille d'une image dans les planches, en pixels. */
    public static final int TAILLE_IMAGE = 256;
    /** Milieu du corps dans l'image (mesuré sur les planches), en pixels depuis la gauche. */
    public static final float ANCRE_X = 125;
    /** Hauteur de la ligne des pieds dans l'image, en pixels depuis le bas. */
    public static final float ANCRE_Y = 14;
    /** Hauteur du personnage dessiné dans l'image (des pieds au haut de la couronne). */
    public static final float HAUTEUR_DESSIN = 222;

    /** Les planches de l'essai, et combien d'images chacune contient (les cases vides sont ignorées). */
    // Map.ofEntries et pas Map.of : Map.of s'arrête à 10 paires
    private static final Map<String, Integer> PLANCHES = Map.ofEntries(
            Map.entry("attente", 1),     // base.png : la pose de garde, pour tous les états sans planche
            Map.entry("marche_avant", 9),
            Map.entry("poing", 9),
            Map.entry("poing_moyen", 9),
            Map.entry("poing_fort", 9),
            Map.entry("pied_leger", 9),
            Map.entry("pied_moyen", 9),
            Map.entry("pied_fort", 9),
            Map.entry("saut", 9),
            Map.entry("accroupi", 9),
            Map.entry("touche_bas", 9),
            Map.entry("touche_poing", 9),
            Map.entry("touche_pied", 9),
            Map.entry("ko", 9),
            Map.entry("victoire", 9),
            Map.entry("provocation", 9),
            Map.entry("special", 9),
            Map.entry("touche_special", 9));

    /** Touché par le spécial : l'image 2 est l'impact (la bouée surgit dans la gerbe d'eau). */
    private static final int PREMIERE_IMAGE_TOUCHE_SPECIAL = 2;

    /**
     * Le coup spécial, juste avant la vidéo : images 1 à 8 (il se concentre, l'aura d'eau monte,
     * le trident apparaît, il devient pure énergie), 6 ticks chacune, puis la dernière tient un
     * peu. 60 ticks en tout (1 s).
     */
    private static final int TICKS_PAR_IMAGE_SPECIAL = 6;
    /** Durée de l'animation du spécial avant la vidéo, en ticks. */
    public static final int DUREE_SPECIAL = 60;

    /**
     * Match gagné : d'abord la pose de victoire pendant 1 s (60 ticks), puis la provocation. Il se
     * retourne (images 1 à 6, une fois), puis 6 → 8 → 6 en boucle avec les cœurs.
     */
    private static final int DELAI_PROVOCATION = 60;
    private static final int DERNIERE_IMAGE_ENTREE_PROVOCATION = 6;
    private static final int TICKS_PAR_IMAGE_ENTREE_PROVOCATION = 6;
    private static final int TICKS_PAR_IMAGE_PROVOCATION = 10;

    /** Victoire : il lève les poings (images 1 à 3, une fois), puis 3 → 8 → 3 en boucle. */
    private static final int DERNIERE_IMAGE_ENTREE_VICTOIRE = 3;
    private static final int TICKS_PAR_IMAGE_ENTREE_VICTOIRE = 5;
    private static final int TICKS_PAR_IMAGE_VICTOIRE = 6;

    /**
     * K.O. : les images 1 à 8 jouées une seule fois (il chancelle, plie les genoux, tombe), puis
     * la dernière (allongé au sol) reste jusqu'au round suivant. L'image 0 est la garde, on la saute.
     */
    private static final int PREMIERE_IMAGE_KO = 1;
    private static final int TICKS_PAR_IMAGE_KO = 6;

    /** Touché par un coup bas : l'image 3 est l'impact (l'éclair au tibia). */
    private static final int PREMIERE_IMAGE_TOUCHE_BAS = 3;
    /** Touché par un poing : l'image 2 est l'impact (l'éclat au visage). */
    private static final int PREMIERE_IMAGE_TOUCHE_POING = 2;
    /** Touché par un pied moyen ou fort : l'image 3 est l'impact (la gerbe d'eau au ventre). */
    private static final int PREMIERE_IMAGE_TOUCHE_PIED = 3;
    /** Les pieds qui frappent au ventre (le pied léger, lui, frappe au tibia). */
    private static final Set<EntreeJeu> EST_UN_GROS_PIED = EnumSet.of(EntreeJeu.PIED_MOYEN, EntreeJeu.PIED_FORT);
    /** Les trois boutons de poing. */
    private static final Set<EntreeJeu> EST_UN_POING =
            EnumSet.of(EntreeJeu.POING_LEGER, EntreeJeu.POING_MOYEN, EntreeJeu.POING_FORT);

    /** Accroupi : les images 1 à 4 descendent (jouées une fois, vite), puis 4 à 8 en aller-retour. */
    private static final int DERNIERE_IMAGE_DESCENTE = 4;
    private static final int TICKS_PAR_IMAGE_DESCENTE = 2;
    private static final int TICKS_PAR_IMAGE_ACCROUPI = 6;

    /**
     * Le saut de la planche : les images 0 à 3 sont une prise d'élan, mais dans le modèle le saut
     * part tout de suite. On joue donc seulement les images 4 (décollage) à 8 (redescente).
     */
    private static final int PREMIERE_IMAGE_SAUT = 4;
    /** Durée d'un saut dans le modèle, en ticks : monter puis redescendre (2 × 15 / 0,8 ≈ 38). */
    private static final int DUREE_SAUT = Math.round(2 * Physique.VITESSE_SAUT / Physique.GRAVITE);

    /**
     * Ce que l'écran a noté sur le coup qui vient de toucher un combattant : l'état Touche du
     * modèle ne le garde pas.
     *
     * @param coup le coup reçu
     * @param bouton le bouton de l'adversaire qui l'a lancé (null pour le spécial)
     * @param special vrai pour le coup spécial de l'essai (R + T)
     */
    public record ChocRecu(Coup coup, EntreeJeu bouton, boolean special) {
    }

    /** Pour chaque bouton : la planche à jouer et l'image d'impact. */
    private record PlancheDuCoup(String nom, int imageImpact) {
    }

    private final Map<EntreeJeu, PlancheDuCoup> parBouton = new EnumMap<>(EntreeJeu.class);
    private final Map<String, TextureRegion[]> images = new HashMap<>();
    private final List<Texture> textures = new ArrayList<>();

    /** Charge les planches et les découpe en images. */
    public AnimationsPoseidon() {
        for (Map.Entry<String, Integer> planche : PLANCHES.entrySet()) {
            Texture texture = new Texture("combattants/poseidon/" + planche.getKey() + ".png");
            // Nearest : les pixels restent nets quand on agrandit ou réduit l'image
            texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            textures.add(texture);
            images.put(planche.getKey(), decouper(texture, planche.getValue()));
        }
        // Poing léger : la planche « poing », l'impact est la dernière image (le poing tendu)
        parBouton.put(EntreeJeu.POING_LEGER, new PlancheDuCoup("poing", 8));
        // Poing moyen : sa propre planche, l'impact est le premier poing tendu avec l'arc d'eau
        parBouton.put(EntreeJeu.POING_MOYEN, new PlancheDuCoup("poing_moyen", 7));
        // Poing fort : coup de trident, l'impact est le premier trident pointé vers l'avant
        parBouton.put(EntreeJeu.POING_FORT, new PlancheDuCoup("poing_fort", 6));
        // Pied léger : il plante le trident, l'impact est l'eau qui jaillit vers l'avant
        parBouton.put(EntreeJeu.PIED_LEGER, new PlancheDuCoup("pied_leger", 6));
        // Pied moyen : sa propre planche, l'impact est la jambe tendue avec le grand arc d'eau
        parBouton.put(EntreeJeu.PIED_MOYEN, new PlancheDuCoup("pied_moyen", 6));
        // Pied fort : coup de pied sauté, l'impact est le premier pied tendu avec la gerbe d'eau
        parBouton.put(EntreeJeu.PIED_FORT, new PlancheDuCoup("pied_fort", 5));
    }

    /**
     * Découpe une planche en cases de 256 × 256 et les range dans l'ordre de lecture : ligne par
     * ligne, de gauche à droite. On garde les {@code nombre} premières (les suivantes sont vides).
     */
    private static TextureRegion[] decouper(Texture texture, int nombre) {
        TextureRegion[][] grille = TextureRegion.split(texture, TAILLE_IMAGE, TAILLE_IMAGE);
        TextureRegion[] suite = new TextureRegion[nombre];
        int i = 0;
        for (TextureRegion[] ligne : grille) {
            for (TextureRegion caseImage : ligne) {
                if (i < nombre) {
                    suite[i++] = caseImage;
                }
            }
        }
        return suite;
    }

    /**
     * Choisit l'image à dessiner pour ce combattant.
     *
     * @param combattant le combattant à dessiner
     * @param ticksDansLEtat nombre de ticks joués depuis qu'il est entré dans son état actuel
     * @param choc le coup qui l'a mis en état « touché » (noté par l'écran), ou null
     * @param gagneLeMatch vrai s'il vient de gagner le match (pas seulement le round)
     * @return l'image (tournée vers la droite : c'est l'écran qui fait le miroir)
     */
    public TextureRegion image(Combattant combattant, int ticksDansLEtat, ChocRecu choc, boolean gagneLeMatch) {
        EtatCombattant etat = combattant.etat();
        if (etat instanceof Touche && choc != null) {
            Coup coupRecu = choc.coup();
            EntreeJeu boutonRecu = choc.bouton();
            // Le coup spécial : la bouée de sauvetage (avant tous les autres cas)
            if (choc.special()) {
                return imageDuTouche("touche_special", PREMIERE_IMAGE_TOUCHE_SPECIAL, ticksDansLEtat, coupRecu);
            }
            // Un coup bas, ou le pic à glace (pied léger : le trident planté fait jaillir l'eau du
            // sol) : touché au tibia
            if (coupRecu.hauteur() == Hauteur.BAS || boutonRecu == EntreeJeu.PIED_LEGER) {
                return imageDuTouche("touche_bas", PREMIERE_IMAGE_TOUCHE_BAS, ticksDansLEtat, coupRecu);
            }
            // Un poing (léger, moyen ou fort) : touché au visage
            if (EST_UN_POING.contains(boutonRecu)) {
                return imageDuTouche("touche_poing", PREMIERE_IMAGE_TOUCHE_POING, ticksDansLEtat, coupRecu);
            }
            // Un pied moyen ou fort : touché au ventre, il se plie
            if (EST_UN_GROS_PIED.contains(boutonRecu)) {
                return imageDuTouche("touche_pied", PREMIERE_IMAGE_TOUCHE_PIED, ticksDansLEtat, coupRecu);
            }
        }
        if (etat instanceof Attaque attaque) {
            return imageDuCoup(combattant, attaque.coup(), attaque.tickCourant());
        }
        if (etat instanceof AttaqueSautee attaque) {
            return imageDuCoup(combattant, attaque.coup(), attaque.tickCourant());
        }
        if (etat instanceof Marche) {
            TextureRegion[] marche = images.get("marche_avant");
            if (combattant.directionRelative() >= 0) {
                return marche[(ticksDansLEtat / 3) % marche.length];
            }
            // Marche arrière : la même planche jouée à l'envers, un peu plus lentement
            int numero = (ticksDansLEtat / 4) % marche.length;
            return marche[marche.length - 1 - numero];
        }
        if (etat instanceof Saut) {
            // Les images 4 à 8 réparties sur les 38 ticks du saut ; la dernière tient jusqu'au sol
            TextureRegion[] saut = images.get("saut");
            int enLAir = saut.length - PREMIERE_IMAGE_SAUT;
            int numero = PREMIERE_IMAGE_SAUT + ticksDansLEtat * enLAir / DUREE_SAUT;
            return saut[Math.min(saut.length - 1, numero)];
        }
        if (etat instanceof Accroupi) {
            TextureRegion[] accroupi = images.get("accroupi");
            return accroupi[entreePuisAllerRetour(ticksDansLEtat, 1, DERNIERE_IMAGE_DESCENTE,
                    accroupi.length - 1, TICKS_PAR_IMAGE_DESCENTE, TICKS_PAR_IMAGE_ACCROUPI)];
        }
        if (etat instanceof Victoire && gagneLeMatch && ticksDansLEtat >= DELAI_PROVOCATION) {
            // Match gagné : après un moment de pose, il se retourne (1 → 6, une fois) et nargue
            // l'adversaire en boucle (6 → 8 → 6)
            TextureRegion[] provocation = images.get("provocation");
            return provocation[entreePuisAllerRetour(ticksDansLEtat - DELAI_PROVOCATION, 1,
                    DERNIERE_IMAGE_ENTREE_PROVOCATION, provocation.length - 1,
                    TICKS_PAR_IMAGE_ENTREE_PROVOCATION, TICKS_PAR_IMAGE_PROVOCATION)];
        }
        if (etat instanceof Victoire) {
            // Il lève les poings (1 → 3, une fois), puis contracte les bras en boucle (3 → 8 → 3)
            TextureRegion[] victoire = images.get("victoire");
            return victoire[entreePuisAllerRetour(ticksDansLEtat, 1, DERNIERE_IMAGE_ENTREE_VICTOIRE,
                    victoire.length - 1, TICKS_PAR_IMAGE_ENTREE_VICTOIRE, TICKS_PAR_IMAGE_VICTOIRE)];
        }
        if (etat instanceof KO) {
            // Une seule fois, environ 0,8 s de chute, puis il reste allongé
            TextureRegion[] ko = images.get("ko");
            int numero = PREMIERE_IMAGE_KO + ticksDansLEtat / TICKS_PAR_IMAGE_KO;
            return ko[Math.min(ko.length - 1, numero)];
        }
        // Pas encore de planche pour l'attente et la garde
        return images.get("attente")[0];
    }

    /**
     * L'image du coup spécial (lancé par l'écran, pas par le modèle).
     *
     * @param ticks nombre de ticks depuis le lancement du spécial
     * @return l'image à dessiner
     */
    public TextureRegion imageSpecial(int ticks) {
        TextureRegion[] special = images.get("special");
        return special[Math.min(special.length - 1, 1 + ticks / TICKS_PAR_IMAGE_SPECIAL)];
    }

    /**
     * Touché : on part de l'image d'impact (on saute la garde du début pour réagir tout de suite),
     * puis les images suivantes s'étalent sur le hitstun du coup reçu. La dernière tient jusqu'au bout.
     */
    private TextureRegion imageDuTouche(String planche, int premiere, int ticks, Coup coupRecu) {
        TextureRegion[] touche = images.get(planche);
        int nombre = touche.length - premiere;
        int hitstun = Math.max(1, coupRecu.frameData().hitstun());
        int numero = premiere + ticks * nombre / hitstun;
        return touche[Math.min(touche.length - 1, numero)];
    }

    /**
     * Retrouve le bouton qui a lancé un coup, en cherchant dans les coups de son auteur.
     *
     * @param auteur le combattant qui donne le coup
     * @param coup le coup
     * @return le bouton, ou null si le coup n'est pas un coup normal
     */
    public static EntreeJeu boutonDuCoup(Combattant auteur, Coup coup) {
        for (EntreeJeu bouton : CoupsNormaux.BOUTONS) {
            CoupsDUnBouton coups = auteur.coups().pour(bouton);
            if (coup.equals(coups.debout()) || coup.equals(coups.accroupi()) || coup.equals(coups.saute())) {
                return bouton;
            }
        }
        return null;
    }

    /**
     * Une entrée jouée une seule fois, puis une pose qui « respire » en aller-retour (pas de saut
     * brusque de la dernière image à la première). Sert à l'accroupi et à la victoire.
     *
     * <p>Exemple, l'accroupi : entrée 1 → 4 (la descente), puis boucle 4 → 8 → 4.</p>
     *
     * @param ticks nombre de ticks depuis l'entrée dans l'état
     * @param premiere première image de l'entrée
     * @param debutBoucle dernière image de l'entrée, et première de la boucle
     * @param derniere dernière image de la boucle
     * @param ticksEntree ticks par image pendant l'entrée
     * @param ticksBoucle ticks par image pendant la boucle
     * @return le numéro de l'image à afficher
     */
    static int entreePuisAllerRetour(int ticks, int premiere, int debutBoucle, int derniere,
                                     int ticksEntree, int ticksBoucle) {
        int entree = premiere + ticks / ticksEntree;
        if (entree <= debutBoucle) {
            return entree;
        }
        int apres = ticks - (debutBoucle - premiere + 1) * ticksEntree;
        int pas = derniere - debutBoucle;
        int position = (apres / ticksBoucle) % (2 * pas);
        // 0..pas en avançant, puis pas-1..1 en revenant
        return debutBoucle + (position <= pas ? position : 2 * pas - position);
    }

    /** Un coup : on cherche quel bouton l'a lancé, puis on cale ses images sur sa frame data. */
    private TextureRegion imageDuCoup(Combattant combattant, Coup coup, int tick) {
        EntreeJeu bouton = boutonDuCoup(combattant, coup);
        if (bouton == null) {
            return images.get("attente")[0];
        }
        PlancheDuCoup planche = parBouton.get(bouton);
        TextureRegion[] suite = images.get(planche.nom());
        return suite[numeroImageDuCoup(coup.frameData(), tick, planche.imageImpact(), suite.length)];
    }

    /**
     * Cale les images d'un coup sur sa frame data : les images avant l'impact sont réparties sur le
     * démarrage, et l'image d'impact tombe pile au premier tick actif.
     *
     * @param frameData la frame data du coup
     * @param tick le tick du coup (1 = le tick de l'appui)
     * @param impact le numéro de l'image d'impact dans la planche
     * @param nombre le nombre d'images de la planche
     * @return le numéro de l'image à afficher, de 0 à nombre - 1
     */
    static int numeroImageDuCoup(FrameData frameData, int tick, int impact, int nombre) {
        int t = Math.max(1, tick);
        int demarrage = frameData.demarrage();
        if (t <= demarrage) {
            // Démarrage : images 0 à impact - 1
            return (t - 1) * impact / demarrage;
        }
        // Actif puis récupération : images impact à la dernière (un coup sauté la garde jusqu'au sol)
        int apres = Math.max(1, frameData.actif() + frameData.recuperation());
        int numero = impact + (t - 1 - demarrage) * (nombre - impact) / apres;
        return Math.min(nombre - 1, numero);
    }

    @Override
    public void dispose() {
        textures.forEach(Texture::dispose);
    }
}
