/*
 * Projet : NORIA – Le grand voyage au Maroc
 * Fichier : CarnetActivity.java
 * Description : Interface du carnet d’enquête (F4) : objets et preuves découverts
 *               (reçus de JeuActivity par Intent), filtre par salle (Spinner),
 *               détail d’une entrée, ajout / suppression de notes personnelles,
 *               tri et retour à la partie en cours
 * Responsable(s) :
 * - EL AZIZ Amira
 */
package com.emsi.noria;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.emsi.noria.adapter.PreuveAdapter;
import com.emsi.noria.data.DonneesJeu;
import com.emsi.noria.model.EtatSalle;
import com.emsi.noria.model.Preuve;
import com.emsi.noria.model.Salle;
import com.emsi.noria.util.Extras;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

public class CarnetActivity extends AppCompatActivity {

    private static final String CLE_SELECTION = "selection";
    private static final String CLE_TRI = "tri_par_titre";
    /** Valeurs associées aux positions du Spinner : 0 = tout, -1 = notes, sinon id de salle. */
    private static final int FILTRE_TOUT = 0;
    private static final int FILTRE_NOTES = -1;

    private DonneesJeu donnees;
    private int niveauId;

    /** Toutes les entrées du carnet (preuves reçues + notes du joueur). */
    private final List<Preuve> toutesLesEntrees = new ArrayList<>();
    /** Entrées affichées par la ListView après filtrage. */
    private final List<Preuve> entreesAffichees = new ArrayList<>();
    private final List<Integer> valeursFiltre = new ArrayList<>();
    private PreuveAdapter adapter;
    private Preuve selection;
    private boolean triParTitre;

