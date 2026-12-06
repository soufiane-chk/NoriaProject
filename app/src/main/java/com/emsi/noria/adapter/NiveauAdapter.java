/*
 * Projet : NORIA – Les archives englouties
 * Fichier : NiveauAdapter.java
 * Description : ArrayAdapter personnalisé qui affiche chaque ville dans la ListView
 *               de NiveauxActivity (illustration colorée, titre, étoiles et état)
 * Responsable(s) :
 * - EL AAMRANI Mustapha
 */
package com.emsi.noria.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.emsi.noria.R;
import com.emsi.noria.model.EtatSalle;
import com.emsi.noria.model.Salle;
import com.emsi.noria.util.Textes;

import java.util.List;

public class NiveauAdapter extends ArrayAdapter<Salle> {

    private final LayoutInflater inflater;

    public NiveauAdapter(Context context, List<Salle> salles) {
        super(context, R.layout.item_niveau, salles);
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_niveau, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Salle salle = getItem(position);
        if (salle == null) {
            return convertView;
        }
        Context context = getContext();
        EtatSalle etat = salle.getEtat();
        int couleurEtat = context.getColor(etat.getCouleurRes());

        holder.image.setImageResource(salle.getImageRes());
        holder.image.setColorFilter(context.getColor(salle.getCouleurRes()));
        holder.image.setAlpha(etat == EtatSalle.VERROUILLEE ? 0.4f : 1f);
        holder.numero.setText(context.getString(R.string.niveaux_numero, salle.getId()));
        holder.titre.setText(salle.getTitreRes());
        holder.etoiles.setText(Textes.etoiles(salle.getMeilleuresEtoiles()));
        holder.etoiles.setVisibility(etat == EtatSalle.RESOLUE ? View.VISIBLE : View.GONE);
        holder.iconeEtat.setImageResource(etat.getIconeRes());
        holder.iconeEtat.setColorFilter(couleurEtat);
        holder.etat.setText(etat.getLibelleRes());
        holder.etat.setTextColor(couleurEtat);
        return convertView;
    }

    /** Garde les références des vues d’une ligne pour éviter des findViewById répétés. */
    private static final class ViewHolder {
        final ImageView image;
        final TextView numero;
        final TextView titre;
        final TextView etoiles;
        final ImageView iconeEtat;
        final TextView etat;

        ViewHolder(View vue) {
            image = vue.findViewById(R.id.img_salle);
            numero = vue.findViewById(R.id.txt_numero_salle);
            titre = vue.findViewById(R.id.txt_titre_salle);
            etoiles = vue.findViewById(R.id.txt_etoiles_salle);
            iconeEtat = vue.findViewById(R.id.img_etat_salle);
            etat = vue.findViewById(R.id.txt_etat_salle);
        }
    }
}
