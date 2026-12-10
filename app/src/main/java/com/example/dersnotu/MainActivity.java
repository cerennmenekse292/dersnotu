package com.example.dersnotu;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements DersAdapter.Dinleyici {

    private DbHelper db;
    private DersAdapter adapter;
    private RecyclerView rvDersler;
    private TextView tvBos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle(R.string.baslik_dersler);

        db = new DbHelper(this);
        rvDersler = findViewById(R.id.rvDersler);
        tvBos = findViewById(R.id.tvBos);
        Button btnDersEkle = findViewById(R.id.btnDersEkle);
        Button btnOzet = findViewById(R.id.btnOzet);

        adapter = new DersAdapter(new ArrayList<>(), this);
        rvDersler.setLayoutManager(new LinearLayoutManager(this));
        rvDersler.setAdapter(adapter);

        btnDersEkle.setOnClickListener(v ->
                startActivity(new Intent(this, DersEkleActivity.class)));
        btnOzet.setOnClickListener(v ->
                startActivity(new Intent(this, OzetActivity.class)));
    }

    // Diğer ekrandan dönünce ve ekran döndürülünce liste veritabanından yeniden okunur
    @Override
    protected void onResume() {
        super.onResume();
        listeyiYukle();
    }

    private void listeyiYukle() {
        SharedPreferences prefs = getSharedPreferences(Sabitler.PREFS_AD, Context.MODE_PRIVATE);
        int siralama = prefs.getInt(Sabitler.PREF_SIRALAMA, Sabitler.SIRALA_AD);
        List<Ders> liste = db.hepsiniOku(siralama);
        adapter.guncelle(liste);
        tvBos.setVisibility(liste.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void tiklandi(Ders d) {
        Intent i = new Intent(this, DersEkleActivity.class);
        i.putExtra(Sabitler.EXTRA_DERS_ID, d.id);
        startActivity(i);
    }

    @Override
    public void uzunBasildi(Ders d) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.silme_baslik)
                .setMessage(getString(R.string.silme_mesaj, d.ad))
                .setPositiveButton(R.string.evet, (dialog, which) -> {
                    db.sil(d.id);
                    Toast.makeText(this, R.string.mesaj_silindi, Toast.LENGTH_SHORT).show();
                    listeyiYukle();
                })
                .setNegativeButton(R.string.hayir, null)
                .show();
    }

    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }
}
