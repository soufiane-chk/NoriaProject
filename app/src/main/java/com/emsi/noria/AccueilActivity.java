/*
 * Projet : NORIA – Le grand voyage au Maroc
 * Fichier : AccueilActivity.java
 * Description : Interface d’accueil et menu principal (F1) : nouvelle partie avec choix
 *               du mode, reprise de la partie en cours, règles, planification d’une
 *               expédition (DatePickerDialog + TimePickerDialog) et réinitialisation
 * Responsable(s) :
 * - EL AZZAOUY Aymane
 */
package com.emsi.noria;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.emsi.noria.data.DonneesJeu;
import com.emsi.noria.model.ModeJeu;
import com.emsi.noria.model.Salle;
import com.emsi.noria.util.Extras;

import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AccueilActivity extends AppCompatActivity {

    private DonneesJeu donnees;
    private EditText editNomJoueur;
    private Button btnReprendre;
    private TextView txtProgression;
    private ProgressBar barreProgression;
    private TextView txtProchaineSession;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_accueil);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setSubtitle(R.string.sous_titre_jeu);
        }

        donnees = DonneesJeu.get(this);
        editNomJoueur = findViewById(R.id.edit_nom_joueur);
        btnReprendre = findViewById(R.id.btn_reprendre);
        txtProgression = findViewById(R.id.txt_progression);
        barreProgression = findViewById(R.id.barre_progression);
        txtProchaineSession = findViewById(R.id.txt_prochaine_session);
        Button btnNouvellePartie = findViewById(R.id.btn_nouvelle_partie);
        Button btnRegles = findViewById(R.id.btn_regles);
        Button btnPlanifier = findViewById(R.id.btn_planifier);

        if (savedInstanceState == null && !donnees.getNomJoueur().isEmpty()) {
            editNomJoueur.setText(donnees.getNomJoueur());
        }

        // Gestion des événements
        btnNouvellePartie.setOnClickListener(v -> demanderModeDeJeu());
        btnReprendre.setOnClickListener(v -> reprendrePartie());
        btnRegles.setOnClickListener(v -> afficherRegles());
        btnPlanifier.setOnClickListener(v -> planifierExpedition());
        editNomJoueur.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                demanderModeDeJeu();
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // La progression a pu changer dans les autres écrans : on actualise l’affichage
        actualiserAffichage();
    }

    private void actualiserAffichage() {
        txtProgression.setText(getString(R.string.accueil_progression,
                donnees.getNombreSallesResolues(), donnees.getNombreSalles()));
        barreProgression.setMax(donnees.getNombreSalles());
        barreProgression.setProgress(donnees.getNombreSallesResolues());

        if (donnees.aPartieEnCours()) {
            Salle salle = donnees.getSalle(donnees.getPartieEnCours().salleId);
            btnReprendre.setEnabled(true);
            btnReprendre.setText(getString(R.string.accueil_reprendre_salle,
                    getString(salle.getTitreRes())));
        } else {
            btnReprendre.setEnabled(false);
            btnReprendre.setText(R.string.accueil_aucune_partie);
        }

        long expedition = donnees.getProchaineExpedition();
        if (expedition == 0) {
            txtProchaineSession.setText(R.string.accueil_session_aucune);
        } else {
            txtProchaineSession.setText(getString(R.string.accueil_session_planifiee,
                    formaterDate(expedition)));
        }
    }

    // ---------------------------------------------------------------------
    // Nouvelle partie : boîte de dialogue avec RadioButton, puis NiveauxActivity
    // ---------------------------------------------------------------------
    private void demanderModeDeJeu() {
        final String nom = editNomJoueur.getText().toString().trim();
        if (nom.isEmpty()) {
            editNomJoueur.setError(getString(R.string.accueil_erreur_nom));
            editNomJoueur.requestFocus();
            return;
        }
        donnees.setNomJoueur(nom);

        View vue = View.inflate(this, R.layout.dialog_mode_jeu, null);
        final RadioGroup groupeMode = vue.findViewById(R.id.groupe_mode);
        final TextView txtDescription = vue.findViewById(R.id.txt_description_mode);

        ModeJeu modeActuel = donnees.getModeCourant();
        groupeMode.check(idRadioPourMode(modeActuel));
        txtDescription.setText(modeActuel.getDescriptionRes());
        groupeMode.setOnCheckedChangeListener((groupe, idCoche) ->
                txtDescription.setText(modePourIdRadio(idCoche).getDescriptionRes()));

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialogue_mode_titre)
                .setView(vue)
                .setPositiveButton(R.string.dialogue_mode_commencer, (dialog, which) -> {
                    ModeJeu mode = modePourIdRadio(groupeMode.getCheckedRadioButtonId());
                    donnees.setModeCourant(mode);
                    Intent intent = new Intent(AccueilActivity.this, NiveauxActivity.class);
                    intent.putExtra(Extras.MODE, mode.name());
                    intent.putExtra(Extras.NOM_JOUEUR, nom);
                    startActivity(intent);
                })
                .setNegativeButton(R.string.action_annuler, null)
                .show();
    }

    private int idRadioPourMode(ModeJeu mode) {
        if (mode == ModeJeu.FACILE) {
            return R.id.radio_facile;
        } else if (mode == ModeJeu.DIFFICILE) {
            return R.id.radio_difficile;
        }
        return R.id.radio_normal;
    }

    private ModeJeu modePourIdRadio(int idRadio) {
        if (idRadio == R.id.radio_facile) {
            return ModeJeu.FACILE;
        } else if (idRadio == R.id.radio_difficile) {
            return ModeJeu.DIFFICILE;
        }
        return ModeJeu.NORMAL;
    }

    // ---------------------------------------------------------------------
    // Reprendre la salle en cours
    // ---------------------------------------------------------------------
    private void reprendrePartie() {
        if (!donnees.aPartieEnCours()) {
            actualiserAffichage();
            return;
        }
        DonneesJeu.PartieEnCours partie = donnees.getPartieEnCours();
        Intent intent = new Intent(this, JeuActivity.class);
        intent.putExtra(Extras.NIVEAU_ID, partie.salleId);
        intent.putExtra(Extras.MODE, partie.mode);
        intent.putExtra(Extras.REPRENDRE, true);
        startActivity(intent);
    }

    // ---------------------------------------------------------------------
    // Boîtes de dialogue
    // ---------------------------------------------------------------------
    private void afficherRegles() {
        new AlertDialog.Builder(this)
                .setIcon(R.drawable.ic_info)
                .setTitle(R.string.regles_titre)
                .setMessage(R.string.regles_texte)
                .setPositiveButton(R.string.action_fermer, null)
                .show();
    }

    private void confirmerReinitialisation() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.reinitialiser_titre)
                .setMessage(R.string.reinitialiser_message)
                .setPositiveButton(R.string.action_confirmer, (dialog, which) -> {
                    donnees.reinitialiser();
                    actualiserAffichage();
                    Toast.makeText(this, R.string.reinitialiser_effectue, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.action_annuler, null)
                .show();
    }

    private void afficherAPropos() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.a_propos_titre)
                .setMessage(R.string.a_propos_texte)
                .setPositiveButton(R.string.action_fermer, null)
                .show();
    }

    /** Choix de la date puis de l’heure de la prochaine expédition. */
    private void planifierExpedition() {
        final Calendar calendrier = Calendar.getInstance();
        if (donnees.getProchaineExpedition() > System.currentTimeMillis()) {
            calendrier.setTimeInMillis(donnees.getProchaineExpedition());
        }

        DatePickerDialog choixDate = new DatePickerDialog(this, (vueDate, annee, mois, jour) -> {
            calendrier.set(Calendar.YEAR, annee);
            calendrier.set(Calendar.MONTH, mois);
            calendrier.set(Calendar.DAY_OF_MONTH, jour);

            new TimePickerDialog(this, (vueHeure, heure, minute) -> {
                calendrier.set(Calendar.HOUR_OF_DAY, heure);
                calendrier.set(Calendar.MINUTE, minute);
                calendrier.set(Calendar.SECOND, 0);
                donnees.setProchaineExpedition(calendrier.getTimeInMillis());
                actualiserAffichage();
                Toast.makeText(this, getString(R.string.accueil_session_enregistree,
                        formaterDate(calendrier.getTimeInMillis())), Toast.LENGTH_LONG).show();
            }, calendrier.get(Calendar.HOUR_OF_DAY), calendrier.get(Calendar.MINUTE), true).show();

        }, calendrier.get(Calendar.YEAR), calendrier.get(Calendar.MONTH),
                calendrier.get(Calendar.DAY_OF_MONTH));
        // On ne planifie pas une expédition dans le passé
        choixDate.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        choixDate.show();
    }

    private String formaterDate(long millis) {
        DateFormat format = DateFormat.getDateTimeInstance(DateFormat.LONG, DateFormat.SHORT,
                Locale.FRANCE);
        return format.format(new Date(millis));
    }

    // ---------------------------------------------------------------------
    // Menu d’options (Toolbar)
    // ---------------------------------------------------------------------
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_accueil, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_regles) {
            afficherRegles();
            return true;
        } else if (id == R.id.action_planifier) {
            planifierExpedition();
            return true;
        } else if (id == R.id.action_reinitialiser) {
            confirmerReinitialisation();
            return true;
        } else if (id == R.id.action_a_propos) {
            afficherAPropos();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
