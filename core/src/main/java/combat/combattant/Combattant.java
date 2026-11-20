// Combattant.java — issues #12, #27
// Package : combat.combattant
// Rôle : un combattant : position, vie, état courant, coups
package combat.combattant;

import combat.collision.Boite;
import combat.coup.Coup;
import combat.coup.CoupsNormaux;
import combat.inputs.EntreeJeu;
import combat.inputs.EntreeRelative;
import combat.inputs.InputTranslator;
import combat.moteur.Participant;
import java.util.EnumSet;
import java.util.Set;

/**
 * Un combattant piloté par son état courant (patron État).
 *
 * <p>Il range ce qui dure d'un état à l'autre : vie, position, vitesse verticale, sens du regard
 * et touches. L'état, lui, décide à chaque tick de ce qu'il fait et de l'état suivant.</p>
 *
 * <p>Repère : x est le milieu du corps, y ses pieds (y vers le haut, sol à 0).</p>
 */
public class Combattant implements Participant {

    private final Statistiques statistiques;
    private final float xDepart;
    private final SourceEntrees source;
    private final CoupsNormaux coups;
    private Set<EntreeJeu> touches = EnumSet.noneOf(EntreeJeu.class);
    private Set<EntreeJeu> touchesPrecedentes = EnumSet.noneOf(EntreeJeu.class);
    private final Set<EntreeJeu> appuisEnAttente = EnumSet.noneOf(EntreeJeu.class);
    // Double appui (dash, #75) : le dernier appui sur gauche ou droite, et le tick où il a eu lieu
    private long ticksLus;
    private EntreeJeu dernierAppuiHorizontal;
    private long tickDernierAppuiHorizontal;
    private int dashEnAttente;
    private boolean specialDisponible = true;   // le spécial sert une fois par round (#38)
    private int vie;
    private float x;
    private float xAvantTick;   // position au début du tick : qui s'est éloigné ? (écart maximal)
    private float y;
    private float vitesseY;
    private boolean regardeVersDroite;
    private EtatCombattant etat;

    /**
     * Crée un combattant avec les coups de référence de Poséidon ({@link CoupsNormaux#POSEIDON}).
     *
     * @param vieMax vie maximale du combattant
     * @param xDepart position de départ ({@link Physique#X_DEPART_J1} ou {@link Physique#X_DEPART_J2})
     * @param source d'où viennent les touches appuyées (clavier, manette, IA ou test)
     */
    public Combattant(int vieMax, float xDepart, SourceEntrees source) {
        this(vieMax, xDepart, source, CoupsNormaux.POSEIDON);
    }

    /**
     * Crée un combattant avec les statistiques de Poséidon ({@link Physique#VITESSE_AVANT},
     * {@link Physique#VITESSE_ARRIERE}) et la vie donnée. Gardé pour le code et les tests écrits
     * avant les statistiques (#27).
     *
     * @param vieMax vie maximale du combattant
     * @param xDepart position de départ ({@link Physique#X_DEPART_J1} ou {@link Physique#X_DEPART_J2})
     * @param source d'où viennent les touches appuyées (clavier, manette, IA ou test)
     * @param coups ses coups normaux (poing, pied ; debout, accroupi, sauté)
     */
    public Combattant(int vieMax, float xDepart, SourceEntrees source, CoupsNormaux coups) {
        this(new Statistiques("Poséidon", vieMax, Physique.VITESSE_AVANT, Physique.VITESSE_ARRIERE),
                xDepart, source, coups);
    }

    /**
     * Crée un combattant debout, avec toute sa vie, à sa position de départ.
     *
     * @param statistiques ce qui lui est propre : nom, vie, vitesses
     * @param xDepart position de départ ({@link Physique#X_DEPART_J1} ou {@link Physique#X_DEPART_J2})
     * @param source d'où viennent les touches appuyées (clavier, manette, IA ou test)
     * @param coups ses coups normaux (poing, pied ; debout, accroupi, sauté)
     */
    public Combattant(Statistiques statistiques, float xDepart, SourceEntrees source, CoupsNormaux coups) {
        this.statistiques = statistiques;
        this.xDepart = xDepart;
        this.source = source;
        this.coups = coups;
        nouveauRound();
    }


    // --- Participant : ce que le Match appelle ---

