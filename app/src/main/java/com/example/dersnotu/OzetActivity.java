package com.example.dersnotu;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class OzetActivity extends AppCompatActivity {

    private static final String PREF_KATSAYI_JSON = "katsayi_json";
    private static final Map<String, Double> VARSAYILAN_KATSAYILAR = new HashMap<>();

    static {
        VARSAYILAN_KATSAYILAR.put("AA", 4.0);
        VARSAYILAN_KATSAYILAR.put("BA", 3.5);
        VARSAYILAN_KATSAYILAR.put("BB", 3.0);
        VARSAYILAN_KATSAYILAR.put("CB", 2.5);
        VARSAYILAN_KATSAYILAR.put("CC", 2.0);
        VARSAYILAN_KATSAYILAR.put("DC", 1.5);
        VARSAYILAN_KATSAYILAR.put("DD", 1.0);
        VARSAYILAN_KATSAYILAR.put("FD", 0.5);
        VARSAYILAN_KATSAYILAR.put("FF", 0.0);
    }

    private DbHelper db;
    private SharedPreferences prefs;
    private AgIstemci ag;
    private Map<String, Double> katsayilar;
    private TextView tvOrtalama, tvToplamKredi;
    private Button btnKatsayiCek;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ozet);
        setTitle(R.string.baslik_ozet);

        db = new DbHelper(this);
        ag = new AgIstemci();
        prefs = getSharedPreferences(Sabitler.PREFS_AD, Context.MODE_PRIVATE);
        tvOrtalama = findViewById(R.id.tvOrtalama);
        tvToplamKredi = findViewById(R.id.tvToplamKredi);
        btnKatsayiCek = findViewById(R.id.btnKatsayiCek);
        RadioGroup rgSiralama = findViewById(R.id.rgSiralama);

        // Daha önce ağdan çekilen katsayılar kayıtlıysa onları kullan
        katsayilar = kayitliKatsayilariOku();

        // Önce seçimi işaretle, sonra dinleyici bağla
        int siralama = prefs.getInt(Sabitler.PREF_SIRALAMA, Sabitler.SIRALA_AD);
        rgSiralama.check(siralama == Sabitler.SIRALA_HARF ? R.id.rbHarf : R.id.rbAd);
        rgSiralama.setOnCheckedChangeListener((grup, secilenId) -> {
            int yeni = (secilenId == R.id.rbHarf) ? Sabitler.SIRALA_HARF : Sabitler.SIRALA_AD;
            prefs.edit().putInt(Sabitler.PREF_SIRALAMA, yeni).apply();
        });

        btnKatsayiCek.setOnClickListener(v -> katsayilariCek());
        ozetiGoster();
    }

    private void ozetiGoster() {
        List<Ders> dersler = db.hepsiniOku(Sabitler.SIRALA_AD);
        int toplamKredi = 0;
        double toplamPuan = 0;
        for (Ders d : dersler) {
            Double katsayi = katsayilar.get(d.harfNotu);
            if (katsayi == null) {
                continue;
            }
            toplamPuan += katsayi * d.kredi;
            toplamKredi += d.kredi;
        }
        double ortalama = toplamKredi > 0 ? toplamPuan / toplamKredi : 0;
        tvOrtalama.setText(getString(R.string.ortalama_etiket, ortalama));
        tvToplamKredi.setText(getString(R.string.toplam_kredi, toplamKredi));
    }

    private void katsayilariCek() {
        btnKatsayiCek.setEnabled(false);
        ag.getir(Sabitler.KATSAYI_URL, new AgIstemci.Sonuc() {
            @Override
            public void basarili(String govde) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                btnKatsayiCek.setEnabled(true);
                Map<String, Double> yeni = katsayilariAyristir(govde);
                if (yeni == null) {
                    Toast.makeText(OzetActivity.this, R.string.ag_hata, Toast.LENGTH_LONG).show();
                    return;
                }
                katsayilar = yeni;
                prefs.edit().putString(PREF_KATSAYI_JSON, govde).apply();
                ozetiGoster();
                Toast.makeText(OzetActivity.this, R.string.ag_basarili, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void hata(String mesaj) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                btnKatsayiCek.setEnabled(true);
                Toast.makeText(OzetActivity.this, R.string.ag_hata, Toast.LENGTH_LONG).show();
            }
        });
    }

    private Map<String, Double> kayitliKatsayilariOku() {
        String kayitli = prefs.getString(PREF_KATSAYI_JSON, null);
        if (kayitli != null) {
            Map<String, Double> harita = katsayilariAyristir(kayitli);
            if (harita != null) {
                return harita;
            }
        }
        return new HashMap<>(VARSAYILAN_KATSAYILAR);
    }

    // Bozuk ya da boş JSON gelirse null döner, uygulama çökmez
    private Map<String, Double> katsayilariAyristir(String json) {
        try {
            JSONObject nesne = new JSONObject(json);
            Map<String, Double> harita = new HashMap<>();
            Iterator<String> anahtarlar = nesne.keys();
            while (anahtarlar.hasNext()) {
                String anahtar = anahtarlar.next();
                harita.put(anahtar, nesne.getDouble(anahtar));
            }
            return harita.isEmpty() ? null : harita;
        } catch (JSONException e) {
            return null;
        }
    }

    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }
}
