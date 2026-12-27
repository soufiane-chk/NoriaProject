# NORIA – Le grand voyage au Maroc

Jeu d’énigmes et d’aventure à plusieurs niveaux, développé en **Java + XML** sous Android Studio
(template *Empty Views Activity*).

- **Module :** Développement Mobile – EMSI, année universitaire 2026–2027
- **Encadrante :** Salma OUSSAHI
- **Groupe G5 :** Aymane EL AZZAOUY · Soufiane CHAKIR · Mustapha EL AAMRANI · Amira EL AZIZ

> Le joueur part en voyage à travers **5 villes du Maroc** : Fès, Chefchaouen, Marrakech,
> Essaouira et Merzouga. Dans chaque ville, il répond à **une question de culture** puis à
> **une devinette « Qui suis-je ? »**. Chaque ville terminée débloque la suivante et ajoute un
> **souvenir** à son carnet de voyage.

---

## 1. Répartition du travail (une activité par membre)

| Membre | Activité(s) | Autres fichiers |
|---|---|---|
| **Aymane EL AZZAOUY** | `AccueilActivity` (F1), `ResultatActivity` (F5) | `activity_accueil.xml`, `activity_resultat.xml`, `dialog_mode_jeu.xml`, `menu_accueil.xml`, `ModeJeu.java`, `Extras.java`, logo et icône du lanceur |
| **Soufiane CHAKIR** | `JeuActivity` (F3) + cycle de vie | `activity_jeu.xml`, `menu_jeu.xml`, `menu_popup_objet.xml`, `TypeReponse.java`, `Textes.java`, fonds de scène, icônes indice / objet |
| **Mustapha EL AAMRANI** | `NiveauxActivity` (F2) | `activity_niveaux.xml` (portrait + paysage), `item_niveau.xml`, `NiveauAdapter.java`, `DonneesJeu.java`, `Salle.java`, `EtatSalle.java`, menus, illustrations des villes |
| **Amira EL AZIZ** | `CarnetActivity` (F4) | `activity_carnet.xml` (portrait + paysage), `item_preuve.xml`, `PreuveAdapter.java`, `Preuve.java`, `colors.xml`, `themes.xml`, formes (`bg_*.xml`) |

Fichiers communs aux quatre membres : `AndroidManifest.xml`, `strings.xml`.
Chaque fichier Java et XML commence par l’en-tête demandé (projet, fichier, description, responsable(s)).

---

## 2. Activités et navigation

| Activité source | Action | Activité destination | Données transmises |
|---|---|---|---|
| Accueil | « Commencer le voyage » puis choix du mode | Niveaux | mode (`String`), nom du joueur |
| Accueil | « Reprendre » | Jeu | id du niveau (`int`), mode, reprise (`boolean`) |
| Niveaux | Sélection d’une ville puis « Partir » | Jeu | id du niveau, mode |
| Jeu | « Carnet » | Carnet | id du niveau, ids des preuves (`ArrayList<String>`) |
| Carnet | « Retour à la ville » | Jeu | aucune (`finish()`, état conservé) |
| Jeu | Énigme résolue | Résultat | id, mode, score, erreurs, indices, temps, étoiles |
| Résultat | « Ville suivante » / « Rejouer » | Jeu | id suivant ou id terminé, mode |
| Résultat | « Choisir une ville » | Niveaux | progression actualisée (`FLAG_ACTIVITY_CLEAR_TOP`) |
| Résultat | « Menu principal » | Accueil | progression actualisée |

---

## 3. Correspondance avec le TP

### Partie 2 – Création du projet
- Template *Empty Views Activity*, langage **Java**, interfaces **XML**, package `com.emsi.noria`.
- Organisation : `model/` (classes métier), `data/` (données fictives), `adapter/` (adaptateurs), `util/` (outils), activités à la racine.
- En-tête de responsabilité dans **tous** les fichiers Java et XML.

### Partie 3 – Interfaces graphiques