    private ListView listCarnet;
    private Spinner spinnerFiltre;
    private EditText editNote;
    private TextView txtNbObjets;
    private TextView txtNbPreuves;
    private TextView txtNbNotes;
    private TextView txtDetailTitre;
    private TextView txtDetailOrigine;
    private TextView txtDetailDescription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_carnet);
        donnees = DonneesJeu.get(this);

        // Données reçues de JeuActivity : niveau en cours et preuves découvertes
        niveauId = getIntent().getIntExtra(Extras.NIVEAU_ID, 1);
        ArrayList<String> idsRecus = getIntent().getStringArrayListExtra(Extras.PREUVES);
        if (idsRecus == null) {
            idsRecus = donnees.getIdsDecouverts();
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(R.string.carnet_titre);
            actionBar.setSubtitle(getString(R.string.carnet_sous_titre, niveauId));
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        listCarnet = findViewById(R.id.list_carnet);
        spinnerFiltre = findViewById(R.id.spinner_filtre_carnet);
        editNote = findViewById(R.id.edit_note);
        txtNbObjets = findViewById(R.id.txt_nb_objets);
        txtNbPreuves = findViewById(R.id.txt_nb_preuves);
        txtNbNotes = findViewById(R.id.txt_nb_notes);
        txtDetailTitre = findViewById(R.id.txt_detail_preuve_titre);
        txtDetailOrigine = findViewById(R.id.txt_detail_preuve_origine);
        txtDetailDescription = findViewById(R.id.txt_detail_preuve_description);

        // Collection initiale
        toutesLesEntrees.addAll(donnees.getPreuves(idsRecus));
        toutesLesEntrees.addAll(donnees.getNotes());
        if (savedInstanceState != null) {
            triParTitre = savedInstanceState.getBoolean(CLE_TRI, false);
            selection = trouverEntree(savedInstanceState.getString(CLE_SELECTION));
        }
        if (triParTitre) {
            trierParTitre();
        }

        // ListView + ArrayAdapter personnalisé
        adapter = new PreuveAdapter(this, entreesAffichees);
        listCarnet.setAdapter(adapter);
        listCarnet.setEmptyView(findViewById(R.id.txt_carnet_vide));
        listCarnet.setOnItemClickListener((parent, vue, position, id) -> {
            selection = (Preuve) parent.getItemAtPosition(position);
            afficherDetail();
        });
        listCarnet.setOnItemLongClickListener((parent, vue, position, id) -> {
            Preuve entree = (Preuve) parent.getItemAtPosition(position);
            if (entree.estNote()) {
                confirmerSuppression(entree);
            } else {
                Toast.makeText(this, R.string.carnet_suppression_impossible, Toast.LENGTH_SHORT).show();
            }
            return true;
        });

        configurerSpinner();

        findViewById(R.id.btn_ajouter_note).setOnClickListener(v -> ajouterNote());
        editNote.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                ajouterNote();
                return true;
            }
            return false;
        });
        // Retour à la partie : JeuActivity est toujours dans la pile, son état est conservé
        findViewById(R.id.btn_retour_partie).setOnClickListener(v -> finish());

        actualiserStatistiques();
        appliquerFiltre();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(CLE_TRI, triParTitre);
        if (selection != null) {
            outState.putString(CLE_SELECTION, selection.getId());
        }
    }

    // ---------------------------------------------------------------------
    // Spinner : filtre par salle d’origine
    // ---------------------------------------------------------------------
    private void configurerSpinner() {
        List<String> libelles = new ArrayList<>();
        libelles.add(getString(R.string.carnet_filtre_tout));
        valeursFiltre.add(FILTRE_TOUT);
        for (Salle salle : donnees.getSalles()) {
            if (salle.getEtat() != EtatSalle.VERROUILLEE) {
                libelles.add(getString(R.string.carnet_filtre_salle,
                        getString(salle.getTitreRes())));
                valeursFiltre.add(salle.getId());
            }
        }
        libelles.add(getString(R.string.carnet_filtre_notes));
        valeursFiltre.add(FILTRE_NOTES);

        ArrayAdapter<String> adapterFiltre = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, libelles);
        adapterFiltre.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFiltre.setAdapter(adapterFiltre);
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
    }

    private void appliquerFiltre() {
        int position = spinnerFiltre.getSelectedItemPosition();
        int filtre = position >= 0 && position < valeursFiltre.size()
                ? valeursFiltre.get(position) : FILTRE_TOUT;

        entreesAffichees.clear();
        for (Preuve entree : toutesLesEntrees) {
            boolean garder = filtre == FILTRE_TOUT
                    || (filtre == FILTRE_NOTES && entree.estNote())
                    || (filtre > 0 && entree.getSalleId() == filtre);
            if (garder) {
                entreesAffichees.add(entree);
            }
        }
        // Actualisation de l’affichage après modification de la collection
        adapter.notifyDataSetChanged();

        listCarnet.clearChoices();
        int index = selection == null ? -1 : entreesAffichees.indexOf(selection);
        if (index >= 0) {
            listCarnet.setItemChecked(index, true);
        }
        afficherDetail();
    }

    // ---------------------------------------------------------------------
    // Détail et statistiques
    // ---------------------------------------------------------------------
    private void afficherDetail() {
        if (selection == null) {
            txtDetailTitre.setText(R.string.carnet_aucune_selection);
            txtDetailOrigine.setText("");
            txtDetailDescription.setText("");
            return;
        }
        txtDetailTitre.setText(selection.getTitre(this));
        txtDetailOrigine.setText(getString(R.string.carnet_origine,
                getString(selection.getType().getLibelleRes()), selection.getSalleId()));
        txtDetailDescription.setText(selection.getDescription(this));
    }

    private void actualiserStatistiques() {
        int objets = 0;
        int preuves = 0;
        int notes = 0;
        for (Preuve entree : toutesLesEntrees) {
            if (entree.getType() == Preuve.Type.OBJET) {
                objets++;
            } else if (entree.getType() == Preuve.Type.PREUVE) {
                preuves++;
            } else {
                notes++;
            }
        }
        txtNbObjets.setText(String.valueOf(objets));
        txtNbPreuves.setText(String.valueOf(preuves));
        txtNbNotes.setText(String.valueOf(notes));
    }

    private Preuve trouverEntree(String id) {
        if (id == null) {
            return null;
        }
        for (Preuve entree : toutesLesEntrees) {
            if (entree.getId().equals(id)) {
                return entree;
            }
        }
        return null;
    }

    // ---------------------------------------------------------------------
    // Modification des données : ajout, suppression, tri
    // ---------------------------------------------------------------------
    private void ajouterNote() {
        String texte = editNote.getText().toString().trim();
        if (texte.isEmpty()) {
            editNote.setError(getString(R.string.carnet_note_vide));
            return;
        }
        String titre = getString(R.string.carnet_titre_note, donnees.getProchainNumeroNote());
        Preuve note = donnees.ajouterNote(titre, texte, niveauId);
        toutesLesEntrees.add(note);
        if (triParTitre) {
            trierParTitre();
        }
        selection = note;
        editNote.setText("");

        actualiserStatistiques();
        appliquerFiltre();
        if (!entreesAffichees.contains(note)) {
            // Le filtre actuel masquerait la note : on revient à « Toutes les salles »
            spinnerFiltre.setSelection(0);
            appliquerFiltre();
        }
        listCarnet.smoothScrollToPosition(Math.max(entreesAffichees.indexOf(note), 0));
        Toast.makeText(this, R.string.carnet_note_ajoutee, Toast.LENGTH_SHORT).show();
    }

    private void confirmerSuppression(Preuve note) {
        new AlertDialog.Builder(this)
                .setIcon(R.drawable.ic_note)
                .setTitle(R.string.carnet_supprimer_titre)
                .setMessage(note.getDescription(this))
                .setPositiveButton(R.string.action_supprimer, (dialog, which) -> {
                    donnees.supprimerNote(note);
                    toutesLesEntrees.remove(note);
                    if (selection == note) {
                        selection = null;
                    }
                    actualiserStatistiques();
                    appliquerFiltre();
                    Toast.makeText(this, R.string.carnet_note_supprimee, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.action_annuler, null)
                .show();
    }

    private void confirmerEffacerNotes() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.effacer_notes_titre)
                .setMessage(R.string.effacer_notes_message)
                .setPositiveButton(R.string.action_confirmer, (dialog, which) -> {
                    int total = donnees.effacerNotes();
                    Iterator<Preuve> it = toutesLesEntrees.iterator();
                    while (it.hasNext()) {
                        if (it.next().estNote()) {
                            it.remove();
                        }
                    }
                    if (selection != null && selection.estNote()) {
                        selection = null;
                    }
                    actualiserStatistiques();
                    appliquerFiltre();
                    Toast.makeText(this, getString(R.string.notes_effacees, total),
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.action_annuler, null)
                .show();
    }

    private void trierParTitre() {
        final Collator collator = Collator.getInstance(Locale.FRANCE);
        Collections.sort(toutesLesEntrees,
                (a, b) -> collator.compare(a.getTitre(this), b.getTitre(this)));
    }

    // ---------------------------------------------------------------------
    // Menu d’options et bouton retour de la Toolbar
    // ---------------------------------------------------------------------
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_carnet, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_trier) {
            triParTitre = true;
            trierParTitre();
            appliquerFiltre();
            return true;
        } else if (id == R.id.action_effacer_notes) {
            confirmerEffacerNotes();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
