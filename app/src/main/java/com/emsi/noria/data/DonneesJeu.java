/*
 * Projet : NORIA – Le grand voyage au Maroc
 * Fichier : DonneesJeu.java
 * Description : Données fictives du jeu initialisées en Java (collections) :
 *               les 5 villes du voyage (Fès, Chefchaouen, Marrakech, Essaouira, Merzouga),
 *               le carnet de voyage, les notes et la progression.
 *               Instance unique partagée par toutes les activités, sauvegardée dans SQLite.
 * Responsable(s) :
 * - EL AAMRANI Mustapha
 */
package com.emsi.noria.data;

import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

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
    private final Context contexte;
    private final NoriaDatabase database;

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

    private DonneesJeu(Context context) {
        contexte = context.getApplicationContext();
        database = new NoriaDatabase(contexte);
        initialiserSalles();
        charger();
    }

    public static synchronized DonneesJeu get(Context context) {
        if (instance == null) {
            instance = new DonneesJeu(context);
        }
        return instance;
    }

    // Les données du joueur sont enregistrées ensemble dans une transaction.
    public void sauvegarder() {
        SQLiteDatabase db = database.getWritableDatabase();
        db.beginTransaction();
        try {
            // Effacer les tables enfants avant les villes (clés étrangères).
            db.delete("partie_en_cours", null, null);
            db.delete("decouvertes", null, null);
            db.delete("notes", null, null);
            db.delete("villes", null, null);
            db.delete("joueur", null, null);

            ContentValues joueur = new ContentValues();
            joueur.put("id", 1);
            joueur.put("nom", nomJoueur);
            joueur.put("mode", modeCourant.name());
            joueur.put("expedition", prochaineExpedition);
            joueur.put("compteur_notes", compteurNotes);
            db.insertOrThrow("joueur", null, joueur);

            for (Salle salle : salles) {
                ContentValues ville = new ContentValues();
                ville.put("id", salle.getId());
                ville.put("nom", contexte.getString(salle.getTitreRes()));
                ville.put("etat", salle.getEtat().name());
                ville.put("score", salle.getMeilleurScore());
                ville.put("etoiles", salle.getMeilleuresEtoiles());
                db.insertOrThrow("villes", null, ville);
            }

            int ordre = 0;
            for (String id : idsDecouverts) {
                Preuve preuve = catalogue.get(id);
                ContentValues valeurs = new ContentValues();
                valeurs.put("id", id);
                valeurs.put("ville_id", preuve.getSalleId());
                valeurs.put("type", preuve.getType().name());
                valeurs.put("ordre", ordre++);
                db.insertOrThrow("decouvertes", null, valeurs);
            }

            ordre = 0;
            for (Preuve note : notes) {
                ContentValues valeurs = new ContentValues();
                valeurs.put("id", note.getId());
                valeurs.put("ville_id", note.getSalleId());
                valeurs.put("titre", note.getTitre(contexte));
                valeurs.put("texte", note.getDescription(contexte));
                valeurs.put("ordre", ordre++);
                db.insertOrThrow("notes", null, valeurs);
            }

            if (aPartieEnCours()) {
                ContentValues partie = new ContentValues();
                partie.put("id", 1);
                partie.put("ville_id", partieEnCours.salleId);
                partie.put("mode", partieEnCours.mode);
                partie.put("etape", partieEnCours.etape);
                partie.put("erreurs", partieEnCours.erreurs);
                partie.put("indices", partieEnCours.indicesUtilises);
                partie.put("temps_ms", partieEnCours.tempsMs);
                partie.put("reponse", partieEnCours.reponse);
                partie.put("choix", partieEnCours.choix);
                partie.put("guide", partieEnCours.guide ? 1 : 0);
                partie.put("heure", partieEnCours.heure);
                partie.put("minute", partieEnCours.minute);
                partie.put("jour", partieEnCours.jour);
                partie.put("mois", partieEnCours.mois);
                partie.put("annee", partieEnCours.annee);
                db.insertOrThrow("partie_en_cours", null, partie);
            }

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    // Lecture des tables à l'ouverture de l'application.
    private void charger() {
        SQLiteDatabase db = database.getReadableDatabase();
        boolean dejaInitialisee;
        try (Cursor c = db.query("joueur", null, null, null, null, null, null)) {
            dejaInitialisee = c.moveToFirst();
            if (dejaInitialisee) {
                nomJoueur = texte(c, "nom");
                modeCourant = ModeJeu.depuisNom(texte(c, "mode"));
                prochaineExpedition = c.getLong(c.getColumnIndexOrThrow("expedition"));
                compteurNotes = entier(c, "compteur_notes");
            }
        }

        if (!dejaInitialisee) {
            // Reprendre une ancienne sauvegarde si l'application a été mise à jour.
            chargerAnciennesPreferences();
            sauvegarder();
            return;
        }

        try (Cursor c = db.query("villes", null, null, null, null, null, "id")) {
            while (c.moveToNext()) {
                Salle salle = getSalle(entier(c, "id"));
                if (salle != null) {
                    EtatSalle etat = EtatSalle.valueOf(texte(c, "etat"));
                    salle.setEtat(etat);
                    if (etat == EtatSalle.RESOLUE) {
                        salle.enregistrerResultat(entier(c, "score"), entier(c, "etoiles"));
                    }
                }
            }
        }
        try (Cursor c = db.query("decouvertes", null, null, null, null, null, "ordre")) {
            while (c.moveToNext()) {
                String id = texte(c, "id");
                if (catalogue.containsKey(id)) {
                    idsDecouverts.add(id);
                }
            }
        }
        try (Cursor c = db.query("notes", null, null, null, null, null, "ordre")) {
            while (c.moveToNext()) {
                notes.add(new Preuve(texte(c, "id"), entier(c, "ville_id"),
                        texte(c, "titre"), texte(c, "texte")));
            }
        }
        try (Cursor c = db.query("partie_en_cours", null, null, null, null, null, null)) {
            if (c.moveToFirst()) {
                partieEnCours.salleId = entier(c, "ville_id");
                partieEnCours.mode = texte(c, "mode");
                partieEnCours.etape = entier(c, "etape");
                partieEnCours.erreurs = entier(c, "erreurs");
                partieEnCours.indicesUtilises = entier(c, "indices");
                partieEnCours.tempsMs = c.getLong(c.getColumnIndexOrThrow("temps_ms"));
                partieEnCours.reponse = texte(c, "reponse");
                partieEnCours.choix = entier(c, "choix");
                partieEnCours.guide = entier(c, "guide") == 1;
                partieEnCours.heure = entier(c, "heure");
                partieEnCours.minute = entier(c, "minute");
                partieEnCours.jour = entier(c, "jour");
                partieEnCours.mois = entier(c, "mois");
                partieEnCours.annee = entier(c, "annee");
            }
        }
    }

    private static String texte(Cursor c, String colonne) {
        return c.getString(c.getColumnIndexOrThrow(colonne));
    }

    private static int entier(Cursor c, String colonne) {
        return c.getInt(c.getColumnIndexOrThrow(colonne));
    }

    // Import unique des données de la version précédente (aucune nouvelle écriture).
    private void chargerAnciennesPreferences() {
        SharedPreferences preferences = contexte.getSharedPreferences(
                "noria_progression", Context.MODE_PRIVATE);
        nomJoueur = preferences.getString("joueur", "");
        modeCourant = ModeJeu.depuisNom(preferences.getString("mode", "NORMAL"));
        prochaineExpedition = preferences.getLong("expedition", 0);
        compteurNotes = preferences.getInt("compteur_notes", 0);

        for (Salle salle : salles) {
            String cle = "ville_" + salle.getId() + "_";
            EtatSalle etat = EtatSalle.valueOf(
                    preferences.getString(cle + "etat", salle.getEtat().name()));
            salle.setEtat(etat);
            if (etat == EtatSalle.RESOLUE) {
                salle.enregistrerResultat(preferences.getInt(cle + "score", 0),
                        preferences.getInt(cle + "etoiles", 0));
            }
        }

        try {
            JSONArray decouvertes = new JSONArray(preferences.getString("decouvertes", "[]"));
            for (int i = 0; i < decouvertes.length(); i++) {
                String id = decouvertes.getString(i);
                if (catalogue.containsKey(id)) {
                    idsDecouverts.add(id);
                }
            }
            JSONArray tableauNotes = new JSONArray(preferences.getString("notes", "[]"));
            for (int i = 0; i < tableauNotes.length(); i++) {
                JSONObject objet = tableauNotes.getJSONObject(i);
                notes.add(new Preuve(objet.getString("id"), objet.getInt("ville"),
                        objet.getString("titre"), objet.getString("texte")));
            }
        } catch (JSONException e) {
            Log.e("NORIA", "Impossible de lire une partie du carnet", e);
        }

        partieEnCours.salleId = preferences.getInt("partie_ville", 0);
        partieEnCours.mode = preferences.getString("partie_mode", "NORMAL");
        partieEnCours.etape = preferences.getInt("partie_etape", 1);
        partieEnCours.erreurs = preferences.getInt("partie_erreurs", 0);
        partieEnCours.indicesUtilises = preferences.getInt("partie_indices", 0);
        partieEnCours.tempsMs = preferences.getLong("partie_temps", 0);
        partieEnCours.reponse = preferences.getString("partie_reponse", "");
        partieEnCours.choix = preferences.getInt("partie_choix", -1);
        partieEnCours.guide = preferences.getBoolean("partie_guide", false);
        partieEnCours.heure = preferences.getInt("partie_heure", -1);
        partieEnCours.minute = preferences.getInt("partie_minute", -1);
        partieEnCours.jour = preferences.getInt("partie_jour", -1);
        partieEnCours.mois = preferences.getInt("partie_mois", -1);
        partieEnCours.annee = preferences.getInt("partie_annee", -1);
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
                .etape1(R.string.s1_q1, R.array.s1_choix, 0)
                .etape2Texte(R.string.s1_q2, "zellige", "zelliges", "zellij", "zelige")
                .indices(R.array.s1_indices)
                .preuve("S1_P", R.string.s1_preuve_titre, R.string.s1_preuve_desc));

        salles.add(new Salle(2, R.string.s2_titre, R.string.s2_objectif, R.drawable.ic_ville_chefchaouen,
                R.color.ville_chefchaouen)
                .scene(R.string.s2_recit, R.string.s2_present, R.string.s2_releve)
                .objet("S2_O1", R.string.s2_o1_nom, R.string.s2_o1_desc)
                .objet("S2_O2", R.string.s2_o2_nom, R.string.s2_o2_desc)
                .objet("S2_O3", R.string.s2_o3_nom, R.string.s2_o3_desc)
                .etape1(R.string.s2_q1, R.array.s2_choix, 2)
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
                .etape1(R.string.s4_q1, R.array.s4_choix, 3)
                .etape2Texte(R.string.s4_q2, "argan", "huile d'argan", "huile argan")
                .indices(R.array.s4_indices)
                .preuve("S4_P", R.string.s4_preuve_titre, R.string.s4_preuve_desc));

        salles.add(new Salle(5, R.string.s5_titre, R.string.s5_objectif, R.drawable.ic_ville_merzouga,
                R.color.ville_merzouga)
                .scene(R.string.s5_recit, R.string.s5_present, R.string.s5_releve)
                .objet("S5_O1", R.string.s5_o1_nom, R.string.s5_o1_desc)
                .objet("S5_O2", R.string.s5_o2_nom, R.string.s5_o2_desc)
                .objet("S5_O3", R.string.s5_o3_nom, R.string.s5_o3_desc)
                .etape1(R.string.s5_q1, R.array.s5_choix, 0)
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
        sauvegarder();
        return record;
    }

    // =====================================================================
    // Carnet d’enquête
    // =====================================================================

    /** @return true si l’entrée vient d’être ajoutée, false si elle y était déjà */
    public boolean decouvrir(String idPreuve) {
        boolean ajoute = catalogue.containsKey(idPreuve) && idsDecouverts.add(idPreuve);
        if (ajoute) {
            sauvegarder();
        }
        return ajoute;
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
        sauvegarder();
        return note;
    }

    public int getProchainNumeroNote() {
        return compteurNotes + 1;
    }

    public boolean supprimerNote(Preuve note) {
        boolean supprime = notes.remove(note);
        if (supprime) {
            sauvegarder();
        }
        return supprime;
    }

    /** @return le nombre de notes effacées */
    public int effacerNotes() {
        int total = notes.size();
        notes.clear();
        sauvegarder();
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
        sauvegarder();
    }

    public ModeJeu getModeCourant() {
        return modeCourant;
    }

    public void setModeCourant(ModeJeu modeCourant) {
        this.modeCourant = modeCourant;
        sauvegarder();
    }

    /** @return date et heure en millisecondes, ou 0 si aucune expédition n’est planifiée */
    public long getProchaineExpedition() {
        return prochaineExpedition;
    }

    public void setProchaineExpedition(long millis) {
        this.prochaineExpedition = millis;
        sauvegarder();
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
        sauvegarder();
    }

    /** État sauvegardé de la salle quittée en cours de route. */
    public static final class PartieEnCours {
        public int salleId;
        public String mode = ModeJeu.NORMAL.name();
        public int etape = 1;
        public int erreurs;
        public int indicesUtilises;
        public long tempsMs;
        public String reponse = "";
        public int choix = -1;
        public boolean guide;
        public int heure = -1;
        public int minute = -1;
        public int jour = -1;
        public int mois = -1;
        public int annee = -1;

        public void effacer() {
            salleId = 0;
            etape = 1;
            erreurs = 0;
            indicesUtilises = 0;
            tempsMs = 0;
            mode = ModeJeu.NORMAL.name();
            reponse = "";
            choix = -1;
            guide = false;
            heure = minute = jour = mois = annee = -1;
        }
    }
}
