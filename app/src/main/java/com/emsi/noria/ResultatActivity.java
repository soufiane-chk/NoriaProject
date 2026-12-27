/*
 * Projet : NORIA – Le grand voyage au Maroc
 * Fichier : ResultatActivity.java
 * Description : Interface de résultat et de progression (F5) : bilan du niveau résolu
 *               (score, étoiles, erreurs, indices, temps), preuve obtenue, progression,
 *               et navigation vers le niveau suivant, une nouvelle tentative,
 *               la sélection des niveaux ou le menu principal
 * Responsable(s) :
 * - EL AZZAOUY Aymane
 */
package com.emsi.noria;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.emsi.noria.data.DonneesJeu;
import com.emsi.noria.model.ModeJeu;
import com.emsi.noria.model.Preuve;
import com.emsi.noria.model.Salle;
import com.emsi.noria.util.Extras;

public class ResultatActivity extends AppCompatActivity {

    private DonneesJeu donnees;
    private Salle salle;
    private ModeJeu mode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resultat);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(R.string.resultat_titre);
        }

        donnees = DonneesJeu.get(this);

        // Données reçues de JeuActivity
        Intent intent = getIntent();
        int niveauId = intent.getIntExtra(Extras.NIVEAU_ID, 1);
        mode = ModeJeu.depuisNom(intent.getStringExtra(Extras.MODE));
        int score = intent.getIntExtra(Extras.SCORE, 0);
        int erreurs = intent.getIntExtra(Extras.ERREURS, 0);
        int indices = intent.getIntExtra(Extras.INDICES, 0);
        long secondes = intent.getLongExtra(Extras.TEMPS, 0);
        int etoiles = intent.getIntExtra(Extras.ETOILES, 1);
        boolean record = intent.getBooleanExtra(Extras.NOUVEAU_RECORD, false);

        salle = donnees.getSalle(niveauId);
        if (salle == null) {
            finish();
            return;
        }
        toolbar.setBackgroundColor(getColor(salle.getCouleurRes()));

        String nom = donnees.getNomJoueur().isEmpty()
                ? getString(R.string.joueur_par_defaut) : donnees.getNomJoueur();
        ((TextView) findViewById(R.id.txt_bravo)).setText(getString(R.string.resultat_bravo, nom));
        ((TextView) findViewById(R.id.txt_salle_resolue)).setText(getString(R.string.resultat_salle,
                getString(salle.getTitreRes())));
        ((RatingBar) findViewById(R.id.rating_etoiles)).setRating(etoiles);
        findViewById(R.id.txt_record).setVisibility(record ? View.VISIBLE : View.GONE);

        // Tableau du bilan (TableLayout)
        ((TextView) findViewById(R.id.txt_res_score)).setText(String.valueOf(score));
        ((TextView) findViewById(R.id.txt_res_mode)).setText(mode.getLibelleRes());
        ((TextView) findViewById(R.id.txt_res_erreurs)).setText(String.valueOf(erreurs));
        ((TextView) findViewById(R.id.txt_res_indices)).setText(getString(
                R.string.resultat_indices_valeur, indices, mode.getIndicesMax()));
        ((TextView) findViewById(R.id.txt_res_temps)).setText(getString(
                R.string.resultat_temps_format, (int) (secondes / 60), (int) (secondes % 60)));
        ((TextView) findViewById(R.id.txt_res_meilleur)).setText(
                String.valueOf(salle.getMeilleurScore()));

        // Preuve obtenue (ajoutée au carnet par DonneesJeu.marquerResolue)
        Preuve preuve = salle.getPreuveObtenue();
        ((TextView) findViewById(R.id.txt_preuve_titre)).setText(preuve.getTitre(this));
        ((TextView) findViewById(R.id.txt_preuve_description)).setText(preuve.getDescription(this));

        ((TextView) findViewById(R.id.txt_progression_resultat)).setText(getString(
                R.string.resultat_progression, donnees.getNombreSallesResolues(),
                donnees.getNombreSalles()));

        configurerBoutons();
    }

    private void configurerBoutons() {
        Button btnSuivant = findViewById(R.id.btn_niveau_suivant);
        final Salle suivante = donnees.getSalle(salle.getId() + 1);
        if (suivante == null) {
            // Dernière salle : la campagne est terminée
            btnSuivant.setVisibility(View.GONE);
            findViewById(R.id.txt_fin_campagne).setVisibility(View.VISIBLE);
        } else {
            btnSuivant.setOnClickListener(v -> {
                Intent intent = new Intent(this, JeuActivity.class);
                intent.putExtra(Extras.NIVEAU_ID, suivante.getId());
                intent.putExtra(Extras.MODE, mode.name());
                startActivity(intent);
                finish();
            });
        }

        findViewById(R.id.btn_rejouer).setOnClickListener(v -> {
            Intent intent = new Intent(this, JeuActivity.class);
            intent.putExtra(Extras.NIVEAU_ID, salle.getId());
            intent.putExtra(Extras.MODE, mode.name());
            intent.putExtra(Extras.NOUVELLE_TENTATIVE, true);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.btn_choisir_niveau).setOnClickListener(v -> {
            Intent intent = new Intent(this, NiveauxActivity.class);
            intent.putExtra(Extras.MODE, mode.name());
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.btn_menu_principal).setOnClickListener(v -> {
            Intent intent = new Intent(this, AccueilActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }
}
