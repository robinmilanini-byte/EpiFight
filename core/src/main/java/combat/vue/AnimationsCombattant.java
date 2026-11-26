package combat.vue;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import combat.combattant.*;
import combat.coup.Coup;
import combat.coup.CoupsDUnBouton;
import combat.coup.CoupsNormaux;
import combat.coup.FrameData;
import combat.coup.Hauteur;
import combat.inputs.EntreeJeu;
import java.util.*;

/**
 * Les animations d'un combattant : il charge toutes ses planches d'images (une par état,
 * voir {@link Planche}) et fournit l'image à dessiner selon l'état courant du modèle.
 * Une planche facultative peut manquer : la vue la remplace alors par une autre.
 */
public class AnimationsCombattant implements Disposable {

    /** Taille en pixels d'une image des planches (carrée). */
    public static final int TAILLE_IMAGE = 256;
    /** Décalage horizontal de l'ancre, pour centrer le combattant sur sa position du modèle. */
    public static final float ANCRE_X = 125;
    /** Décalage vertical de l'ancre, pour poser les pieds du combattant sur le sol. */
    public static final float ANCRE_Y = 14;
    /** Hauteur à l'écran d'un combattant, non touché par le zoom de la caméra. */
    public static final float HAUTEUR_DESSIN = 222;
    private static final int PREMIERE_IMAGE_TOUCHE_SPECIAL = 2;

    private static final int TICKS_PAR_IMAGE_SPECIAL = 6;
    /** Durée totale de l'animation du spécial de l'attaquant (60 ticks). */
    public static final int DUREE_SPECIAL = 60;
    /** Durée de la chute après le spécial ; le reste du hitstun, il est à terre. */
    public static final int DUREE_CHUTE = 60;

    private static final int DELAI_PROVOCATION = 60;
    private static final int DERNIERE_IMAGE_ENTREE_PROVOCATION = 6;
    private static final int TICKS_PAR_IMAGE_ENTREE_PROVOCATION = 6;
    private static final int TICKS_PAR_IMAGE_PROVOCATION = 10;

    // Round gagné : la victoire, puis la provocation de round (si le dieu en a une)
    private static final int DELAI_PROVOCATION_ROUND = 60;
    private static final int DERNIERE_IMAGE_ENTREE_PROVOCATION_ROUND = 3;
    private static final int TICKS_PAR_IMAGE_ENTREE_PROVOCATION_ROUND = 6;
    private static final int TICKS_PAR_IMAGE_PROVOCATION_ROUND = 8;

    private static final int DERNIERE_IMAGE_ENTREE_VICTOIRE = 3;
    private static final int TICKS_PAR_IMAGE_ENTREE_VICTOIRE = 5;
    private static final int TICKS_PAR_IMAGE_VICTOIRE = 6;

    private static final int PREMIERE_IMAGE_KO = 1;
    private static final int TICKS_PAR_IMAGE_KO = 6;

    private static final int PREMIERE_IMAGE_TOUCHE_BAS = 3;
    private static final int PREMIERE_IMAGE_TOUCHE_POING = 2;
    private static final int PREMIERE_IMAGE_TOUCHE_PIED = 3;
    private static final Set<EntreeJeu> EST_UN_GROS_PIED = EnumSet.of(EntreeJeu.PIED_MOYEN, EntreeJeu.PIED_FORT);
    private static final Set<EntreeJeu> EST_UN_POING = EnumSet.of(EntreeJeu.POING_LEGER, EntreeJeu.POING_MOYEN, EntreeJeu.POING_FORT);

    private static final int DERNIERE_IMAGE_DESCENTE = 4;
    private static final int TICKS_PAR_IMAGE_DESCENTE = 2;
    private static final int TICKS_PAR_IMAGE_ACCROUPI = 6;

    private static final int TICKS_PAR_IMAGE_DASH = 2;

    private static final int PREMIERE_IMAGE_SAUT = 4;
    private static final int DUREE_SAUT = Math.round(2 * Physique.VITESSE_SAUT / Physique.GRAVITE);