    /**
     * Lit les touches tenues. Les touches qui viennent d'être appuyées sont gardées jusqu'au
     * prochain tick joué : un bouton appuyé pendant le gel (hitstop) n'est donc pas perdu.
     */
    @Override
    public void lireEntrees() {
        ticksLus++;
        touchesPrecedentes = touches;
        touches = EnumSet.noneOf(EntreeJeu.class);
        touches.addAll(source.touchesAppuyees());
        for (EntreeJeu touche : touches) {
            if (!touchesPrecedentes.contains(touche)) {
                appuisEnAttente.add(touche);
                if (touche == EntreeJeu.GAUCHE || touche == EntreeJeu.DROITE) {
                    noterAppuiHorizontal(touche);
                }
            }
        }
    }

    /**
     * Reconnaît le double appui d'un dash : la même direction appuyée deux fois en moins de
     * {@link Physique#DELAI_DOUBLE_APPUI} ticks, sans autre direction horizontale entre les deux.
     * Avant ou arrière se décide au second appui, selon le sens du regard.
     */
    private void noterAppuiHorizontal(EntreeJeu touche) {
        boolean doubleAppui = touche == dernierAppuiHorizontal
                && ticksLus - tickDernierAppuiHorizontal <= Physique.DELAI_DOUBLE_APPUI;
        if (doubleAppui) {
            dashEnAttente = InputTranslator.traduire(touche, regardeVersDroite) == EntreeRelative.AVANT ? 1 : -1;
            dernierAppuiHorizontal = null;   // un troisième appui ne relance pas un dash tout seul
        } else {
            dernierAppuiHorizontal = touche;
            tickDernierAppuiHorizontal = ticksLus;
        }
    }

    /**
     * Joue un tick : l'état décide de la suite, puis les appuis en attente (et un dash demandé)
     * sont consommés.
     */
    @Override
    public void tick() {
        xAvantTick = x;
        etat = etat.tick(this);
        appuisEnAttente.clear();
        dashEnAttente = 0;
    }

    @Override
    public void nouveauRound() {
        vie = statistiques.vieMax();
        x = xDepart;
        xAvantTick = xDepart;
        y = 0;
        vitesseY = 0;
        regardeVersDroite = xDepart <= Physique.CENTRE_ARENE;
        touches = EnumSet.noneOf(EntreeJeu.class);
        touchesPrecedentes = EnumSet.noneOf(EntreeJeu.class);
        appuisEnAttente.clear();
        ticksLus = 0;
        dernierAppuiHorizontal = null;
        dashEnAttente = 0;
        specialDisponible = true;
        etat = new Debout();
    }

    @Override
    public int vie() {
        return vie;
    }

    @Override
    public int vieMax() {
        return statistiques.vieMax();
    }

    /**
     * Ses statistiques : nom, vie, vitesses (#27).
     *
     * @return les statistiques de ce combattant
     */
    public Statistiques statistiques() {
        return statistiques;
    }

    @Override
    public float x() {
        return x;
    }

    /**
     * Indique si le spécial peut encore servir dans ce round.
     *
     * @return vrai s'il n'a pas encore été utilisé depuis le début du round
     */
    public boolean specialDisponible() {
        return specialDisponible;
    }

    /**
     * Utilise le spécial, s'il est encore disponible : il ne sert qu'une fois par round, qu'il
     * touche ou non. Il revient au round suivant ({@link #nouveauRound()}).
     *
     * @return vrai s'il était disponible (il ne l'est plus), faux s'il a déjà servi
     */
    public boolean utiliserSpecial() {
        if (!specialDisponible) {
            return false;
        }
        specialDisponible = false;
        return true;
    }

    /**
     * Position au début du tick en cours, avant que l'état, les coups et les poussées ne le
     * déplacent. Sert à savoir qui s'est éloigné de l'autre (écart maximal).
     *
     * @return la position x au début du tick
     */
    public float xAvantTick() {
        return xAvantTick;
    }

    @Override
    public float y() {
        return y;
    }

    // --- Touches : ce que les états demandent ---

    /**
     * Indique si une touche est tenue pendant ce tick.
     *
     * @param touche la touche abstraite
     * @return vrai si elle est appuyée
     */
    public boolean appuie(EntreeJeu touche) {
        return touches.contains(touche);
    }

