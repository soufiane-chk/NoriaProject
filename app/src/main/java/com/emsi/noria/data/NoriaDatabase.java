package com.emsi.noria.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** Base de données locale de NORIA, créée automatiquement au premier lancement. */
public final class NoriaDatabase extends SQLiteOpenHelper {

    public static final String NOM = "noria.db";
    private static final int VERSION = 1;

    public NoriaDatabase(Context context) {
        super(context, NOM, null, VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE joueur (id INTEGER PRIMARY KEY CHECK(id = 1), "
                + "nom TEXT NOT NULL, mode TEXT NOT NULL, expedition INTEGER NOT NULL, "
                + "compteur_notes INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE villes (id INTEGER PRIMARY KEY, nom TEXT NOT NULL, "
                + "etat TEXT NOT NULL, score INTEGER NOT NULL, etoiles INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE decouvertes (id TEXT PRIMARY KEY, "
                + "ville_id INTEGER NOT NULL REFERENCES villes(id), type TEXT NOT NULL, "
                + "ordre INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE notes (id TEXT PRIMARY KEY, "
                + "ville_id INTEGER NOT NULL REFERENCES villes(id), "
                + "titre TEXT NOT NULL, texte TEXT NOT NULL, ordre INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE partie_en_cours (id INTEGER PRIMARY KEY CHECK(id = 1), "
                + "ville_id INTEGER NOT NULL REFERENCES villes(id), mode TEXT NOT NULL, "
                + "etape INTEGER NOT NULL, erreurs INTEGER NOT NULL, indices INTEGER NOT NULL, "
                + "temps_ms INTEGER NOT NULL, reponse TEXT NOT NULL, choix INTEGER NOT NULL, "
                + "guide INTEGER NOT NULL, heure INTEGER NOT NULL, minute INTEGER NOT NULL, "
                + "jour INTEGER NOT NULL, mois INTEGER NOT NULL, annee INTEGER NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int ancienneVersion, int nouvelleVersion) {
        // Version 1 : aucune migration de schéma pour le moment.
        throw new IllegalStateException("Migration SQLite à définir");
    }
}