    /**
     * Un coup reçu par ce combattant, mémorisé pour choisir l'animation « touché ».
     *
     * @param coup le coup qui a touché
     * @param bouton le bouton avec lequel le coup a été lancé
     * @param special vrai si le coup reçu est un spécial
     */
    public record ChocRecu(Coup coup, EntreeJeu bouton, boolean special) {
    }

    /**
     * Les planches d'images d'un combattant : nom du fichier PNG et nombre d'images.
     * Une planche facultative peut manquer : la vue la remplace alors par une autre.
     */
    private enum Planche {
        ATTENTE("attente", 1),
        MARCHE_AVANT("marche_avant", 9),
        POING_LEGER("poing", 9),
        POING_MOYEN("poing_moyen", 9),
        POING_FORT("poing_fort", 9),
        PIED_LEGER("pied_leger", 9),
        PIED_MOYEN("pied_moyen", 9),
        PIED_FORT("pied_fort", 9),
        SAUT("saut", 9),
        ACCROUPI("accroupi", 9),
        TOUCHE_BAS("touche_bas", 9),
        TOUCHE_POING("touche_poing", 9),
        TOUCHE_PIED("touche_pied", 9),
        KO("ko", 9),
        VICTOIRE("victoire", 9),
        PROVOCATION("provocation", 9),
        SPECIAL("special", 9),
        TOUCHE_SPECIAL("touche_special", 9),
        DASH_AVANT("dash_avant", 9, true),     // facultatives : sans elles, la marche accélérée
        DASH_ARRIERE("dash_arriere", 9, true),
        PROVOCATION_ROUND("provocation_round", 9, true);   // facultative : sans elle, la victoire continue

        private final String fichier;
        private final int nombreImages;
        private final boolean facultative;

        Planche(String fichier, int nombreImages) {
            this(fichier, nombreImages, false);
        }

        Planche(String fichier, int nombreImages, boolean facultative) {
            this.fichier = fichier;
            this.nombreImages = nombreImages;
            this.facultative = facultative;
        }
    }

    private record PlancheDuCoup(Planche planche, int imageImpact) {
    }

    private final Map<EntreeJeu, PlancheDuCoup> parBouton = new EnumMap<>(EntreeJeu.class);
    private final Map<Planche, TextureRegion[]> images = new EnumMap<>(Planche.class);
    private final List<Texture> textures = new ArrayList<>();

    // Première image de chaque touché : propre à chaque dieu (animations.properties)
    private final int premiereToucheSpecial;
    private final int premiereToucheBas;
    private final int premiereTouchePoing;
    private final int premiereTouchePied;