    /**
     * Indique si une direction relative (avant, arrière…) est tenue, selon le sens du regard.
     *
     * @param direction la direction relative
     * @return vrai si une touche tenue correspond à cette direction
     */
    public boolean appuie(EntreeRelative direction) {
        for (EntreeJeu touche : touches) {
            if (InputTranslator.traduire(touche, regardeVersDroite) == direction) {
                return true;
            }
        }
        return false;
    }

    /**
     * Indique si une touche a été appuyée depuis le dernier tick joué (même si elle a été
     * relâchée entre-temps, pendant un gel). Compté en ticks du modèle, pas en images affichées.
     *
     * @param touche la touche abstraite
     * @return vrai si elle vient d'être appuyée
     */
    public boolean vientDAppuyer(EntreeJeu touche) {
        return appuisEnAttente.contains(touche);
    }

    /**
     * Indique si un double appui (dash) vient d'être fait depuis le dernier tick joué. Comme
     * {@link #vientDAppuyer(EntreeJeu)}, il n'est pas perdu s'il arrive pendant un gel.
     *
     * @return 1 pour un dash avant, -1 pour un dash arrière, 0 si aucun
     */
    public int dashDemande() {
        return dashEnAttente;
    }

    /**
     * Direction horizontale tenue, relative au sens du regard.
     *
     * @return 1 pour avant, -1 pour arrière, 0 si aucune ou les deux
     */
    public int directionRelative() {
        boolean avant = appuie(EntreeRelative.AVANT);
        boolean arriere = appuie(EntreeRelative.ARRIERE);
        if (avant == arriere) {
            return 0;
        }
        return avant ? 1 : -1;
    }

    // --- Déplacements ---

    /**
     * Déplace le combattant à l'horizontale, sans sortir de l'arène (murs aux deux bords).
     *
     * @param dx déplacement en pixels du monde (positif : vers la droite)
     */
    public void deplacer(float dx) {
        float demiLargeur = Physique.LARGEUR_CORPS / 2;
        x = Math.max(demiLargeur, Math.min(Physique.LARGEUR_ARENE - demiLargeur, x + dx));
    }

    /**
     * Change une valeur « vers l'avant » en valeur dans le monde.
     *
     * @param relatif valeur positive vers l'avant, négative vers l'arrière
     * @return la même valeur, positive vers la droite
     */
    float versLeMonde(float relatif) {
        return regardeVersDroite ? relatif : -relatif;
    }

    /**
     * Donne une vitesse verticale au combattant (départ d'un saut).
     *
     * @param vitesse vitesse vers le haut, en pixels par tick
     */
    void decoller(float vitesse) {
        vitesseY = vitesse;
    }

    /**
     * Un tick de gravité : monte ou descend, puis la vitesse verticale baisse.
     * Sans effet s'il est déjà au sol.
     *
     * @return vrai s'il est au sol après ce tick
     */
    boolean appliquerGravite() {
        y += vitesseY;
        vitesseY -= Physique.GRAVITE;
        if (y <= 0) {
            y = 0;
            vitesseY = 0;
            return true;
        }
        return false;
    }

    /**
     * Se tourne vers l'adversaire, si l'état le permet (au sol, hors coup et hors hitstun).
     * À appeler à chaque tick, une fois que les deux combattants ont bougé.
     *
     * @param xAdversaire position de l'adversaire
     */
    public void regarderVers(float xAdversaire) {
        if (etat.peutSeRetourner() && xAdversaire != x) {
            regardeVersDroite = xAdversaire > x;
        }
    }

    // --- Coups reçus ---

    /**
     * Reçoit un coup qui ne fait pas tomber. Voir {@link #subirCoup(Coup, Combattant, boolean)}.
     *
     * @param coup le coup reçu (dégâts, hitstun, blockstun, recul, hauteur)
     * @param attaquant celui qui frappe (son sens du regard donne le sens du recul)
     * @return vrai si le coup est bloqué
     */
    public boolean subirCoup(Coup coup, Combattant attaquant) {
        return subirCoup(coup, attaquant, false);
    }

