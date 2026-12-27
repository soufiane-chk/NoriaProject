/*
 * Projet : NORIA – Le grand voyage au Maroc
 * Fichier : NiveauxActivity.java
 * Description : Interface de sélection des niveaux (F2) : liste des salles (ListView +
 *               ArrayAdapter), filtre par état (Spinner), changement de mode (PopupMenu),
 *               détail de la salle choisie et lancement du niveau
 * Responsable(s) :
 * - EL AAMRANI Mustapha
 */
package com.emsi.noria;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.appcompat.widget.Toolbar;

import com.emsi.noria.adapter.NiveauAdapter;
import com.emsi.noria.data.DonneesJeu;
import com.emsi.noria.model.EtatSalle;
import com.emsi.noria.model.ModeJeu;
import com.emsi.noria.model.Salle;
import com.emsi.noria.util.Extras;
import com.emsi.noria.util.Textes;

import java.util.ArrayList;
import java.util.List;

public class NiveauxActivity extends AppCompatActivity {

    private static final String CLE_SALLE = "salle_selectionnee";
    private static final String CLE_MODE = "mode";

    private DonneesJeu donnees;
    private ModeJeu mode;

    /** Collection affichée par la ListView (modifiée par le filtre). */
    private final List<Salle> sallesAffichees = new ArrayList<>();
    private NiveauAdapter adapter;
    private Salle salleSelectionnee;

