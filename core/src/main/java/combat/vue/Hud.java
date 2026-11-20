// Hud.java — issue #38
// Package : combat.vue
// Rôle : barres de vie et portraits des deux dieux, animés (vie perdue qui s'efface, secousse, clignotement)
package combat.vue;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Disposable;
import combat.combattant.Combattant;
import combat.moteur.Match;

/**
 * Le HUD du combat : pour chaque joueur, sa barre de vie et son portrait, tirés de son dossier
 * ({@code assets/combattants/<dieu>/hud_barre.png}, {@code hud_vie.png}, {@code hud_portrait.png}).
 *
 * <p>La barre est en deux couches : le cadre (intérieur vide) et le remplissage (l'eau, la
 * foudre…), dessiné plus ou moins long selon la vie. Elle est animée :</p>
 * <ul>
 *   <li>la vie descend en douceur ;</li>
 *   <li>la vie perdue reste en rouge un instant, puis s'efface (on voit ce que le coup a coûté) ;</li>
 *   <li>la barre et le portrait tremblent et rougissent quand le joueur est touché ;</li>
 *   <li>sous 25 % de vie, le remplissage clignote ;</li>
 *   <li>K.O., le portrait devient gris.</li>
 * </ul>
 * <p>J1 est à gauche (sa vie fond vers la gauche), J2 à droite (sa vie fond vers la droite).</p>
 */
public class Hud implements Disposable {

    private static final float ECHELLE = 2.5f;          // pixels de l'image → pixels du monde
    private static final float MARGE = 20f;
    private static final float MARGE_HAUT = 8f;
    private static final float AGRANDI_PORTRAIT = 4f;   // hud_portrait.png est 4 fois plus grand

    private static final float VITESSE_VIE = 6f;        // la vie affichée rattrape la vraie (par seconde)
    private static final float DELAI_TRACE = 0.6f;      // la vie perdue reste rouge ce temps-là…
    private static final float VITESSE_TRACE = 0.6f;    // … puis s'efface à cette vitesse (part de la barre par seconde)
    private static final float DUREE_SECOUSSE = 0.3f;
    private static final float AMPLITUDE_SECOUSSE = 5f;
    private static final float SEUIL_DANGER = 0.25f;
    private static final float CLIGNOTEMENTS_PAR_SECONDE = 4f;

    private static final Color COULEUR_TRACE = new Color(1f, 0.25f, 0.2f, 1f);
    private static final Color COULEUR_TOUCHE = new Color(1f, 0.45f, 0.45f, 1f);
    private static final Color COULEUR_KO = new Color(0.35f, 0.35f, 0.35f, 1f);

    // Rounds gagnés (2 ronds sous la barre, côté centre) et spécial disponible (#38)
    private static final float RAYON_ROND = 11f;
    private static final float RAYON_SPECIAL = 17f;
    private static final float ECART_ROND = 30f;
    private static final Color COULEUR_ROND_VIDE = new Color(0.15f, 0.15f, 0.18f, 0.9f);
    private static final Color COULEUR_ROND_GAGNE = new Color(1f, 0.82f, 0.2f, 1f);
    private static final Color COULEUR_BORD_ROND = new Color(0.9f, 0.85f, 0.7f, 1f);
    private static final Color COULEUR_SPECIAL_UTILISE = new Color(0.3f, 0.3f, 0.32f, 0.8f);

    private final Cote gauche;
    private final Cote droite;
    private final Texture rond;   // un disque blanc, teinté à l'affichage
    private float temps;

    /**
     * Charge le HUD des deux joueurs.
     *
     * @param dossierJ1 le dossier du dieu de J1 (à gauche)
     * @param dossierJ2 le dossier du dieu de J2 (à droite)
     */
    public Hud(String dossierJ1, String dossierJ2) {
        gauche = new Cote(dossierJ1, true);
        droite = new Cote(dossierJ2, false);
        Pixmap disque = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
        disque.setColor(Color.WHITE);
        disque.fillCircle(32, 32, 31);
        rond = new Texture(disque);
        rond.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        disque.dispose();
    }

    /**
     * Fait avancer les animations (en temps d'affichage : le modèle n'en dépend pas).
     *
     * @param delta temps écoulé depuis l'image précédente, en secondes
     * @param j1 le combattant de gauche
     * @param j2 le combattant de droite
     * @param roundsJ1 rounds gagnés par J1 (Match.points)
     * @param roundsJ2 rounds gagnés par J2
     */
    public void mettreAJour(float delta, Combattant j1, Combattant j2, int roundsJ1, int roundsJ2) {
        temps += delta;
        gauche.mettreAJour(delta, j1, roundsJ1);
        droite.mettreAJour(delta, j2, roundsJ2);
    }