    /**
     * Charge les planches d'un dieu.
     *
     * @param nomDossier le dossier du dieu dans {@code assets/combattants/}
     * @param dossierAdversaire le dossier de son adversaire : s'il existe une planche
     *     {@code touche_special_<adversaire>.png}, elle remplace {@code touche_special.png}
     *     (être touché par l'éclair de Zeus ne ressemble pas à être touché par la vague de Poséidon)
     */
    public AnimationsCombattant(String nomDossier, String dossierAdversaire) {
        String chemin = "combattants/" + nomDossier + "/";
        for (Planche planche : Planche.values()) {
            String fichier = chemin + planche.fichier + ".png";
            if (planche == Planche.TOUCHE_SPECIAL) {
                String parAdversaire = chemin + planche.fichier + "_" + dossierAdversaire + ".png";
                if (Gdx.files.internal(parAdversaire).exists()) {
                    fichier = parAdversaire;
                }
            }
            if (planche.facultative && !Gdx.files.internal(fichier).exists()) {
                continue;
            }
            Texture texture = new Texture(fichier);
            texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            textures.add(texture);
            images.put(planche, decouper(texture, planche.nombreImages));
        }
        ImagesCles cles = lireImagesCles(chemin);
        parBouton.put(EntreeJeu.POING_LEGER, new PlancheDuCoup(Planche.POING_LEGER, cles.indice("impact.poing_leger", 8)));
        parBouton.put(EntreeJeu.POING_MOYEN, new PlancheDuCoup(Planche.POING_MOYEN, cles.indice("impact.poing_moyen", 7)));
        parBouton.put(EntreeJeu.POING_FORT, new PlancheDuCoup(Planche.POING_FORT, cles.indice("impact.poing_fort", 6)));
        parBouton.put(EntreeJeu.PIED_LEGER, new PlancheDuCoup(Planche.PIED_LEGER, cles.indice("impact.pied_leger", 6)));
        parBouton.put(EntreeJeu.PIED_MOYEN, new PlancheDuCoup(Planche.PIED_MOYEN, cles.indice("impact.pied_moyen", 6)));
        parBouton.put(EntreeJeu.PIED_FORT, new PlancheDuCoup(Planche.PIED_FORT, cles.indice("impact.pied_fort", 5)));
        premiereToucheSpecial = cles.indice("touche.special", PREMIERE_IMAGE_TOUCHE_SPECIAL);
        premiereToucheBas = cles.indice("touche.bas", PREMIERE_IMAGE_TOUCHE_BAS);
        premiereTouchePoing = cles.indice("touche.poing", PREMIERE_IMAGE_TOUCHE_POING);
        premiereTouchePied = cles.indice("touche.pied", PREMIERE_IMAGE_TOUCHE_PIED);
    }

    /** Le fichier animations.properties est facultatif : sans lui, les valeurs de Poséidon. */
    private static ImagesCles lireImagesCles(String chemin) {
        FileHandle fichier = Gdx.files.internal(chemin + "animations.properties");
        return fichier.exists() ? ImagesCles.lire(fichier.readString("UTF-8")) : ImagesCles.parDefaut();
    }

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
     * L'image à dessiner pour ce combattant, selon son état courant.
     *
     * @param combattant le combattant dont on dessine l'état
     * @param ticksDansLEtat le nombre de ticks passés dans cet état
     * @param choc le dernier coup reçu, ou {@code null} (l'animation « touché » n'est pas jouable)
     * @param gagneLeMatch vrai si une victoire sur ce combattant termine le match
     * @return l'image de la planche correspondant à l'état courant
     */
    public TextureRegion image(Combattant combattant, int ticksDansLEtat, ChocRecu choc, boolean gagneLeMatch) {
        EtatCombattant etat = combattant.etat();
        return switch (etat.pose()) {
            case TOUCHE -> imageTouche(ticksDansLEtat, choc);
            case ATTAQUE -> {
                EtatAttaque attaque = (EtatAttaque) etat;   // la pose ATTAQUE garantit un EtatAttaque
                yield imageDuCoup(combattant, attaque.coup(), attaque.tickCourant());
            }
            case MARCHE -> imageMarche(combattant, ticksDansLEtat);
            case DASH -> imageDash((Dash) etat, ticksDansLEtat);   // la pose DASH garantit un Dash
            case SAUT -> imageSaut(ticksDansLEtat);
            case ACCROUPI -> imageAccroupi(ticksDansLEtat);
            case VICTOIRE -> imageVictoire(ticksDansLEtat, gagneLeMatch);
            case KO -> imageKO(ticksDansLEtat);
            case DEBOUT, GARDE -> images.get(Planche.ATTENTE)[0];
        };
    }

