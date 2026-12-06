/*
 * Projet : NORIA – Les archives englouties
 * Fichier : Preuve.java
 * Description : Entrée du carnet d’enquête : objet inspecté, preuve obtenue
 *               à la fin d’une salle ou note personnelle du joueur
 * Responsable(s) :
 * - EL AZIZ Amira
 */
package com.emsi.noria.model;

import android.content.Context;

import com.emsi.noria.R;

public class Preuve {

    public enum Type {
        OBJET(R.string.carnet_type_objet, R.drawable.ic_objet),
        PREUVE(R.string.carnet_type_preuve, R.drawable.ic_preuve),
        NOTE(R.string.carnet_type_note, R.drawable.ic_note);

        private final int libelleRes;
        private final int iconeRes;

        Type(int libelleRes, int iconeRes) {
            this.libelleRes = libelleRes;
            this.iconeRes = iconeRes;
        }

        public int getLibelleRes() {
            return libelleRes;
        }

        public int getIconeRes() {
            return iconeRes;
        }
    }

    private final String id;
    private final int salleId;
    private final Type type;
    /** Textes issus de strings.xml (objets et preuves du jeu). 0 pour une note. */
    private final int titreRes;
    private final int descriptionRes;
    /** Textes libres saisis par le joueur (notes personnelles). */
    private final String titreLibre;
    private final String descriptionLibre;

    /** Constructeur pour les objets et preuves du jeu (textes dans strings.xml). */
    public Preuve(String id, int salleId, Type type, int titreRes, int descriptionRes) {
        this.id = id;
        this.salleId = salleId;
        this.type = type;
        this.titreRes = titreRes;
        this.descriptionRes = descriptionRes;
        this.titreLibre = null;
        this.descriptionLibre = null;
    }

    /** Constructeur pour une note personnelle saisie par le joueur. */
    public Preuve(String id, int salleId, String titre, String texte) {
        this.id = id;
        this.salleId = salleId;
        this.type = Type.NOTE;
        this.titreRes = 0;
        this.descriptionRes = 0;
        this.titreLibre = titre;
        this.descriptionLibre = texte;
    }

    public String getId() {
        return id;
    }

    public int getSalleId() {
        return salleId;
    }

    public Type getType() {
        return type;
    }

    public boolean estNote() {
        return type == Type.NOTE;
    }

    public String getTitre(Context context) {
        return titreRes != 0 ? context.getString(titreRes) : titreLibre;
    }

    public String getDescription(Context context) {
        return descriptionRes != 0 ? context.getString(descriptionRes) : descriptionLibre;
    }
}