    /**
     * Dessine le HUD en haut de l'écran. Le lot doit être ouvert ({@code begin}).
     *
     * @param lot le SpriteBatch, avec la projection de la caméra
     * @param gaucheEcran x du bord gauche de l'écran, dans le monde
     * @param largeurEcran largeur de l'écran, dans le monde
     * @param hautEcran y du haut de l'écran, dans le monde
     */
    public void dessiner(SpriteBatch lot, float gaucheEcran, float largeurEcran, float hautEcran) {
        gauche.dessiner(lot, gaucheEcran + MARGE, hautEcran - MARGE_HAUT, temps, rond);
        droite.dessiner(lot, gaucheEcran + largeurEcran - MARGE - droite.largeurBarre(), hautEcran - MARGE_HAUT, temps, rond);
        lot.setColor(Color.WHITE);
    }

    @Override
    public void dispose() {
        gauche.dispose();
        droite.dispose();
        rond.dispose();
    }

    /** Un côté du HUD : la barre et le portrait d'un joueur, et l'état de leurs animations. */
    private static final class Cote implements Disposable {

        private final boolean aGauche;
        private final Texture cadre;
        private final Texture vie;
        private final Texture portrait;
        private final int debutRemplissage;   // premier et dernier x du remplissage, dans hud_vie.png
        private final int finRemplissage;

        private float vieAffichee = 1f;
        private float trace = 1f;
        private float delaiTrace;
        private float secousse;
        private float vraieVie = 1f;
        private boolean ko;
        private int rounds;
        private boolean specialDisponible = true;

        Cote(String dossier, boolean aGauche) {
            this.aGauche = aGauche;
            String chemin = "combattants/" + dossier + "/";
            cadre = new Texture(chemin + "hud_barre.png");
            vie = new Texture(chemin + "hud_vie.png");
            portrait = new Texture(chemin + "hud_portrait.png");
            cadre.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            vie.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            portrait.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

            // Où commence et finit le remplissage : les colonnes qui ont au moins un pixel visible
            Pixmap pixels = new Pixmap(Gdx.files.internal(chemin + "hud_vie.png"));
            int debut = pixels.getWidth();
            int fin = -1;
            for (int x = 0; x < pixels.getWidth(); x++) {
                for (int y = 0; y < pixels.getHeight(); y++) {
                    if ((pixels.getPixel(x, y) & 0xFF) != 0) {   // RGBA8888 : l'alpha est l'octet de poids faible
                        debut = Math.min(debut, x);
                        fin = Math.max(fin, x);
                        break;
                    }
                }
            }
            pixels.dispose();
            debutRemplissage = debut;
            finRemplissage = fin;
        }

        float largeurBarre() {
            return cadre.getWidth() * ECHELLE;
        }

        void mettreAJour(float delta, Combattant combattant, int roundsGagnes) {
            rounds = roundsGagnes;
            specialDisponible = combattant.specialDisponible();
            float nouvelle = Math.max(0f, (float) combattant.vie() / combattant.vieMax());
            if (nouvelle < vraieVie) {               // un coup vient de toucher
                secousse = DUREE_SECOUSSE;
                delaiTrace = DELAI_TRACE;
            } else if (nouvelle > vraieVie) {        // nouveau round : la vie remonte, sans trace
                vieAffichee = nouvelle;
                trace = nouvelle;
            }
            vraieVie = nouvelle;
            ko = combattant.vie() == 0;

            vieAffichee += (vraieVie - vieAffichee) * Math.min(1f, VITESSE_VIE * delta);
            if (delaiTrace > 0) {
                delaiTrace -= delta;
            } else if (trace > vieAffichee) {
                trace = Math.max(vieAffichee, trace - VITESSE_TRACE * delta);
            }
            secousse = Math.max(0f, secousse - delta);
        }

