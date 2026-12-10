package com.example.dersnotu;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DersAdapter extends RecyclerView.Adapter<DersAdapter.DersHolder> {

    public interface Dinleyici {
        void tiklandi(Ders d);
        void uzunBasildi(Ders d);
    }

    private List<Ders> liste;
    private final Dinleyici dinleyici;

    public DersAdapter(List<Ders> liste, Dinleyici dinleyici) {
        this.liste = liste;
        this.dinleyici = dinleyici;
    }

    public void guncelle(List<Ders> yeniListe) {
        this.liste = yeniListe;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DersHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ders, parent, false);
        return new DersHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull DersHolder h, int position) {
        final Ders d = liste.get(position);
        h.tvAd.setText(d.ad);
        h.tvKredi.setText(h.itemView.getContext()
                .getString(R.string.satir_kredi, d.kredi));
        h.tvHarf.setText(d.harfNotu);

        h.itemView.setOnClickListener(v -> dinleyici.tiklandi(d));
        h.itemView.setOnLongClickListener(v -> {
            dinleyici.uzunBasildi(d);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return liste.size();
    }

    static class DersHolder extends RecyclerView.ViewHolder {
        final TextView tvAd, tvKredi, tvHarf;

        DersHolder(View v) {
            super(v);
            tvAd = v.findViewById(R.id.tvDersAd);
            tvKredi = v.findViewById(R.id.tvDersKredi);
            tvHarf = v.findViewById(R.id.tvDersHarf);
        }
    }
}