    private TextureRegion imageTouche(int ticksDansLEtat, ChocRecu choc) {
        if (choc == null) {
            return images.get(Planche.ATTENTE)[0];
        }
        Coup coupRecu = choc.coup();
        EntreeJeu boutonRecu = choc.bouton();
        if (choc.special()) {
            // la chute se joue sur DUREE_CHUTE ticks, puis il reste sur la dernière image (à terre)
            return imageDuTouche(Planche.TOUCHE_SPECIAL, premiereToucheSpecial, ticksDansLEtat, DUREE_CHUTE);
        }
        if (coupRecu.hauteur() == Hauteur.BAS || boutonRecu == EntreeJeu.PIED_LEGER) {
            return imageDuTouche(Planche.TOUCHE_BAS, premiereToucheBas, ticksDansLEtat, coupRecu.frameData().hitstun());
        }
        if (EST_UN_POING.contains(boutonRecu)) {
            return imageDuTouche(Planche.TOUCHE_POING, premiereTouchePoing, ticksDansLEtat, coupRecu.frameData().hitstun());
        }
        if (EST_UN_GROS_PIED.contains(boutonRecu)) {
            return imageDuTouche(Planche.TOUCHE_PIED, premiereTouchePied, ticksDansLEtat, coupRecu.frameData().hitstun());
        }
        return images.get(Planche.ATTENTE)[0];
    }

    private TextureRegion imageMarche(Combattant combattant, int ticksDansLEtat) {
        TextureRegion[] marche = images.get(Planche.MARCHE_AVANT);
        if (combattant.directionRelative() >= 0) {
            return marche[(ticksDansLEtat / 3) % marche.length];
        }
        int numero = (ticksDansLEtat / 4) % marche.length;
        return marche[marche.length - 1 - numero];
    }

    /**
     * Dash avec sa planche (dash_avant.png ou dash_arriere.png) : elle est jouée une seule fois
     * sur toute la durée du dash. Sans planche : la marche avant, deux fois plus vite (à l'envers
     * en arrière).
     */
    private TextureRegion imageDash(Dash dash, int ticksDansLEtat) {
        TextureRegion[] planche = images.get(dash.estAvant() ? Planche.DASH_AVANT : Planche.DASH_ARRIERE);
        if (planche != null) {
            int duree = dash.estAvant() ? Physique.DUREE_DASH_AVANT : Physique.DUREE_DASH_ARRIERE;
            int numero = ticksDansLEtat * planche.length / duree;
            return planche[Math.min(planche.length - 1, numero)];
        }
        TextureRegion[] marche = images.get(Planche.MARCHE_AVANT);
        int numero = (ticksDansLEtat / TICKS_PAR_IMAGE_DASH) % marche.length;
        return dash.estAvant() ? marche[numero] : marche[marche.length - 1 - numero];
    }

    private TextureRegion imageSaut(int ticksDansLEtat) {
        TextureRegion[] saut = images.get(Planche.SAUT);
        int enLAir = saut.length - PREMIERE_IMAGE_SAUT;
        int numero = PREMIERE_IMAGE_SAUT + ticksDansLEtat * enLAir / DUREE_SAUT;
        return saut[Math.min(saut.length - 1, numero)];
    }

    private TextureRegion imageAccroupi(int ticksDansLEtat) {
        TextureRegion[] accroupi = images.get(Planche.ACCROUPI);
        return accroupi[entreePuisAllerRetour(ticksDansLEtat, 1, DERNIERE_IMAGE_DESCENTE,
                accroupi.length - 1, TICKS_PAR_IMAGE_DESCENTE, TICKS_PAR_IMAGE_ACCROUPI)];
    }

