package combat.vue;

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

public class AnimationsCombattant implements Disposable {

    public static final int TAILLE_IMAGE = 256;
    public static final float ANCRE_X = 125;
    public static final float ANCRE_Y = 14;
    public static final float HAUTEUR_DESSIN = 222;

    private static final Map<String, Integer> PLANCHES = Map.ofEntries(
            Map.entry("attente", 1),     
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

    private static final int PREMIERE_IMAGE_TOUCHE_SPECIAL = 2;

    private static final int TICKS_PAR_IMAGE_SPECIAL = 6;
    public static final int DUREE_SPECIAL = 60;

    private static final int DELAI_PROVOCATION = 60;
    private static final int DERNIERE_IMAGE_ENTREE_PROVOCATION = 6;
    private static final int TICKS_PAR_IMAGE_ENTREE_PROVOCATION = 6;
    private static final int TICKS_PAR_IMAGE_PROVOCATION = 10;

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

    private static final int PREMIERE_IMAGE_SAUT = 4;
    private static final int DUREE_SAUT = Math.round(2 * Physique.VITESSE_SAUT / Physique.GRAVITE);

    public record ChocRecu(Coup coup, EntreeJeu bouton, boolean special) {
    }

    private record PlancheDuCoup(String nom, int imageImpact) {
    }

    private final Map<EntreeJeu, PlancheDuCoup> parBouton = new EnumMap<>(EntreeJeu.class);
    private final Map<String, TextureRegion[]> images = new HashMap<>();
    private final List<Texture> textures = new ArrayList<>();

    public AnimationsCombattant(String nomDossier) {
        for (Map.Entry<String, Integer> planche : PLANCHES.entrySet()) {
            Texture texture = new Texture("combattants/" + nomDossier + "/" + planche.getKey() + ".png");
            texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            textures.add(texture);
            images.put(planche.getKey(), decouper(texture, planche.getValue()));
        }
        parBouton.put(EntreeJeu.POING_LEGER, new PlancheDuCoup("poing", 8));
        parBouton.put(EntreeJeu.POING_MOYEN, new PlancheDuCoup("poing_moyen", 7));
        parBouton.put(EntreeJeu.POING_FORT, new PlancheDuCoup("poing_fort", 6));
        parBouton.put(EntreeJeu.PIED_LEGER, new PlancheDuCoup("pied_leger", 6));
        parBouton.put(EntreeJeu.PIED_MOYEN, new PlancheDuCoup("pied_moyen", 6));
        parBouton.put(EntreeJeu.PIED_FORT, new PlancheDuCoup("pied_fort", 5));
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

    public TextureRegion image(Combattant combattant, int ticksDansLEtat, ChocRecu choc, boolean gagneLeMatch) {
        EtatCombattant etat = combattant.etat();
        return switch (etat.pose()) {
            case TOUCHE -> imageTouche(ticksDansLEtat, choc);
            case ATTAQUE -> {
                EtatAttaque attaque = (EtatAttaque) etat;   // la pose ATTAQUE garantit un EtatAttaque
                yield imageDuCoup(combattant, attaque.coup(), attaque.tickCourant());
            }
            case MARCHE -> imageMarche(combattant, ticksDansLEtat);
            case SAUT -> imageSaut(ticksDansLEtat);
            case ACCROUPI -> imageAccroupi(ticksDansLEtat);
            case VICTOIRE -> imageVictoire(ticksDansLEtat, gagneLeMatch);
            case KO -> imageKO(ticksDansLEtat);
            case DEBOUT, GARDE -> images.get("attente")[0];
        };
    }

    private TextureRegion imageTouche(int ticksDansLEtat, ChocRecu choc) {
        if (choc == null) {
            return images.get("attente")[0];
        }
        Coup coupRecu = choc.coup();
        EntreeJeu boutonRecu = choc.bouton();
        if (choc.special()) {
            return imageDuTouche("touche_special", PREMIERE_IMAGE_TOUCHE_SPECIAL, ticksDansLEtat, coupRecu);
        }
        if (coupRecu.hauteur() == Hauteur.BAS || boutonRecu == EntreeJeu.PIED_LEGER) {
            return imageDuTouche("touche_bas", PREMIERE_IMAGE_TOUCHE_BAS, ticksDansLEtat, coupRecu);
        }
        if (EST_UN_POING.contains(boutonRecu)) {
            return imageDuTouche("touche_poing", PREMIERE_IMAGE_TOUCHE_POING, ticksDansLEtat, coupRecu);
        }
        if (EST_UN_GROS_PIED.contains(boutonRecu)) {
            return imageDuTouche("touche_pied", PREMIERE_IMAGE_TOUCHE_PIED, ticksDansLEtat, coupRecu);
        }
        return images.get("attente")[0];
    }

    private TextureRegion imageMarche(Combattant combattant, int ticksDansLEtat) {
        TextureRegion[] marche = images.get("marche_avant");
        if (combattant.directionRelative() >= 0) {
            return marche[(ticksDansLEtat / 3) % marche.length];
        }
        int numero = (ticksDansLEtat / 4) % marche.length;
        return marche[marche.length - 1 - numero];
    }

    private TextureRegion imageSaut(int ticksDansLEtat) {
        TextureRegion[] saut = images.get("saut");
        int enLAir = saut.length - PREMIERE_IMAGE_SAUT;
        int numero = PREMIERE_IMAGE_SAUT + ticksDansLEtat * enLAir / DUREE_SAUT;
        return saut[Math.min(saut.length - 1, numero)];
    }

    private TextureRegion imageAccroupi(int ticksDansLEtat) {
        TextureRegion[] accroupi = images.get("accroupi");
        return accroupi[entreePuisAllerRetour(ticksDansLEtat, 1, DERNIERE_IMAGE_DESCENTE,
                accroupi.length - 1, TICKS_PAR_IMAGE_DESCENTE, TICKS_PAR_IMAGE_ACCROUPI)];
    }

    private TextureRegion imageVictoire(int ticksDansLEtat, boolean gagneLeMatch) {
        if (gagneLeMatch && ticksDansLEtat >= DELAI_PROVOCATION) {
            TextureRegion[] provocation = images.get("provocation");
            return provocation[entreePuisAllerRetour(ticksDansLEtat - DELAI_PROVOCATION, 1,
                    DERNIERE_IMAGE_ENTREE_PROVOCATION, provocation.length - 1,
                    TICKS_PAR_IMAGE_ENTREE_PROVOCATION, TICKS_PAR_IMAGE_PROVOCATION)];
        }
        TextureRegion[] victoire = images.get("victoire");
        return victoire[entreePuisAllerRetour(ticksDansLEtat, 1, DERNIERE_IMAGE_ENTREE_VICTOIRE,
                victoire.length - 1, TICKS_PAR_IMAGE_ENTREE_VICTOIRE, TICKS_PAR_IMAGE_VICTOIRE)];
    }

    private TextureRegion imageKO(int ticksDansLEtat) {
        TextureRegion[] ko = images.get("ko");
        int numero = PREMIERE_IMAGE_KO + ticksDansLEtat / TICKS_PAR_IMAGE_KO;
        return ko[Math.min(ko.length - 1, numero)];
    }

    public TextureRegion imageSpecial(int ticks) {
        TextureRegion[] special = images.get("special");
        return special[Math.min(special.length - 1, 1 + ticks / TICKS_PAR_IMAGE_SPECIAL)];
    }

    private TextureRegion imageDuTouche(String planche, int premiere, int ticks, Coup coupRecu) {
        TextureRegion[] touche = images.get(planche);
        int nombre = touche.length - premiere;
        int hitstun = Math.max(1, coupRecu.frameData().hitstun());
        int numero = premiere + ticks * nombre / hitstun;
        return touche[Math.min(touche.length - 1, numero)];
    }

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
            return images.get("attente")[0];
        }
        PlancheDuCoup planche = parBouton.get(bouton);
        TextureRegion[] suite = images.get(planche.nom());
        return suite[numeroImageDuCoup(coup.frameData(), tick, planche.imageImpact(), suite.length)];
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