    /**
     * Reçoit un coup : repoussé dans le sens où regarde l'attaquant, puis garde si le combattant
     * le peut, tient arrière et que la hauteur du coup le permet ; sinon dégâts et hitstun.
     * Pas de garde en l'air, ni pendant un coup ou un hitstun (GDD § 5.4).
     * Un combattant à terre ({@link EtatCombattant#estInvulnerable()}) ne reçoit rien.
     *
     * @param coup le coup reçu (dégâts, hitstun, blockstun, recul, hauteur)
     * @param attaquant celui qui frappe (son sens du regard donne le sens du recul)
     * @param faitTomber vrai si le coup le met à terre (le spécial) : invulnérable pendant le hitstun
     * @return vrai si le coup est bloqué
     */
    public boolean subirCoup(Coup coup, Combattant attaquant, boolean faitTomber) {
        // 1. Déjà K.O. ou à terre : il ne reçoit plus de coups
        if (vie == 0 || estInvulnerable()) {
            return false;
        }

        // 2. Le coup le repousse dans le sens où regarde l'attaquant (sans traverser le mur)
        deplacer(attaquant.regardeVersDroite() ? coup.recul() : -coup.recul());

        // 3. Garde : il le peut, il tient arrière, et la hauteur du coup le permet
        boolean accroupi = appuie(EntreeJeu.BAS);
        if (etat.peutSeGarder() && appuie(EntreeRelative.ARRIERE) && coup.estBloque(accroupi)) {
            etat = new Garde(coup.frameData().blockstun(), accroupi);
            return true;
        }

        // 4. Sinon : dégâts, puis hitstun, à terre ou non (ou K.O., géré par subirDegats)
        subirDegats(coup.degats());
        if (vie > 0) {
            etat = new Touche(coup.frameData().hitstun(), faitTomber);
        }
        return false;
    }

    /**
     * Indique s'il ne peut pas être touché en ce moment (à terre).
     *
     * @return vrai s'il est invulnérable
     */
    public boolean estInvulnerable() {
        return etat.estInvulnerable();
    }

    /**
     * Retire des points de vie (jamais en dessous de 0). À 0, le combattant est K.O.
     *
     * @param degats points de vie perdus
     */
    public void subirDegats(int degats) {
        vie = Math.max(0, vie - degats);
        if (vie == 0) {
            etat = new KO();
        }
    }

    /** Fin du match : le gagnant prend la pose de victoire. */
    public void gagner() {
        etat = new Victoire();
    }

    // --- Lecture (tests, collisions, vue) ---

    /**
     * État courant (pour les tests et la vue).
     *
     * @return l'état du combattant
     */
    public EtatCombattant etat() {
        return etat;
    }

    /**
     * Le corps dans le monde, là où il peut être touché (hurtbox). Centré sur x, des pieds
     * jusqu'en haut ; sa hauteur dépend de l'état (debout, accroupi, en l'air, allongé).
     *
     * @return la hurtbox en pixels du monde
     */
    public Boite hurtbox() {
        return new Boite(x - largeurCorps() / 2, y, largeurCorps(), hauteurCorps());
    }

    /**
     * La boîte qui empêche de traverser l'adversaire (pushbox). Pour l'instant, c'est le corps,
     * comme la hurtbox ; elle pourra devenir plus étroite si le réglage (#21) le demande.
     *
     * @return la pushbox en pixels du monde
     */
    public Boite pushbox() {
        return hurtbox();
    }

    /**
     * La hitbox du coup en cours, placée dans le monde selon la position et le sens du regard.
     *
     * @return la hitbox, ou {@code null} s'il ne joue pas de coup ou si le coup ne peut pas
     *     toucher à ce tick (démarrage, récupération, ou il a déjà touché)
     */
    public Boite hitboxActive() {
        if (etat instanceof EtatAttaque attaque && attaque.peutToucher()) {
            return attaque.coup().hitbox().enMonde(x, y, regardeVersDroite);
        }
        return null;
    }

    /**
     * Ses coups normaux (ce que les états d'attaque vont jouer).
     *
     * @return poing, pied ; debout, accroupi, sauté
     */
    public CoupsNormaux coups() {
        return coups;
    }

    /**
     * Sens du regard.
     *
     * @return vrai s'il regarde vers la droite
     */
    public boolean regardeVersDroite() {
        return regardeVersDroite;
    }

    /**
     * Largeur de la boîte de corps.
     *
     * @return la largeur en pixels du monde
     */
    @Override 
    public float largeurCorps() {
        return Physique.LARGEUR_CORPS;
    }

    /**
     * Hauteur de la boîte de corps, selon l'état (debout, accroupi, en l'air, allongé).
     *
     * @return la hauteur en pixels du monde
     */
    @Override 
    public float hauteurCorps() {
        return etat.hauteurCorps();
    }
}
