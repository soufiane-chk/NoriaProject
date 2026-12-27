/*
 * Projet : NORIA – Le grand voyage au Maroc
 * Fichier : JeuActivity.java
 * Description : Interface de jeu d’une ville (F3) : illustration et guide du voyageur
 *               (CheckBox + FrameLayout), lieux à découvrir (PopupMenu), énigme en deux
 *               étapes (question de culture en RadioButton, puis devinette « Qui suis-je ? »
 *               en EditText ou date en DatePickerDialog), indices (AlertDialog), carnet,
 *               chronomètre.
 *               Activité choisie pour la manipulation du cycle de vie : toutes les
 *               méthodes sont redéfinies et l’état est conservé lors d’une rotation.
 * Responsable(s) :
 * - CHAKIR Soufiane
 */
package com.emsi.noria;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Chronometer;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.appcompat.widget.Toolbar;

import com.emsi.noria.data.DonneesJeu;
import com.emsi.noria.model.ModeJeu;
import com.emsi.noria.model.Preuve;
import com.emsi.noria.model.Salle;
import com.emsi.noria.model.TypeReponse;
import com.emsi.noria.util.Extras;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class JeuActivity extends AppCompatActivity {

    private static final String TAG = "NORIA_CYCLE_VIE";
    private static final int TAILLE_MAX_JOURNAL = 40;
    /** Journal partagé entre les instances : il survit à la recréation lors d’une rotation. */
    private static final List<String> JOURNAL = new ArrayList<>();

    // Clés de sauvegarde de l’état (onSaveInstanceState)
    private static final String CLE_ETAPE = "etape";
    private static final String CLE_ERREURS = "erreurs";
    private static final String CLE_INDICES = "indices";
    private static final String CLE_TEMPS = "temps_ms";
    private static final String CLE_HEURE = "heure";
    private static final String CLE_MINUTE = "minute";
    private static final String CLE_JOUR = "jour";
    private static final String CLE_MOIS = "mois";
    private static final String CLE_ANNEE = "annee";

    private DonneesJeu donnees;
    private Salle salle;
    private ModeJeu mode;

    // État de la partie
    private int etape = 1;
    private int erreurs;
    private int indicesUtilises;
    private long tempsAccumuleMs;
    private boolean chronoEnMarche;
    private boolean salleTerminee;
    private int heureChoisie = -1;
    private int minuteChoisie = -1;
    private int jourChoisi = -1;
    private int moisChoisi = -1;
    private int anneeChoisie = -1;

    // Vues
    private ScrollView scrollJeu;
    private View coucheReleve;
    private TextView txtBadgeScene;
    private CheckBox chkReleve;
    private TextView txtDescriptionScene;
    private TextView txtEtape;
    private TextView txtQuestion;
    private RadioGroup groupeChoix;
    private final RadioButton[] radiosChoix = new RadioButton[4];
    private View zoneEtape2;
    private EditText editReponse;
    private Button btnChoisirValeur;
    private TextView txtValeurChoisie;
    private Button btnIndice;
    private Chronometer chrono;
    private TextView txtErreurs;
    private TextView txtCompteurCarnet;

    // =====================================================================
    // Cycle de vie
    // =====================================================================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        journaliser(savedInstanceState == null ? "onCreate" : "onCreate (état restauré)");
        setContentView(R.layout.activity_jeu);

        donnees = DonneesJeu.get(this);
        // Données reçues : identifiant du niveau (getIntExtra) et mode (getStringExtra)
        int niveauId = getIntent().getIntExtra(Extras.NIVEAU_ID, 1);
        mode = ModeJeu.depuisNom(getIntent().getStringExtra(Extras.MODE));
        Salle salleDemandee = donnees.getSalle(niveauId);
        if (salleDemandee == null || !salleDemandee.estJouable()) {
            Toast.makeText(this, R.string.salle_introuvable, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        salle = salleDemandee;

        configurerToolbar();
        lierVues();
        remplirSalle();
        configurerEcouteurs();

        if (savedInstanceState != null) {
            restaurerEtat(savedInstanceState);
        } else if (getIntent().getBooleanExtra(Extras.REPRENDRE, false)
                && donnees.getPartieEnCours().salleId == salle.getId()) {
            restaurerPartieEnCours();
            Toast.makeText(this, getString(R.string.jeu_partie_reprise, etape),
                    Toast.LENGTH_SHORT).show();
        } else if (getIntent().getBooleanExtra(Extras.NOUVELLE_TENTATIVE, false)) {
            Toast.makeText(this, getString(R.string.jeu_nouvelle_tentative,
                    salle.getMeilleurScore()), Toast.LENGTH_SHORT).show();
        }

        afficherReleve(chkReleve.isChecked());
        actualiserEtape();
        actualiserCompteurs();
        if (savedInstanceState == null) {
            enregistrerPartieEnCours();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        journaliser("onStart");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        journaliser("onRestart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        journaliser("onResume");
        if (salle != null && !salleTerminee) {
            demarrerChrono();
            actualiserCompteurs(); // le carnet a pu changer
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        journaliser("onPause");
        if (salle != null) {
            arreterChrono();
            enregistrerPartieEnCours();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        journaliser("onStop");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        journaliser(isChangingConfigurations() ? "onDestroy (changement d’orientation)" : "onDestroy");
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        journaliser("onSaveInstanceState");
        outState.putInt(CLE_ETAPE, etape);
        outState.putInt(CLE_ERREURS, erreurs);
        outState.putInt(CLE_INDICES, indicesUtilises);
        outState.putLong(CLE_TEMPS, tempsEcouleMs());
        outState.putInt(CLE_HEURE, heureChoisie);
        outState.putInt(CLE_MINUTE, minuteChoisie);
        outState.putInt(CLE_JOUR, jourChoisi);
        outState.putInt(CLE_MOIS, moisChoisi);
        outState.putInt(CLE_ANNEE, anneeChoisie);
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        // Les vues ayant un id (CheckBox, RadioButton, EditText) sont restaurées ici
        journaliser("onRestoreInstanceState");
        if (salle != null) {
            afficherReleve(chkReleve.isChecked());
            enregistrerPartieEnCours();
        }
    }

    private void restaurerEtat(Bundle etat) {
        etape = etat.getInt(CLE_ETAPE, 1);
        erreurs = etat.getInt(CLE_ERREURS, 0);
        indicesUtilises = etat.getInt(CLE_INDICES, 0);
        tempsAccumuleMs = etat.getLong(CLE_TEMPS, 0);
        heureChoisie = etat.getInt(CLE_HEURE, -1);
        minuteChoisie = etat.getInt(CLE_MINUTE, -1);
        jourChoisi = etat.getInt(CLE_JOUR, -1);
        moisChoisi = etat.getInt(CLE_MOIS, -1);
        anneeChoisie = etat.getInt(CLE_ANNEE, -1);
    }

    private void restaurerPartieEnCours() {
        DonneesJeu.PartieEnCours partie = donnees.getPartieEnCours();
        etape = partie.etape;
        erreurs = partie.erreurs;
        indicesUtilises = partie.indicesUtilises;
        tempsAccumuleMs = partie.tempsMs;
        heureChoisie = partie.heure;
        minuteChoisie = partie.minute;
        jourChoisi = partie.jour;
        moisChoisi = partie.mois;
        anneeChoisie = partie.annee;
        editReponse.setText(partie.reponse);
        chkReleve.setChecked(partie.guide);
        if (partie.choix >= 0 && partie.choix < radiosChoix.length) {
            groupeChoix.check(radiosChoix[partie.choix].getId());
        }
    }

    /** Sauvegarde légère pour le bouton « Reprendre » de l’accueil. */
    private void enregistrerPartieEnCours() {
        if (salle == null || salleTerminee) {
            return;
        }
        DonneesJeu.PartieEnCours partie = donnees.getPartieEnCours();
        partie.salleId = salle.getId();
        partie.mode = mode.name();
        partie.etape = etape;
        partie.erreurs = erreurs;
        partie.indicesUtilises = indicesUtilises;
        partie.tempsMs = tempsEcouleMs();
        partie.reponse = editReponse.getText().toString();
        partie.guide = chkReleve.isChecked();
        partie.choix = -1;
        for (int i = 0; i < radiosChoix.length; i++) {
            if (radiosChoix[i].isChecked()) {
                partie.choix = i;
                break;
            }
        }
        partie.heure = heureChoisie;
        partie.minute = minuteChoisie;
        partie.jour = jourChoisi;
        partie.mois = moisChoisi;
        partie.annee = anneeChoisie;
        donnees.sauvegarder();
    }

    private void journaliser(String evenement) {
        String heure = new SimpleDateFormat("HH:mm:ss", Locale.FRANCE).format(new Date());
        Log.d(TAG, evenement);
        JOURNAL.add(heure + "  " + evenement);
        if (JOURNAL.size() > TAILLE_MAX_JOURNAL) {
            JOURNAL.remove(0);
        }
    }

    // =====================================================================
    // Construction de l’interface
    // =====================================================================
    private void configurerToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        // Chaque ville a sa couleur (Fès verte, Chefchaouen bleue, Marrakech rouge…)
        toolbar.setBackgroundColor(getColor(salle.getCouleurRes()));
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle(salle.getTitreRes());
            actionBar.setSubtitle(getString(R.string.jeu_sous_titre, salle.getId(),
                    donnees.getNombreSalles(), getString(mode.getLibelleRes())));
        }
    }

    private void lierVues() {
        scrollJeu = findViewById(R.id.scroll_jeu);
        coucheReleve = findViewById(R.id.couche_releve);
        txtBadgeScene = findViewById(R.id.txt_badge_scene);
        chkReleve = findViewById(R.id.chk_releve);
        txtDescriptionScene = findViewById(R.id.txt_description_scene);
        txtEtape = findViewById(R.id.txt_etape);
        txtQuestion = findViewById(R.id.txt_question);
        groupeChoix = findViewById(R.id.groupe_choix);
        radiosChoix[0] = findViewById(R.id.radio_choix_1);
        radiosChoix[1] = findViewById(R.id.radio_choix_2);
        radiosChoix[2] = findViewById(R.id.radio_choix_3);
        radiosChoix[3] = findViewById(R.id.radio_choix_4);
        zoneEtape2 = findViewById(R.id.zone_etape2);
        editReponse = findViewById(R.id.edit_reponse);
        btnChoisirValeur = findViewById(R.id.btn_choisir_valeur);
        txtValeurChoisie = findViewById(R.id.txt_valeur_choisie);
        btnIndice = findViewById(R.id.btn_indice);
        chrono = findViewById(R.id.chrono);
        txtErreurs = findViewById(R.id.txt_erreurs);
        txtCompteurCarnet = findViewById(R.id.txt_compteur_carnet);
    }

    private void remplirSalle() {
        ImageView imgPresent = findViewById(R.id.img_scene_present);
        ImageView imgReleve = findViewById(R.id.img_scene_releve);
        imgPresent.setImageResource(salle.getImageRes());
        imgPresent.setColorFilter(getColor(salle.getCouleurRes()));
        imgReleve.setImageResource(salle.getImageRes());
        ((TextView) findViewById(R.id.txt_recit)).setText(salle.getRecitRes());

        // Les trois objets de la salle (données fictives de DonneesJeu)
        int[] idsBoutons = {R.id.btn_objet_1, R.id.btn_objet_2, R.id.btn_objet_3};
        List<Preuve> objets = salle.getObjets();
        for (int i = 0; i < idsBoutons.length; i++) {
            Button bouton = findViewById(idsBoutons[i]);
            if (i < objets.size()) {
                final Preuve objet = objets.get(i);
                bouton.setText(objet.getTitre(this));
                bouton.setOnClickListener(v -> afficherMenuObjet(v, objet));
            } else {
                bouton.setVisibility(View.GONE);
            }
        }

        // Choix de l’étape 1 (tableau de strings.xml)
        String[] choix = getResources().getStringArray(salle.getChoixRes());
        for (int i = 0; i < radiosChoix.length; i++) {
            radiosChoix[i].setText(i < choix.length ? choix[i] : "");
        }

        btnChoisirValeur.setText(salle.getTypeReponse() == TypeReponse.HEURE
                ? R.string.jeu_choisir_heure : R.string.jeu_choisir_date);
    }

    private void configurerEcouteurs() {
        chkReleve.setOnCheckedChangeListener((bouton, coche) -> afficherReleve(coche));
        findViewById(R.id.btn_valider).setOnClickListener(v -> valider());
        btnIndice.setOnClickListener(v -> demanderIndice());
        findViewById(R.id.btn_carnet).setOnClickListener(v -> ouvrirCarnet());
        btnChoisirValeur.setOnClickListener(v -> choisirValeur());
        editReponse.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                valider();
                return true;
            }
            return false;
        });
    }

    // =====================================================================
    // Affichage
    // =====================================================================

    /** Superpose (ou retire) le guide du voyageur au-dessus de l’illustration de la ville. */
    private void afficherReleve(boolean afficher) {
        coucheReleve.setVisibility(afficher ? View.VISIBLE : View.GONE);
        txtBadgeScene.setText(afficher ? R.string.jeu_badge_releve : R.string.jeu_badge_present);
        txtDescriptionScene.setText(afficher ? salle.getReleveRes() : salle.getPresentRes());
    }

    private void actualiserEtape() {
        int nomEtape = etape == 1 ? R.string.jeu_etape_observation : R.string.jeu_etape_code;
        txtEtape.setText(getString(R.string.jeu_etape, etape, getString(nomEtape)));

        if (etape == 1) {
            txtQuestion.setText(salle.getQuestion1Res());
            groupeChoix.setVisibility(View.VISIBLE);
            zoneEtape2.setVisibility(View.GONE);
        } else {
            txtQuestion.setText(salle.getQuestion2Res());
            groupeChoix.setVisibility(View.GONE);
            zoneEtape2.setVisibility(View.VISIBLE);
            boolean texte = salle.getTypeReponse() == TypeReponse.TEXTE;
            editReponse.setVisibility(texte ? View.VISIBLE : View.GONE);
            btnChoisirValeur.setVisibility(texte ? View.GONE : View.VISIBLE);
            txtValeurChoisie.setVisibility(texte ? View.GONE : View.VISIBLE);
            afficherValeurChoisie();
        }
    }

    private void actualiserCompteurs() {
        txtErreurs.setText(getString(R.string.jeu_erreurs, erreurs));
        btnIndice.setText(getString(R.string.jeu_indice, indicesRestants()));
        txtCompteurCarnet.setText(getString(R.string.jeu_preuves, donnees.getNombreDecouvertes()));
    }

    private void afficherValeurChoisie() {
        if (salle.getTypeReponse() == TypeReponse.HEURE && heureChoisie >= 0) {
            txtValeurChoisie.setText(getString(R.string.jeu_heure_choisie, heureChoisie, minuteChoisie));
        } else if (salle.getTypeReponse() == TypeReponse.DATE && jourChoisi >= 0) {
            txtValeurChoisie.setText(getString(R.string.jeu_date_choisie,
                    jourChoisi, moisChoisi, anneeChoisie));
        } else {
            txtValeurChoisie.setText(R.string.jeu_aucune_valeur);
        }
    }

    // =====================================================================
    // Objets : PopupMenu
    // =====================================================================
    private void afficherMenuObjet(View ancre, Preuve objet) {
        PopupMenu popup = new PopupMenu(this, ancre);
        popup.getMenuInflater().inflate(R.menu.menu_popup_objet, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.popup_inspecter) {
                new AlertDialog.Builder(this)
                        .setIcon(R.drawable.ic_objet)
                        .setTitle(objet.getTitre(this))
                        .setMessage(objet.getDescription(this))
                        .setPositiveButton(R.string.popup_ajouter_carnet,
                                (dialog, which) -> ajouterAuCarnet(objet))
                        .setNegativeButton(R.string.action_fermer, null)
                        .show();
                return true;
            } else if (id == R.id.popup_ajouter_carnet) {
                ajouterAuCarnet(objet);
                return true;
            } else if (id == R.id.popup_comparer) {
                chkReleve.setChecked(true);
                scrollJeu.smoothScrollTo(0, 0);
                return true;
            }
            return false;
        });
        popup.show();
    }

    private void ajouterAuCarnet(Preuve objet) {
        boolean ajoute = donnees.decouvrir(objet.getId());
        int message = ajoute ? R.string.objet_ajoute : R.string.objet_deja_ajoute;
        Toast.makeText(this, getString(message, objet.getTitre(this)), Toast.LENGTH_SHORT).show();
        actualiserCompteurs();
    }

    // =====================================================================
    // Validation des étapes
    // =====================================================================
    private void valider() {
        if (etape == 1) {
            int idCoche = groupeChoix.getCheckedRadioButtonId();
            if (idCoche == View.NO_ID) {
                Toast.makeText(this, R.string.jeu_choix_requis, Toast.LENGTH_SHORT).show();
                return;
            }
            int index = 0;
            for (int i = 0; i < radiosChoix.length; i++) {
                if (radiosChoix[i].getId() == idCoche) {
                    index = i;
                }
            }
            if (salle.verifierChoix(index)) {
                etape = 2;
                Toast.makeText(this, R.string.jeu_bonne_observation, Toast.LENGTH_SHORT).show();
                actualiserEtape();
                enregistrerPartieEnCours();
            } else {
                mauvaiseReponse();
            }
            return;
        }

        boolean correcte;
        switch (salle.getTypeReponse()) {
            case HEURE:
                if (heureChoisie < 0) {
                    Toast.makeText(this, R.string.jeu_valeur_requise, Toast.LENGTH_SHORT).show();
                    return;
                }
                correcte = salle.verifierHeure(heureChoisie, minuteChoisie);
                break;
            case DATE:
                if (jourChoisi < 0) {
                    Toast.makeText(this, R.string.jeu_valeur_requise, Toast.LENGTH_SHORT).show();
                    return;
                }
                correcte = salle.verifierDate(jourChoisi, moisChoisi, anneeChoisie);
                break;
            case TEXTE:
            default:
                String saisie = editReponse.getText().toString();
                if (saisie.trim().isEmpty()) {
                    editReponse.setError(getString(R.string.jeu_saisie_requise));
                    return;
                }
                correcte = salle.verifierTexte(saisie);
                break;
        }

        if (correcte) {
            terminerSalle();
        } else {
            mauvaiseReponse();
        }
    }

    /** Une mauvaise réponse laisse le joueur dans la ville (fiche de conception, F3). */
    private void mauvaiseReponse() {
        erreurs++;
        actualiserCompteurs();
        enregistrerPartieEnCours();
        Toast.makeText(this, R.string.jeu_mauvaise_reponse, Toast.LENGTH_SHORT).show();
    }

    /** Calcule le résultat et ouvre ResultatActivity avec les données du niveau. */
    private void terminerSalle() {
        arreterChrono();
        salleTerminee = true;
        long secondes = tempsAccumuleMs / 1000;
        int score = mode.calculerScore(erreurs, indicesUtilises, secondes);
        int etoiles = ModeJeu.calculerEtoiles(erreurs, indicesUtilises);
        boolean record = donnees.marquerResolue(salle.getId(), score, etoiles);

        Intent intent = new Intent(this, ResultatActivity.class);
        intent.putExtra(Extras.NIVEAU_ID, salle.getId());
        intent.putExtra(Extras.MODE, mode.name());
        intent.putExtra(Extras.SCORE, score);
        intent.putExtra(Extras.ERREURS, erreurs);
        intent.putExtra(Extras.INDICES, indicesUtilises);
        intent.putExtra(Extras.TEMPS, secondes);
        intent.putExtra(Extras.ETOILES, etoiles);
        intent.putExtra(Extras.NOUVEAU_RECORD, record);
        startActivity(intent);
        finish();
    }

    // =====================================================================
    // Sélection d’une heure ou d’une date (TimePickerDialog / DatePickerDialog)
    // =====================================================================
    private void choisirValeur() {
        if (salle.getTypeReponse() == TypeReponse.HEURE) {
            int heure = heureChoisie >= 0 ? heureChoisie : 12;
            int minute = minuteChoisie >= 0 ? minuteChoisie : 0;
            new TimePickerDialog(this, (vue, h, m) -> {
                heureChoisie = h;
                minuteChoisie = m;
                afficherValeurChoisie();
                enregistrerPartieEnCours();
            }, heure, minute, true).show();
        } else if (salle.getTypeReponse() == TypeReponse.DATE) {
            int annee = anneeChoisie > 0 ? anneeChoisie : 1921;
            int mois = moisChoisi > 0 ? moisChoisi - 1 : 0; // DatePicker : mois de 0 à 11
            int jour = jourChoisi > 0 ? jourChoisi : 1;
            new DatePickerDialog(this, (vue, a, m, j) -> {
                anneeChoisie = a;
                moisChoisi = m + 1;
                jourChoisi = j;
                afficherValeurChoisie();
                enregistrerPartieEnCours();
            }, annee, mois, jour).show();
        }
    }

    // =====================================================================
    // Indices (AlertDialog)
    // =====================================================================
    private int indicesDisponibles() {
        String[] indices = getResources().getStringArray(salle.getIndicesRes());
        return Math.min(mode.getIndicesMax(), indices.length);
    }

    private int indicesRestants() {
        return Math.max(indicesDisponibles() - indicesUtilises, 0);
    }

    private void demanderIndice() {
        if (indicesUtilises > 0) {
            afficherIndices();
            return;
        }
        new AlertDialog.Builder(this)
                .setIcon(R.drawable.ic_indice)
                .setTitle(R.string.indice_confirmer_titre)
                .setMessage(getString(R.string.indice_confirmer_message, indicesRestants()))
                .setPositiveButton(R.string.indice_utiliser, (dialog, which) -> utiliserIndice())
                .setNegativeButton(R.string.action_annuler, null)
                .show();
    }

    private void utiliserIndice() {
        if (indicesRestants() == 0) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.indice_aucun_titre)
                    .setMessage(getString(R.string.indice_aucun_message, getString(mode.getLibelleRes())))
                    .setPositiveButton(R.string.action_fermer, null)
                    .show();
            return;
        }
        indicesUtilises++;
        actualiserCompteurs();
        enregistrerPartieEnCours();
        afficherIndices();
    }

    private void afficherIndices() {
        String[] indices = getResources().getStringArray(salle.getIndicesRes());
        StringBuilder texte = new StringBuilder();
        for (int i = 0; i < indicesUtilises && i < indices.length; i++) {
            if (texte.length() > 0) {
                texte.append("\n\n");
            }
            texte.append(i + 1).append(". ").append(indices[i]);
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setIcon(R.drawable.ic_indice)
                .setTitle(getString(R.string.indice_titre, indicesUtilises, indicesDisponibles()))
                .setNegativeButton(R.string.action_fermer, null);
        if (indicesRestants() > 0) {
            builder.setPositiveButton(R.string.indice_nouveau, (dialog, which) -> utiliserIndice());
        } else {
            texte.append("\n\n").append(getString(R.string.indice_epuises));
        }
        builder.setMessage(texte.toString()).show();
    }

    // =====================================================================
    // Navigation
    // =====================================================================

    /** Ouvre le carnet en lui transmettant le niveau et les preuves découvertes. */
    private void ouvrirCarnet() {
        Intent intent = new Intent(this, CarnetActivity.class);
        intent.putExtra(Extras.NIVEAU_ID, salle.getId());
        intent.putStringArrayListExtra(Extras.PREUVES, donnees.getIdsDecouverts());
        startActivity(intent);
    }

    private void confirmerRecommencer() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.recommencer_titre)
                .setMessage(R.string.recommencer_message)
                .setPositiveButton(R.string.action_confirmer, (dialog, which) -> recommencer())
                .setNegativeButton(R.string.action_annuler, null)
                .show();
    }

    private void recommencer() {
        etape = 1;
        erreurs = 0;
        indicesUtilises = 0;
        heureChoisie = -1;
        minuteChoisie = -1;
        jourChoisi = -1;
        moisChoisi = -1;
        anneeChoisie = -1;
        groupeChoix.clearCheck();
        editReponse.setText("");
        tempsAccumuleMs = 0;
        chrono.setBase(SystemClock.elapsedRealtime());
        actualiserEtape();
        actualiserCompteurs();
        enregistrerPartieEnCours();
    }

    private void confirmerQuitter() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.quitter_titre)
                .setMessage(R.string.quitter_message)
                .setPositiveButton(R.string.action_confirmer, (dialog, which) -> finish())
                .setNegativeButton(R.string.action_annuler, null)
                .show();
    }

    private void afficherJournal() {
        String contenu = JOURNAL.isEmpty() ? getString(R.string.journal_vide)
                : TextUtils.join("\n", JOURNAL);
        new AlertDialog.Builder(this)
                .setTitle(R.string.journal_titre)
                .setMessage(contenu)
                .setPositiveButton(R.string.action_fermer, null)
                .setNeutralButton(R.string.journal_effacer, (dialog, which) -> JOURNAL.clear())
                .show();
    }

    // =====================================================================
    // Chronomètre
    // =====================================================================
    private void demarrerChrono() {
        chrono.setBase(SystemClock.elapsedRealtime() - tempsAccumuleMs);
        chrono.start();
        chronoEnMarche = true;
    }

    private void arreterChrono() {
        if (chronoEnMarche) {
            tempsAccumuleMs = SystemClock.elapsedRealtime() - chrono.getBase();
            chrono.stop();
            chronoEnMarche = false;
        }
    }

    private long tempsEcouleMs() {
        return chronoEnMarche ? SystemClock.elapsedRealtime() - chrono.getBase() : tempsAccumuleMs;
    }

    // =====================================================================
    // Menu d’options et bouton retour de la Toolbar
    // =====================================================================
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_jeu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home || id == R.id.action_quitter) {
            confirmerQuitter();
            return true;
        } else if (id == R.id.action_indice) {
            demanderIndice();
            return true;
        } else if (id == R.id.action_carnet) {
            ouvrirCarnet();
            return true;
        } else if (id == R.id.action_recommencer) {
            confirmerRecommencer();
            return true;
        } else if (id == R.id.action_journal) {
            afficherJournal();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
