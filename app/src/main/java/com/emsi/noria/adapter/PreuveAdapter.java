/*
 * Projet : NORIA – Les archives englouties
 * Fichier : PreuveAdapter.java
 * Description : ArrayAdapter personnalisé qui affiche les entrées du carnet d’enquête
 *               (objets, preuves et notes) dans la ListView de CarnetActivity
 * Responsable(s) :
 * - EL AZIZ Amira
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
import com.emsi.noria.model.Preuve;

import java.util.List;

public class PreuveAdapter extends ArrayAdapter<Preuve> {

    private final LayoutInflater inflater;

    public PreuveAdapter(Context context, List<Preuve> preuves) {
        super(context, R.layout.item_preuve, preuves);
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_preuve, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Preuve preuve = getItem(position);
        if (preuve == null) {
            return convertView;
        }
        Context context = getContext();
        Preuve.Type type = preuve.getType();
        int couleur = context.getColor(type == Preuve.Type.PREUVE ? R.color.noria_safran
                : type == Preuve.Type.NOTE ? R.color.noria_stuc : R.color.noria_vert_zellige);

        holder.icone.setImageResource(type.getIconeRes());
        holder.icone.setColorFilter(couleur);
        holder.titre.setText(preuve.getTitre(context));
        holder.origine.setText(context.getString(R.string.carnet_origine,
                context.getString(type.getLibelleRes()), preuve.getSalleId()));
        return convertView;
    }

    private static final class ViewHolder {
        final ImageView icone;
        final TextView titre;
        final TextView origine;

        ViewHolder(View vue) {
            icone = vue.findViewById(R.id.img_type_preuve);
            titre = vue.findViewById(R.id.txt_titre_preuve);
            origine = vue.findViewById(R.id.txt_origine_preuve);
        }
    }
}