| Exigence | Où la trouver |
|---|---|
| TextView, EditText, Button, ImageView | tous les écrans (nom du joueur, réponse, notes…) |
| RadioButton | choix du mode (`dialog_mode_jeu.xml`) et question de culture de chaque ville |
| CheckBox | « Ouvrir le guide du voyageur » (`activity_jeu.xml`) |
| Spinner | filtre des villes (Niveaux) et filtre par ville (Carnet) |
| Autres composants | `Chronometer`, `RatingBar`, `ScrollView`, `ListView` |
| LinearLayout | structure de tous les écrans |
| ConstraintLayout | contenu de l’accueil |
| FrameLayout | illustration de la ville et guide du voyageur superposés (Jeu), liste + message vide |
| TableLayout | statistiques du carnet de voyage, bilan du résultat |
| Données fictives en Java | `DonneesJeu.java` : 5 villes, 15 lieux à découvrir, 5 souvenirs (collections `ArrayList`, `Map`, tableaux) |
| ListView / Spinner + ArrayAdapter | `NiveauAdapter`, `PreuveAdapter`, `ArrayAdapter.createFromResource`, `ArrayAdapter<String>` |
| Sélection d’un élément + affichage des informations | panneau de détail (villes et carnet) |
| Actualisation après modification | `notifyDataSetChanged()` après filtre, ajout / suppression de note, tri, ville terminée |
| Intent + `putExtra()` / `getStringExtra()` | mode (`getStringExtra`), id (`getIntExtra`), preuves (`getStringArrayListExtra`), temps (`getLongExtra`)… |
| Écouteurs | `setOnClickListener`, `OnItemClickListener`, `OnItemLongClickListener`, `OnItemSelectedListener`, `OnCheckedChangeListener`, `OnEditorActionListener`, `OnMenuItemClickListener` |
| Boutons de navigation et de retour | flèche retour de la Toolbar, bouton retour système, boutons « Retour à la partie », « Menu principal »… |
| `strings.xml` / `colors.xml` | tous les textes (y compris le contenu des villes) et toutes les couleurs |
| Drawables | icônes vectorielles, une illustration par ville, frise de zellige, icône du lanceur (adaptative + PNG) |
| Ressources `shape` | `bg_carte`, `bg_champ`, `bg_badge`, `bg_scene_present`, `bg_scene_releve`, `bg_item_liste`, `bg_accueil`, `bg_cercle_logo` |
| Thème cohérent | `Theme.Noria` inspiré du Maroc : bleu nuit, Toolbar terre cuite, boutons safran, accents vert zellige, **une couleur par ville** (Fès verte, Chefchaouen bleue, Marrakech rouge, Essaouira océan, Merzouga sable), titres à empattements, frise de zellige |
| Toolbar | sur chaque écran (titre, sous-titre, actions) |
| Options Menu (≥ 2 actions) | Accueil (4), Niveaux (2), Jeu (5), Carnet (2) |
| PopupMenu | lieux à découvrir (Découvrir / Ajouter au carnet / Ouvrir le guide) et bouton « Mode » |
| AlertDialog | règles, mode de jeu, indices, découverte d’un lieu, confirmations (quitter, recommencer, réinitialiser, supprimer une note) |
| DatePickerDialog / TimePickerDialog | date de la Marche verte à Merzouga (DatePicker), planification d’un voyage à l’accueil (DatePicker puis TimePicker) |
| Cycle de vie | `JeuActivity` : `onCreate`, `onStart`, `onResume`, `onPause`, `onStop`, `onRestart`, `onDestroy`, `onSaveInstanceState`, `onRestoreInstanceState` |
| Changement d’orientation | état sauvegardé (étape, erreurs, indices, chronomètre, valeurs choisies) + mises en page `layout-land` pour Niveaux et Carnet |

---

## 4. Tester le cycle de vie

1. Lancer une ville, répondre à la question de culture, cocher « Ouvrir le guide du voyageur ».
2. Faire pivoter l’écran : l’étape, les erreurs, le chronomètre, la case cochée et le texte saisi sont conservés.
3. Menu ⋮ → **Journal du cycle de vie** : la séquence s’affiche
   (`onPause → onStop → onSaveInstanceState → onDestroy (changement d’orientation) → onCreate (état restauré) → onStart → onRestoreInstanceState → onResume`).
4. Dans Logcat, filtrer avec le tag **`NORIA_CYCLE_VIE`**.

---

## 5. Solutions (pour la démonstration)

| Ville | Question de culture | Devinette « Qui suis-je ? » |
|---|---|---|
| 1 · Fès, la capitale spirituelle | Al Quaraouiyine | **zellige** |
| 2 · Chefchaouen, la perle bleue | Bleu | **thé à la menthe** |
| 3 · Marrakech, la ville rouge | Place Jemaa el-Fna | **tajine** |
| 4 · Essaouira, la cité des alizés | L’océan Atlantique | **argan** |
| 5 · Merzouga, les portes du Sahara | Erg Chebbi | Date de la Marche verte : **6 novembre 1975** (DatePickerDialog) |

Les réponses tapées acceptent les majuscules, les accents et l’article (« Le tajine », « TAJINE »).