    private ListView listSalles;
    private Spinner spinnerFiltre;
    private Button btnMode;
    private Button btnCommencer;
    private TextView txtDetailTitre;
    private TextView txtDetailEtat;
    private TextView txtDetailObjectif;
    private TextView txtDetailScore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_niveaux);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(R.string.niveaux_titre);
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        donnees = DonneesJeu.get(this);
        listSalles = findViewById(R.id.list_salles);
        spinnerFiltre = findViewById(R.id.spinner_filtre);
        btnMode = findViewById(R.id.btn_mode);
        btnCommencer = findViewById(R.id.btn_commencer);
        txtDetailTitre = findViewById(R.id.txt_detail_titre);
        txtDetailEtat = findViewById(R.id.txt_detail_etat);
        txtDetailObjectif = findViewById(R.id.txt_detail_objectif);
        txtDetailScore = findViewById(R.id.txt_detail_score);

        // Données transmises par l’accueil (ou restaurées après une rotation)
        if (savedInstanceState != null) {
            mode = ModeJeu.depuisNom(savedInstanceState.getString(CLE_MODE));
            salleSelectionnee = donnees.getSalle(savedInstanceState.getInt(CLE_SALLE, 0));
        } else {
            lireIntent(getIntent());
            salleSelectionnee = donnees.getSalleConseillee();
        }
        donnees.setModeCourant(mode);

        // ListView + ArrayAdapter personnalisé
        adapter = new NiveauAdapter(this, sallesAffichees);
        listSalles.setAdapter(adapter);
        listSalles.setEmptyView(findViewById(R.id.txt_liste_vide));
        listSalles.setOnItemClickListener((parent, vue, position, id) ->
                selectionner((Salle) parent.getItemAtPosition(position)));

        // Spinner + ArrayAdapter construit depuis strings.xml
        ArrayAdapter<CharSequence> filtres = ArrayAdapter.createFromResource(this,
                R.array.filtres_salles, android.R.layout.simple_spinner_item);
        filtres.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFiltre.setAdapter(filtres);
        spinnerFiltre.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View vue, int position, long id) {
                appliquerFiltre();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Rien à faire
            }
        });

        btnMode.setOnClickListener(this::afficherMenuMode);
        btnCommencer.setOnClickListener(v -> lancerSalle());

        actualiserMode();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Une salle a pu être résolue entre-temps : on actualise la liste
        appliquerFiltre();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        lireIntent(intent);
        donnees.setModeCourant(mode);
        salleSelectionnee = donnees.getSalleConseillee();
        actualiserMode();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(CLE_MODE, mode.name());
        if (salleSelectionnee != null) {
            outState.putInt(CLE_SALLE, salleSelectionnee.getId());
        }
    }

    /** Récupère le mode (getStringExtra) et le nom du joueur envoyés par l’accueil. */
    private void lireIntent(Intent intent) {
        String nomMode = intent.getStringExtra(Extras.MODE);
        mode = nomMode != null ? ModeJeu.depuisNom(nomMode) : donnees.getModeCourant();
        String nom = intent.getStringExtra(Extras.NOM_JOUEUR);
        if (nom != null && !nom.trim().isEmpty()) {
            donnees.setNomJoueur(nom);
        }
    }

    // ---------------------------------------------------------------------
    // Liste, filtre et détail
    // ---------------------------------------------------------------------
    private void appliquerFiltre() {
        int filtre = spinnerFiltre.getSelectedItemPosition();
        sallesAffichees.clear();
        sallesAffichees.addAll(donnees.filtrerSalles(filtre));
        adapter.notifyDataSetChanged();

        listSalles.clearChoices();
        int position = salleSelectionnee == null ? -1 : sallesAffichees.indexOf(salleSelectionnee);
        if (position >= 0) {
            listSalles.setItemChecked(position, true);
        }
        afficherDetails();
    }

    private void selectionner(Salle salle) {
        salleSelectionnee = salle;
        afficherDetails();
        if (!salle.estJouable()) {
            Toast.makeText(this, R.string.niveaux_verrouillee_toast, Toast.LENGTH_SHORT).show();
        }
    }

    private void afficherDetails() {
        if (salleSelectionnee == null) {
            txtDetailTitre.setText(R.string.niveaux_aucune_selection);
            txtDetailEtat.setVisibility(View.GONE);
            txtDetailObjectif.setText("");
            txtDetailScore.setText("");
            btnCommencer.setEnabled(false);
            return;
        }
        Salle salle = salleSelectionnee;
        EtatSalle etat = salle.getEtat();

        txtDetailTitre.setText(getString(R.string.niveaux_detail_titre, salle.getId(),
                getString(salle.getTitreRes())));
        txtDetailEtat.setVisibility(View.VISIBLE);
        txtDetailEtat.setText(etat.getLibelleRes());
        txtDetailEtat.setTextColor(getColor(etat.getCouleurRes()));
        txtDetailObjectif.setText(getString(R.string.niveaux_objectif,
                getString(salle.getObjectifRes())));

        if (etat == EtatSalle.RESOLUE) {
            txtDetailScore.setText(getString(R.string.niveaux_meilleur_score,
                    salle.getMeilleurScore(), Textes.etoiles(salle.getMeilleuresEtoiles())));
            btnCommencer.setText(R.string.niveaux_rejouer);
        } else if (etat == EtatSalle.VERROUILLEE) {
            txtDetailScore.setText(R.string.niveaux_verrouillee_info);
            btnCommencer.setText(R.string.niveaux_commencer);
        } else {
            txtDetailScore.setText(R.string.niveaux_jamais_resolue);
            btnCommencer.setText(R.string.niveaux_commencer);
        }
        btnCommencer.setEnabled(salle.estJouable());
    }

    /** Envoie l’identifiant du niveau et le mode à JeuActivity. */
    private void lancerSalle() {
        if (salleSelectionnee == null || !salleSelectionnee.estJouable()) {
            Toast.makeText(this, R.string.niveaux_verrouillee_toast, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, JeuActivity.class);
        intent.putExtra(Extras.NIVEAU_ID, salleSelectionnee.getId());
        intent.putExtra(Extras.MODE, mode.name());
        intent.putExtra(Extras.NOUVELLE_TENTATIVE, salleSelectionnee.getEtat() == EtatSalle.RESOLUE);
        startActivity(intent);
    }

    // ---------------------------------------------------------------------
    // Mode de jeu : PopupMenu associé au bouton « Mode »
    // ---------------------------------------------------------------------
    private void afficherMenuMode(View ancre) {
        PopupMenu popup = new PopupMenu(this, ancre);
        popup.getMenuInflater().inflate(R.menu.menu_popup_mode, popup.getMenu());
        int idCoche = mode == ModeJeu.FACILE ? R.id.popup_mode_facile
                : mode == ModeJeu.DIFFICILE ? R.id.popup_mode_difficile : R.id.popup_mode_normal;
        popup.getMenu().findItem(idCoche).setChecked(true);

        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.popup_mode_facile) {
                mode = ModeJeu.FACILE;
            } else if (id == R.id.popup_mode_difficile) {
                mode = ModeJeu.DIFFICILE;
            } else {
                mode = ModeJeu.NORMAL;
            }
            donnees.setModeCourant(mode);
            actualiserMode();
            Toast.makeText(this, getString(R.string.niveaux_mode_change,
                    getString(mode.getLibelleRes())), Toast.LENGTH_SHORT).show();
            return true;
        });
        popup.show();
    }

    private void actualiserMode() {
        btnMode.setText(getString(R.string.niveaux_mode, getString(mode.getLibelleRes())));
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            String nom = donnees.getNomJoueur().isEmpty()
                    ? getString(R.string.joueur_par_defaut) : donnees.getNomJoueur();
            actionBar.setSubtitle(getString(R.string.niveaux_sous_titre, nom));
        }
    }

    // ---------------------------------------------------------------------
    // Menu d’options et bouton retour de la Toolbar
    // ---------------------------------------------------------------------
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_niveaux, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_tout_afficher) {
            spinnerFiltre.setSelection(DonneesJeu.FILTRE_TOUTES);
            appliquerFiltre();
            return true;
        } else if (id == R.id.action_accueil) {
            Intent intent = new Intent(this, AccueilActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
