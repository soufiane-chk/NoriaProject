/*
 * Projet : NORIA – Les archives englouties
 * Fichier : ModeJeu.java
 * Description : Modes de jeu (Facile, Normal, Difficile) : nombre d’indices,
 *               pénalités, coefficient de score et calcul des étoiles
 * Responsable(s) :
 * - EL AZZAOUY Aymane
 */
package com.emsi.noria.model;

import com.emsi.noria.R;

public enum ModeJeu {

    FACILE(R.string.mode_facile, R.string.mode_facile_description, 3, 50, 100),
    NORMAL(R.string.mode_normal, R.string.mode_normal_description, 2, 100, 125),
    DIFFICILE(R.string.mode_difficile, R.string.mode_difficile_description, 1, 150, 150);

    /** Points de départ d’une salle avant pénalités et bonus. */
    private static final int SCORE_BASE = 1000;
    /** Coût d’un indice, quel que soit le mode. */
    private static final int COUT_INDICE = 150;
    /** Score minimal garanti quand la salle est résolue. */
    private static final int SCORE_MINIMUM = 100;

    private final int libelleRes;
    private final int descriptionRes;
    private final int indicesMax;
    private final int penaliteErreur;
    private final int coefficientPourcent;

    ModeJeu(int libelleRes, int descriptionRes, int indicesMax,
            int penaliteErreur, int coefficientPourcent) {
        this.libelleRes = libelleRes;
        this.descriptionRes = descriptionRes;
        this.indicesMax = indicesMax;
        this.penaliteErreur = penaliteErreur;
        this.coefficientPourcent = coefficientPourcent;
    }

    public int getLibelleRes() {
        return libelleRes;
    }

    public int getDescriptionRes() {
        return descriptionRes;
    }

    public int getIndicesMax() {
        return indicesMax;
    }

    /**
     * Retrouve un mode à partir de son nom transmis dans un Intent
     * (getStringExtra). Renvoie NORMAL si le nom est absent ou inconnu.
     */
    public static ModeJeu depuisNom(String nom) {
        if (nom == null) {
            return NORMAL;
        }
        try {
            return valueOf(nom);
        } catch (IllegalArgumentException e) {
            return NORMAL;
        }
    }

    /** Calcule le score d’une salle résolue. */
    public int calculerScore(int erreurs, int indicesUtilises, long secondes) {
        int score = SCORE_BASE - erreurs * penaliteErreur - indicesUtilises * COUT_INDICE;
        if (secondes < 120) {
            score += 200;
        } else if (secondes < 300) {
            score += 100;
        }
        score = Math.max(score, SCORE_MINIMUM);
        return score * coefficientPourcent / 100;
    }

    /** 3 étoiles sans erreur ni indice, 2 étoiles jusqu’à 2 fautes/indices, sinon 1. */
    public static int calculerEtoiles(int erreurs, int indicesUtilises) {
        int total = erreurs + indicesUtilises;
        if (total == 0) {
            return 3;
        }
        return total <= 2 ? 2 : 1;
    }
}
