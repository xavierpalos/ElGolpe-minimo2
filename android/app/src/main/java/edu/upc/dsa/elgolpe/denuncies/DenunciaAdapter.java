package edu.upc.dsa.elgolpe.denuncies;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import edu.upc.dsa.elgolpe.R;
import edu.upc.dsa.elgolpe.models.Issue;

/** Cada fila de la llista de denúncies: títol, data, missatge i qui l'ha enviada. */
public class DenunciaAdapter extends RecyclerView.Adapter<DenunciaAdapter.ViewHolder> {

    private final List<Issue> denuncies = new ArrayList<>();

    public void setDenuncies(List<Issue> noves) {
        denuncies.clear();
        if (noves != null) denuncies.addAll(noves);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_denuncia, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Issue d = denuncies.get(position);
        h.tvTitol.setText(d.getTitle());
        h.tvData.setText(d.getDate());
        h.tvMissatge.setText(d.getMessage());
        h.tvRemitent.setText(h.itemView.getContext().getString(R.string.denuncies_per, d.getSender()));
    }

    @Override
    public int getItemCount() {
        return denuncies.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvTitol, tvData, tvMissatge, tvRemitent;

        ViewHolder(View v) {
            super(v);
            tvTitol = v.findViewById(R.id.tvTitol);
            tvData = v.findViewById(R.id.tvData);
            tvMissatge = v.findViewById(R.id.tvMissatge);
            tvRemitent = v.findViewById(R.id.tvRemitent);
        }
    }
}
