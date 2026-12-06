/*
 * Projet : NORIA – Les archives englouties
 * Fichier : Textes.java
 * Description : Outils de texte : normalisation des réponses saisies
 *               et affichage des étoiles
 * Responsable(s) :
 * - CHAKIR Soufiane
 */
package com.emsi.noria.util;

import java.text.Normalizer;
import java.util.Locale;

public final class Textes {

    private Textes() {
        // Classe utilitaire : pas d’instance
    }

    /**
     * « Le Tajine », « tajine » et « TAJINE » donnent la même valeur : « tajine ».
     * On retire les accents, l’article de début (le, la, les, l’, un, une, des)
     * puis tout ce qui n’est ni une lettre ni un chiffre.
     */
    public static String normaliser(String texte) {
        if (texte == null) {
            return "";
        }
        String sansAccents = Normalizer.normalize(texte, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace('’', '\'')
                .toLowerCase(Locale.ROOT)
                .trim();
        String sansArticle = sansAccents.replaceFirst("^(le|la|les|un|une|des)\\s+|^l'", "");
        return sansArticle.replaceAll("[^\\p{L}\\p{N}]", "");
    }

    /** Renvoie par exemple « ★★☆ » pour 2 étoiles sur 3. */
    public static String etoiles(int nombre) {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= 3; i++) {
            sb.append(i <= nombre ? '★' : '☆');
        }
        return sb.toString();
    }
}
