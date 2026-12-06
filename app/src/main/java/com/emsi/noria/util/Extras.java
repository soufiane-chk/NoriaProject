/*
 * Projet : NORIA – Les archives englouties
 * Fichier : Extras.java
 * Description : Clés des données transmises entre les activités (putExtra / getXxxExtra)
 * Responsable(s) :
 * - EL AZZAOUY Aymane
 */
package com.emsi.noria.util;

public final class Extras {

    private Extras() {
        // Classe de constantes : pas d’instance
    }

    /** Mode de jeu choisi (String : FACILE, NORMAL ou DIFFICILE). */
    public static final String MODE = "com.emsi.noria.MODE";
    /** Nom de l’archiviste saisi à l’accueil (String). */
    public static final String NOM_JOUEUR = "com.emsi.noria.NOM_JOUEUR";
    /** Identifiant du niveau (int, de 1 à 5). */
    public static final String NIVEAU_ID = "com.emsi.noria.NIVEAU_ID";
    /** true pour reprendre la partie en cours (boolean). */
    public static final String REPRENDRE = "com.emsi.noria.REPRENDRE";
    /** true quand le joueur rejoue une salle déjà terminée (boolean). */
    public static final String NOUVELLE_TENTATIVE = "com.emsi.noria.NOUVELLE_TENTATIVE";
    /** Identifiants des preuves découvertes (ArrayList<String>). */
    public static final String PREUVES = "com.emsi.noria.PREUVES";
    /** Résultats d’une salle (int / long). */
    public static final String SCORE = "com.emsi.noria.SCORE";
    public static final String ERREURS = "com.emsi.noria.ERREURS";
    public static final String INDICES = "com.emsi.noria.INDICES";
    public static final String TEMPS = "com.emsi.noria.TEMPS";
    public static final String ETOILES = "com.emsi.noria.ETOILES";
    public static final String NOUVEAU_RECORD = "com.emsi.noria.NOUVEAU_RECORD";
}
