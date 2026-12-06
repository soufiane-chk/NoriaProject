/*
 * Projet : NORIA – Les archives englouties
 * Fichier : Salle.java
 * Description : Modèle d’un niveau (une ville du Maroc) : couleur, textes, lieux à découvrir,
 *               énigme en deux étapes, indices, souvenir obtenu, état et meilleur score
 * Responsable(s) :
 * - EL AAMRANI Mustapha
 */
package com.emsi.noria.model;

import com.emsi.noria.util.Textes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Salle {

    private final int id;
    private final int titreRes;
    private final int objectifRes;
    private final int imageRes;
    private final int couleurRes;

    // Textes de la scène
    private int recitRes;
    private int presentRes;
    private int releveRes;

    // Objets manipulables dans la salle (3 par salle)
    private final List<Preuve> objets = new ArrayList<>();

    // Étape 1 : observation (choix multiple)
    private int question1Res;
    private int choixRes;
    private int bonChoix;

    // Étape 2 : mécanisme (texte, heure ou date)
    private int question2Res;
    private TypeReponse typeReponse = TypeReponse.TEXTE;
    private String[] reponsesTexte = new String[0];
    private int[] reponseNumerique = new int[0];

    private int indicesRes;
    private Preuve preuveObtenue;

    // Progression du joueur
    private EtatSalle etat = EtatSalle.VERROUILLEE;
    private int meilleurScore;
    private int meilleuresEtoiles;

    public Salle(int id, int titreRes, int objectifRes, int imageRes, int couleurRes) {
        this.id = id;
        this.titreRes = titreRes;
        this.objectifRes = objectifRes;
        this.imageRes = imageRes;
        this.couleurRes = couleurRes;
    }

    // ---------- Construction (méthodes chaînées utilisées par DonneesJeu) ----------

    public Salle scene(int recitRes, int presentRes, int releveRes) {
        this.recitRes = recitRes;
        this.presentRes = presentRes;
        this.releveRes = releveRes;
        return this;
    }

    public Salle objet(String idObjet, int nomRes, int descriptionRes) {
        objets.add(new Preuve(idObjet, id, Preuve.Type.OBJET, nomRes, descriptionRes));
        return this;
    }

    public Salle etape1(int questionRes, int choixRes, int bonChoix) {
        this.question1Res = questionRes;
        this.choixRes = choixRes;
        this.bonChoix = bonChoix;
        return this;
    }

    public Salle etape2Texte(int questionRes, String... reponses) {
        this.question2Res = questionRes;
        this.typeReponse = TypeReponse.TEXTE;
        this.reponsesTexte = reponses;
        return this;
    }

    public Salle etape2Heure(int questionRes, int heure, int minute) {
        this.question2Res = questionRes;
        this.typeReponse = TypeReponse.HEURE;
        this.reponseNumerique = new int[]{heure, minute};
        return this;
    }

    public Salle etape2Date(int questionRes, int jour, int mois, int annee) {
        this.question2Res = questionRes;
        this.typeReponse = TypeReponse.DATE;
        this.reponseNumerique = new int[]{jour, mois, annee};
        return this;
    }

    public Salle indices(int indicesRes) {
        this.indicesRes = indicesRes;
        return this;
    }

    public Salle preuve(String idPreuve, int titreRes, int descriptionRes) {
        this.preuveObtenue = new Preuve(idPreuve, id, Preuve.Type.PREUVE, titreRes, descriptionRes);
        return this;
    }

    // ---------- Vérification des réponses ----------

    public boolean verifierChoix(int index) {
        return index == bonChoix;
    }

    /** Comparaison insensible à la casse, aux accents et aux espaces. */
    public boolean verifierTexte(String saisie) {
        String normalisee = Textes.normaliser(saisie);
        for (String reponse : reponsesTexte) {
            if (Textes.normaliser(reponse).equals(normalisee)) {
                return true;
            }
        }
        return false;
    }

    /** L’heure est acceptée au format 12 h ou 24 h (4 h 10 ou 16 h 10). */
    public boolean verifierHeure(int heure, int minute) {
        if (typeReponse != TypeReponse.HEURE) {
            return false;
        }
        boolean bonneHeure = heure % 12 == reponseNumerique[0] % 12;
        return bonneHeure && minute == reponseNumerique[1];
    }

    /** @param mois mois de 1 à 12 */
    public boolean verifierDate(int jour, int mois, int annee) {
        if (typeReponse != TypeReponse.DATE) {
            return false;
        }
        return jour == reponseNumerique[0] && mois == reponseNumerique[1]
                && annee == reponseNumerique[2];
    }

    // ---------- Progression ----------

    /** Enregistre un résultat ; renvoie true s’il s’agit d’un nouveau record. */
    public boolean enregistrerResultat(int score, int etoiles) {
        etat = EtatSalle.RESOLUE;
        meilleuresEtoiles = Math.max(meilleuresEtoiles, etoiles);
        if (score > meilleurScore) {
            meilleurScore = score;
            return true;
        }
        return false;
    }

    public void reinitialiser(boolean accessible) {
        etat = accessible ? EtatSalle.ACCESSIBLE : EtatSalle.VERROUILLEE;
        meilleurScore = 0;
        meilleuresEtoiles = 0;
    }

    public boolean estJouable() {
        return etat != EtatSalle.VERROUILLEE;
    }

    // ---------- Accesseurs ----------

    public int getId() {
        return id;
    }

    public int getTitreRes() {
        return titreRes;
    }

    public int getObjectifRes() {
        return objectifRes;
    }

    public int getImageRes() {
        return imageRes;
    }

    /** Couleur propre à la ville (Toolbar, illustration, liste). */
    public int getCouleurRes() {
        return couleurRes;
    }

    public int getRecitRes() {
        return recitRes;
    }

    public int getPresentRes() {
        return presentRes;
    }

    public int getReleveRes() {
        return releveRes;
    }

    public List<Preuve> getObjets() {
        return Collections.unmodifiableList(objets);
    }

    public int getQuestion1Res() {
        return question1Res;
    }

    public int getChoixRes() {
        return choixRes;
    }

    public int getQuestion2Res() {
        return question2Res;
    }

    public TypeReponse getTypeReponse() {
        return typeReponse;
    }

    public int getIndicesRes() {
        return indicesRes;
    }

    public Preuve getPreuveObtenue() {
        return preuveObtenue;
    }

    public EtatSalle getEtat() {
        return etat;
    }

    public void setEtat(EtatSalle etat) {
        this.etat = etat;
    }

    public int getMeilleurScore() {
        return meilleurScore;
    }

    public int getMeilleuresEtoiles() {
        return meilleuresEtoiles;
    }
}
