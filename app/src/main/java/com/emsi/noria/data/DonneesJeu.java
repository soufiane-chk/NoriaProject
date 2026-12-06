/*
 * Projet : NORIA – Les archives englouties
 * Fichier : DonneesJeu.java
 * Description : Données fictives du jeu initialisées en Java (collections) :
 *               les 5 villes du voyage (Fès, Chefchaouen, Marrakech, Essaouira, Merzouga),
 *               le carnet de voyage, les notes et la progression.
 *               Instance unique partagée par toutes les activités (pas encore de base de données).
 * Responsable(s) :
 * - EL AAMRANI Mustapha
 */
package com.emsi.noria.data;

import com.emsi.noria.R;
import com.emsi.noria.model.EtatSalle;
import com.emsi.noria.model.ModeJeu;
import com.emsi.noria.model.Preuve;
import com.emsi.noria.model.Salle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class DonneesJeu {

    /** Filtres proposés dans le Spinner de NiveauxActivity (même ordre que R.array.filtres_salles). */
    public static final int FILTRE_TOUTES = 0;
    public static final int FILTRE_OUVERTES = 1;
    public static final int FILTRE_RESOLUES = 2;
    public static final int FILTRE_VERROUILLEES = 3;

    private static DonneesJeu instance;

    private final List<Salle> salles = new ArrayList<>();
    /** Toutes les entrées possibles du carnet, indexées par identifiant. */
    private final Map<String, Preuve> catalogue = new HashMap<>();
    /** Identifiants découverts, dans l’ordre de découverte. */
    private final Set<String> idsDecouverts = new LinkedHashSet<>();
    private final List<Preuve> notes = new ArrayList<>();
    private int compteurNotes;

    private String nomJoueur = "";
    private ModeJeu modeCourant = ModeJeu.NORMAL;
    private long prochaineExpedition;

    private final PartieEnCours partieEnCours = new PartieEnCours();

    private DonneesJeu() {
        initialiserSalles();
    }

    public static synchronized DonneesJeu get() {
        if (instance == null) {
            instance = new DonneesJeu();
        }
        return instance;
    }

    // =====================================================================
    // Données du jeu : les 5 villes du voyage au Maroc
    // =====================================================================
    private void initialiserSalles() {
        salles.add(new Salle(1, R.string.s1_titre, R.string.s1_objectif, R.drawable.ic_ville_fes,
                R.color.ville_fes)
                .scene(R.string.s1_recit, R.string.s1_present, R.string.s1_releve)
                .objet("S1_O1", R.string.s1_o1_nom, R.string.s1_o1_desc)
                .objet("S1_O2", R.string.s1_o2_nom, R.string.s1_o2_desc)
                .objet("S1_O3", R.string.s1_o3_nom, R.string.s1_o3_desc)
                .etape1(R.string.s1_q1, R.array.s1_choix, 1)
                .etape2Texte(R.string.s1_q2, "zellige", "zelliges", "zellij", "zelige")
                .indices(R.array.s1_indices)
                .preuve("S1_P", R.string.s1_preuve_titre, R.string.s1_preuve_desc));

        salles.add(new Salle(2, R.string.s2_titre, R.string.s2_objectif, R.drawable.ic_ville_chefchaouen,
                R.color.ville_chefchaouen)
                .scene(R.string.s2_recit, R.string.s2_present, R.string.s2_releve)
                .objet("S2_O1", R.string.s2_o1_nom, R.string.s2_o1_desc)
                .objet("S2_O2", R.string.s2_o2_nom, R.string.s2_o2_desc)
                .objet("S2_O3", R.string.s2_o3_nom, R.string.s2_o3_desc)
                .etape1(R.string.s2_q1, R.array.s2_choix, 1)
                .etape2Texte(R.string.s2_q2, "thé à la menthe", "thé", "atay", "thé vert",
                        "thé marocain", "thé vert à la menthe")
                .indices(R.array.s2_indices)
                .preuve("S2_P", R.string.s2_preuve_titre, R.string.s2_preuve_desc));

        salles.add(new Salle(3, R.string.s3_titre, R.string.s3_objectif, R.drawable.ic_ville_marrakech,
                R.color.ville_marrakech)
                .scene(R.string.s3_recit, R.string.s3_present, R.string.s3_releve)
                .objet("S3_O1", R.string.s3_o1_nom, R.string.s3_o1_desc)
                .objet("S3_O2", R.string.s3_o2_nom, R.string.s3_o2_desc)
                .objet("S3_O3", R.string.s3_o3_nom, R.string.s3_o3_desc)
                .etape1(R.string.s3_q1, R.array.s3_choix, 1)
                .etape2Texte(R.string.s3_q2, "tajine", "tajines", "tagine", "tajin")
                .indices(R.array.s3_indices)
                .preuve("S3_P", R.string.s3_preuve_titre, R.string.s3_preuve_desc));

        salles.add(new Salle(4, R.string.s4_titre, R.string.s4_objectif, R.drawable.ic_ville_essaouira,
                R.color.ville_essaouira)
                .scene(R.string.s4_recit, R.string.s4_present, R.string.s4_releve)
                .objet("S4_O1", R.string.s4_o1_nom, R.string.s4_o1_desc)
                .objet("S4_O2", R.string.s4_o2_nom, R.string.s4_o2_desc)
                .objet("S4_O3", R.string.s4_o3_nom, R.string.s4_o3_desc)
                .etape1(R.string.s4_q1, R.array.s4_choix, 1)
                .etape2Texte(R.string.s4_q2, "argan", "huile d'argan", "huile argan")
                .indices(R.array.s4_indices)
                .preuve("S4_P", R.string.s4_preuve_titre, R.string.s4_preuve_desc));

        salles.add(new Salle(5, R.string.s5_titre, R.string.s5_objectif, R.drawable.ic_ville_merzouga,
                R.color.ville_merzouga)
                .scene(R.string.s5_recit, R.string.s5_present, R.string.s5_releve)
                .objet("S5_O1", R.string.s5_o1_nom, R.string.s5_o1_desc)
                .objet("S5_O2", R.string.s5_o2_nom, R.string.s5_o2_desc)
                .objet("S5_O3", R.string.s5_o3_nom, R.string.s5_o3_desc)
                .etape1(R.string.s5_q1, R.array.s5_choix, 1)
                .etape2Date(R.string.s5_q2, 6, 11, 1975)
                .indices(R.array.s5_indices)
                .preuve("S5_P", R.string.s5_preuve_titre, R.string.s5_preuve_desc));

        for (Salle salle : salles) {
            for (Preuve objet : salle.getObjets()) {
                catalogue.put(objet.getId(), objet);
            }
            catalogue.put(salle.getPreuveObtenue().getId(), salle.getPreuveObtenue());
        }
        // Seule la première salle est ouverte au départ
        salles.get(0).setEtat(EtatSalle.ACCESSIBLE);
    }

    // =====================================================================
    // Salles
    // =====================================================================
    public List<Salle> getSalles() {
        return salles;
    }

    public int getNombreSalles() {
        return salles.size();
    }

    /** @return la salle, ou null si l’identifiant est invalide */
    public Salle getSalle(int id) {
        for (Salle salle : salles) {
            if (salle.getId() == id) {
                return salle;
            }
        }
        return null;
    }

    public List<Salle> filtrerSalles(int filtre) {
        List<Salle> resultat = new ArrayList<>();
        for (Salle salle : salles) {
            boolean garder;
            switch (filtre) {
                case FILTRE_OUVERTES:
                    garder = salle.getEtat() == EtatSalle.ACCESSIBLE;
                    break;
                case FILTRE_RESOLUES:
                    garder = salle.getEtat() == EtatSalle.RESOLUE;
                    break;
                case FILTRE_VERROUILLEES:
                    garder = salle.getEtat() == EtatSalle.VERROUILLEE;
                    break;
                default:
                    garder = true;
            }
            if (garder) {
                resultat.add(salle);
            }
        }
        return resultat;
    }

    public int getNombreSallesResolues() {
        int total = 0;
        for (Salle salle : salles) {
            if (salle.getEtat() == EtatSalle.RESOLUE) {
                total++;
            }
        }
        return total;
    }

    /** Première salle ouverte non résolue (sinon la première salle). */
    public Salle getSalleConseillee() {
        for (Salle salle : salles) {
            if (salle.getEtat() == EtatSalle.ACCESSIBLE) {
                return salle;
            }
        }
        return salles.get(0);
    }

    /**
     * Marque une salle comme résolue : record, preuve ajoutée au carnet,
     * déblocage de la salle suivante.
     *
     * @return true si le score est un nouveau record
     */
    public boolean marquerResolue(int salleId, int score, int etoiles) {
        Salle salle = getSalle(salleId);
        if (salle == null) {
            return false;
        }
        boolean record = salle.enregistrerResultat(score, etoiles);
        idsDecouverts.add(salle.getPreuveObtenue().getId());
        Salle suivante = getSalle(salleId + 1);
        if (suivante != null && suivante.getEtat() == EtatSalle.VERROUILLEE) {
            suivante.setEtat(EtatSalle.ACCESSIBLE);
        }
        if (partieEnCours.salleId == salleId) {
            partieEnCours.effacer();
        }
        return record;
    }

    // =====================================================================
    // Carnet d’enquête
    // =====================================================================

    /** @return true si l’entrée vient d’être ajoutée, false si elle y était déjà */
    public boolean decouvrir(String idPreuve) {
        return catalogue.containsKey(idPreuve) && idsDecouverts.add(idPreuve);
    }

    public int getNombreDecouvertes() {
        return idsDecouverts.size();
    }

    public ArrayList<String> getIdsDecouverts() {
        return new ArrayList<>(idsDecouverts);
    }

    /** Convertit une liste d’identifiants (reçue par Intent) en entrées du carnet. */
    public List<Preuve> getPreuves(List<String> ids) {
        List<Preuve> resultat = new ArrayList<>();
        if (ids == null) {
            return resultat;
        }
        for (String id : ids) {
            Preuve preuve = catalogue.get(id);
            if (preuve != null) {
                resultat.add(preuve);
            }
        }
        return resultat;
    }

    public List<Preuve> getNotes() {
        return new ArrayList<>(notes);
    }

    public Preuve ajouterNote(String titre, String texte, int salleId) {
        compteurNotes++;
        Preuve note = new Preuve("NOTE_" + compteurNotes, salleId, titre, texte);
        notes.add(note);
        return note;
    }

    public int getProchainNumeroNote() {
        return compteurNotes + 1;
    }

    public boolean supprimerNote(Preuve note) {
        return notes.remove(note);
    }

    /** @return le nombre de notes effacées */
    public int effacerNotes() {
        int total = notes.size();
        notes.clear();
        return total;
    }

    // =====================================================================
    // Joueur, mode et expédition planifiée
    // =====================================================================
    public String getNomJoueur() {
        return nomJoueur;
    }

    public void setNomJoueur(String nomJoueur) {
        this.nomJoueur = nomJoueur == null ? "" : nomJoueur.trim();
    }

    public ModeJeu getModeCourant() {
        return modeCourant;
    }

    public void setModeCourant(ModeJeu modeCourant) {
        this.modeCourant = modeCourant;
    }

    /** @return date et heure en millisecondes, ou 0 si aucune expédition n’est planifiée */
    public long getProchaineExpedition() {
        return prochaineExpedition;
    }

    public void setProchaineExpedition(long millis) {
        this.prochaineExpedition = millis;
    }

    // =====================================================================
    // Partie en cours (pour le bouton « Reprendre » de l’accueil)
    // =====================================================================
    public PartieEnCours getPartieEnCours() {
        return partieEnCours;
    }

    public boolean aPartieEnCours() {
        return partieEnCours.salleId != 0 && getSalle(partieEnCours.salleId) != null;
    }

    /** Remet tout le jeu à zéro (salles, carnet, notes, partie en cours). */
    public void reinitialiser() {
        for (Salle salle : salles) {
            salle.reinitialiser(salle.getId() == 1);
        }
        idsDecouverts.clear();
        notes.clear();
        compteurNotes = 0;
        partieEnCours.effacer();
    }

    /** État sauvegardé de la salle quittée en cours de route. */
    public static final class PartieEnCours {
        public int salleId;
        public String mode = ModeJeu.NORMAL.name();
        public int etape = 1;
        public int erreurs;
        public int indicesUtilises;
        public long tempsMs;

        public void effacer() {
            salleId = 0;
            etape = 1;
            erreurs = 0;
            indicesUtilises = 0;
            tempsMs = 0;
        }
    }
}