    private TextureRegion imageVictoire(int ticksDansLEtat, boolean gagneLeMatch) {
        if (gagneLeMatch && ticksDansLEtat >= DELAI_PROVOCATION) {
            TextureRegion[] provocation = images.get(Planche.PROVOCATION);
            return provocation[entreePuisAllerRetour(ticksDansLEtat - DELAI_PROVOCATION, 1,
                    DERNIERE_IMAGE_ENTREE_PROVOCATION, provocation.length - 1,
                    TICKS_PAR_IMAGE_ENTREE_PROVOCATION, TICKS_PAR_IMAGE_PROVOCATION)];
        }
        TextureRegion[] provocationRound = images.get(Planche.PROVOCATION_ROUND);
        if (!gagneLeMatch && provocationRound != null && ticksDansLEtat >= DELAI_PROVOCATION_ROUND) {
            return provocationRound[entreePuisAllerRetour(ticksDansLEtat - DELAI_PROVOCATION_ROUND, 1,
                    DERNIERE_IMAGE_ENTREE_PROVOCATION_ROUND, provocationRound.length - 1,
                    TICKS_PAR_IMAGE_ENTREE_PROVOCATION_ROUND, TICKS_PAR_IMAGE_PROVOCATION_ROUND)];
        }
        TextureRegion[] victoire = images.get(Planche.VICTOIRE);
        return victoire[entreePuisAllerRetour(ticksDansLEtat, 1, DERNIERE_IMAGE_ENTREE_VICTOIRE,
                victoire.length - 1, TICKS_PAR_IMAGE_ENTREE_VICTOIRE, TICKS_PAR_IMAGE_VICTOIRE)];
    }

    private TextureRegion imageKO(int ticksDansLEtat) {
        TextureRegion[] ko = images.get(Planche.KO);
        int numero = PREMIERE_IMAGE_KO + ticksDansLEtat / TICKS_PAR_IMAGE_KO;
        return ko[Math.min(ko.length - 1, numero)];
    }

    /**
     * L'image de l'attaquant pendant la fenêtre active de son spécial.
     *
     * @param ticks le nombre de ticks depuis le début du spécial
     * @return l'image de la planche du spécial, en restant sur la dernière à la fin
     */
    public TextureRegion imageSpecial(int ticks) {
        TextureRegion[] special = images.get(Planche.SPECIAL);
        return special[Math.min(special.length - 1, 1 + ticks / TICKS_PAR_IMAGE_SPECIAL)];
    }

    private TextureRegion imageDuTouche(Planche planche, int premiere, int ticks, int duree) {
        TextureRegion[] touche = images.get(planche);
        int nombre = touche.length - premiere;
        int numero = premiere + ticks * nombre / Math.max(1, duree);
        return touche[Math.min(touche.length - 1, numero)];
    }

    /**
     * Le bouton auquel appartient un coup : chaque dieu a ses coups, mais on en retrouve
     * le bouton en comparant le coup à ceux définis par {@link CoupsNormaux}.
     *
     * @param auteur le combattant qui a lancé le coup
     * @param coup le coup lancé
     * @return le bouton du coup ({@code null} pour un coup inconnu, comme le spécial)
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

    static int entreePuisAllerRetour(int ticks, int premiere, int debutBoucle, int derniere, int ticksEntree, int ticksBoucle) {
        int entree = premiere + ticks / ticksEntree;
        if (entree <= debutBoucle) {
            return entree;
        }
        int apres = ticks - (debutBoucle - premiere + 1) * ticksEntree;
        int pas = derniere - debutBoucle;
        int position = (apres / ticksBoucle) % (2 * pas);
        return debutBoucle + (position <= pas ? position : 2 * pas - position);
    }

    private TextureRegion imageDuCoup(Combattant combattant, Coup coup, int tick) {
        EntreeJeu bouton = boutonDuCoup(combattant, coup);
        if (bouton == null) {
            return images.get(Planche.ATTENTE)[0];
        }
        PlancheDuCoup duCoup = parBouton.get(bouton);
        TextureRegion[] suite = images.get(duCoup.planche());
        return suite[numeroImageDuCoup(coup.frameData(), tick, duCoup.imageImpact(), suite.length)];
    }

    static int numeroImageDuCoup(FrameData frameData, int tick, int impact, int nombre) {
        int t = Math.max(1, tick);
        int demarrage = frameData.demarrage();
        if (t <= demarrage) {
            return (t - 1) * impact / demarrage;
        }
        int apres = Math.max(1, frameData.actif() + frameData.recuperation());
        int numero = impact + (t - 1 - demarrage) * (nombre - impact) / apres;
        return Math.min(nombre - 1, numero);
    }

    @Override
    public void dispose() {
        textures.forEach(Texture::dispose);
    }
}