/*
 * Projet : NORIA – Les archives englouties
 * Fichier : EtatSalle.java
 * Description : États possibles d’une salle (verrouillée, accessible, résolue)
 *               avec leur libellé, icône et couleur d’affichage
 * Responsable(s) :
 * - EL AAMRANI Mustapha
 */
package com.emsi.noria.model;

import com.emsi.noria.R;

public enum EtatSalle {

    VERROUILLEE(R.string.etat_verrouillee, R.drawable.ic_lock, R.color.etat_verrouille),
    ACCESSIBLE(R.string.etat_accessible, R.drawable.ic_lock_open, R.color.etat_accessible),
    RESOLUE(R.string.etat_resolue, R.drawable.ic_check_circle, R.color.etat_resolu);

    private final int libelleRes;
    private final int iconeRes;
    private final int couleurRes;

    EtatSalle(int libelleRes, int iconeRes, int couleurRes) {
        this.libelleRes = libelleRes;
        this.iconeRes = iconeRes;
        this.couleurRes = couleurRes;
    }

    public int getLibelleRes() {
        return libelleRes;
    }

    public int getIconeRes() {
        return iconeRes;
    }

    public int getCouleurRes() {
        return couleurRes;
    }
}