Modes : **Facile** (3 indices par ville), **Normal** (2 indices, score ×1,25), **Difficile** (1 indice, score ×1,5).

---

## 6. Installation et génération de l’APK

1. Ouvrir le dossier `NORIA` dans Android Studio (*File → Open*) et attendre la synchronisation Gradle.
2. Lancer sur un émulateur ou un téléphone (▶ *Run 'app'*).
3. APK : *Build → Build App Bundle(s) / APK(s) → Build APK(s)*, puis *locate* :
   `app/build/outputs/apk/debug/app-debug.apk`.

APK compilé automatiquement par GitHub : onglet **Actions** du dépôt → dernière exécution
« Build APK » → section *Artifacts* → **NORIA-apk** (fichier `app-debug.apk`).

Configuration : `compileSdk 35`, `minSdk 24`, `targetSdk 35`, Java 11, AGP 8.7.3, Gradle 8.9,
dépendances `appcompat`, `material`, `constraintlayout`.

## 7. Dernières améliorations (version finale)

- **SQLite** : la progression est conservée dans la base locale `noria.db`, créée au lancement
  par `NoriaDatabase.java` (SQLiteOpenHelper), sans serveur ni connexion Internet.
  `DonneesJeu.get(this)` initialise le Singleton ; `charger()` lit les tables via Cursor,
  `sauvegarder()` enregistre l'ensemble des données dans une transaction SQL.
  La sauvegarde SharedPreferences de la version précédente est importée une seule fois.
- **Reprendre** : `JeuActivity` sauvegarde aussi le texte non validé, le choix QCM, le guide et la
  date/heure lors de la mise en pause. `restaurerPartieEnCours()` rétablit ces informations.
  Le Bundle reste utilisé pour les rotations. Une fermeture forcée avant la sauvegarde peut perdre
  les dernières modifications non enregistrées ; la progression validée est sauvegardée immédiatement.
- **QCM** : bonnes réponses aux positions A, C, B, D, A, respectivement.
- **ProgressBar** : à l’accueil, `onResume()` actualise la barre et le nombre de villes terminées.
- **Réinitialiser** : remet progression, notes et partie en cours à zéro, et conserve le nom, le mode
  et la planification comme dans la version précédente.

### Tests manuels avant soutenance

1. Résoudre Fès, vérifier Chefchaouen débloquée, barre à 1/5, score et souvenir.
2. Dans la deuxième ville, cocher le guide, écrire une réponse sans valider et quitter.
   À l’accueil, appuyer sur Reprendre : le texte, le guide, l’étape et les compteurs sont conservés.
3. Fermer l’application normalement et la relancer : vérifier progression, score, carnet et reprise.
4. Ajouter deux notes, en supprimer une, relancer et vérifier la note restante.
5. Faire pivoter l’écran en cours de jeu ; vérifier texte, date, chronomètre et guide.
6. Réinitialiser depuis l’accueil ; relancer : retour à 0/5 et carnet vide.
7. Aller jusqu’à Merzouga ; sélectionner une date, quitter, reprendre et vérifier la date.


## 8. Base de données SQLite

| Table | Contenu |
|---|---|
| `joueur` | Nom, mode, date du prochain voyage et compteur de notes |
| `villes` | Les cinq villes, leur état, leur meilleur score et leurs étoiles |
| `decouvertes` | Identifiants des objets et preuves collectés, ville et ordre de découverte |
| `notes` | Notes personnelles, ville, titre et texte |
| `partie_en_cours` | Ville, étape, temps, erreurs, indices, réponse, choix et date/heure |

Les tables `decouvertes`, `notes` et `partie_en_cours` référencent `villes(id)`.
Les énigmes et leurs réponses restent définies dans Java et les ressources XML.
La base est créée dans le stockage privé de l'application et n'est pas versionnée sur GitHub.
Elle est recréée automatiquement sur une nouvelle installation.

### Vérifier la base dans Android Studio

1. Lancer l'application en mode debug sur un téléphone ou un émulateur Android API 26 ou supérieur.
2. Ouvrir **View > Tool Windows > App Inspection > Database Inspector**.
3. Sélectionner le processus `com.emsi.noria` et ouvrir `noria.db`.
4. Résoudre Fès, ajouter une note et vérifier les lignes avec ces requêtes :

```sql
SELECT * FROM villes;
SELECT * FROM decouvertes;
SELECT * FROM notes;
SELECT * FROM partie_en_cours;
```

5. Fermer puis relancer l'application : les données doivent rester enregistrées.
   Supprimer une note puis réinitialiser le voyage pour vérifier la suppression des données.