        void dessiner(SpriteBatch lot, float x, float haut, float temps, Texture rond) {
            float force = secousse / DUREE_SECOUSSE;
            float dx = MathUtils.random(-1f, 1f) * AMPLITUDE_SECOUSSE * force;
            float dy = MathUtils.random(-1f, 1f) * AMPLITUDE_SECOUSSE * force;
            float hauteurBarre = cadre.getHeight() * ECHELLE;
            float y = haut - hauteurBarre;

            // 1. Le cadre, intérieur vide
            lot.setColor(Color.WHITE);
            lot.draw(cadre, x + dx, y + dy, largeurBarre(), hauteurBarre);

            // 2. La vie perdue, en rouge, puis la vie
            lot.setColor(COULEUR_TRACE);
            dessinerRemplissage(lot, x + dx, y + dy, trace);
            lot.setColor(vraieVie < SEUIL_DANGER && !ko ? clignotement(temps) : Color.WHITE);
            dessinerRemplissage(lot, x + dx, y + dy, vieAffichee);

            // 3. Le portrait, sous le bout extérieur de la barre
            float largeurPortrait = portrait.getWidth() / AGRANDI_PORTRAIT * ECHELLE;
            float hauteurPortrait = portrait.getHeight() / AGRANDI_PORTRAIT * ECHELLE;
            float px = aGauche ? x + ECHELLE * 4 : x + largeurBarre() - largeurPortrait - ECHELLE * 2;
            float py = y + ECHELLE - hauteurPortrait;
            lot.setColor(ko ? COULEUR_KO : force > 0 ? COULEUR_TOUCHE : Color.WHITE);
            lot.draw(portrait, px + dx, py + dy, largeurPortrait, hauteurPortrait);

            // 4. Sous la barre, côté centre de l'écran : les 2 rounds à gagner, puis le spécial
            float bordCentre = aGauche ? x + largeurBarre() : x;
            float sens = aGauche ? -1 : 1;            // on s'éloigne du centre de l'écran
            float yRonds = y - RAYON_SPECIAL - 4;
            for (int r = 0; r < Match.POINTS_POUR_GAGNER; r++) {
                float cx = bordCentre + sens * (ECART_ROND * (r + 1));
                dessinerRond(lot, rond, cx, yRonds, RAYON_ROND + 2, COULEUR_BORD_ROND);
                dessinerRond(lot, rond, cx, yRonds, RAYON_ROND, r < rounds ? COULEUR_ROND_GAGNE : COULEUR_ROND_VIDE);
            }
            float cxSpecial = bordCentre + sens * (ECART_ROND * (Match.POINTS_POUR_GAGNER + 1) + RAYON_SPECIAL);
            dessinerRond(lot, rond, cxSpecial, yRonds, RAYON_SPECIAL + 2, COULEUR_BORD_ROND);
            dessinerRond(lot, rond, cxSpecial, yRonds, RAYON_SPECIAL,
                    specialDisponible ? lueurSpecial(temps) : COULEUR_SPECIAL_UTILISE);
        }

        /** Un disque de centre (cx, cy), teinté. */
        private static void dessinerRond(SpriteBatch lot, Texture rond, float cx, float cy, float rayon, Color couleur) {
            lot.setColor(couleur);
            lot.draw(rond, cx - rayon, cy - rayon, 2 * rayon, 2 * rayon);
        }

        private final Color teinteSpecial = new Color();

        /** Le spécial disponible pulse doucement, du doré au blanc : on le remarque d'un coup d'œil. */
        private Color lueurSpecial(float temps) {
            float t = 0.5f + 0.5f * MathUtils.sin(temps * MathUtils.PI2 * 1.5f);
            return teinteSpecial.set(1f, 0.75f + 0.25f * t, 0.25f + 0.75f * t, 1f);
        }

        /** Le remplissage jusqu'à une part de la barre : J1 fond vers la gauche, J2 vers la droite. */
        private void dessinerRemplissage(SpriteBatch lot, float x, float y, float part) {
            int plein = finRemplissage - debutRemplissage + 1;
            int visible = Math.round(plein * Math.max(0f, Math.min(1f, part)));
            if (visible <= 0) {
                return;
            }
            int srcX = aGauche ? 0 : finRemplissage + 1 - visible;
            int srcLargeur = aGauche ? debutRemplissage + visible : vie.getWidth() - srcX;
            lot.draw(vie, x + srcX * ECHELLE, y, srcLargeur * ECHELLE, vie.getHeight() * ECHELLE,
                    srcX, 0, srcLargeur, vie.getHeight(), false, false);
        }

        private final Color teinteDanger = new Color();

        private Color clignotement(float temps) {
            float lumiere = 0.65f + 0.35f * MathUtils.sin(temps * MathUtils.PI2 * CLIGNOTEMENTS_PAR_SECONDE);
            return teinteDanger.set(1f, lumiere, lumiere, 1f);
        }

        @Override
        public void dispose() {
            cadre.dispose();
            vie.dispose();
            portrait.dispose();
        }
    }
}
