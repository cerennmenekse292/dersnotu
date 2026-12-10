package com.example.dersnotu;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.SQLException;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class DersEkleActivity extends AppCompatActivity {

    private static final int KREDI_MIN = 1;
    private static final int KREDI_MAX = 30;
    private static final String AYRAC = " / ";
    private static final int YENI_KAYIT = -1;

    private DbHelper db;
    private EditText etAd, etKredi, etDonem;
    private Spinner spHarf;
    private int dersId = YENI_KAYIT;

    // İzin penceresinin sonucu
    private final ActivityResultLauncher<String> izinIstegi =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), verildi -> {
                if (verildi) {
                    kisiSec();
                } else {
                    Toast.makeText(this, R.string.izin_reddedildi, Toast.LENGTH_LONG).show();
                }
            });

    // Rehberden seçilen kişinin sonucu
    private final ActivityResultLauncher<Intent> kisiSecici =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), sonuc -> {
                if (sonuc.getResultCode() == RESULT_OK && sonuc.getData() != null) {
                    kisiAdiniYaz(sonuc.getData().getData());
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ders_ekle);

        db = new DbHelper(this);
        etAd = findViewById(R.id.etAd);
        etKredi = findViewById(R.id.etKredi);
        etDonem = findViewById(R.id.etDonem);
        spHarf = findViewById(R.id.spHarf);
        Button btnHocaSec = findViewById(R.id.btnHocaSec);
        Button btnKaydet = findViewById(R.id.btnKaydet);

        ArrayAdapter<String> harfAdaptoru = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, Sabitler.HARF_NOTLARI);
        harfAdaptoru.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spHarf.setAdapter(harfAdaptoru);

        dersId = getIntent().getIntExtra(Sabitler.EXTRA_DERS_ID, YENI_KAYIT);
        if (dersId == YENI_KAYIT) {
            setTitle(R.string.baslik_ders_ekle);
        } else {
            setTitle(R.string.baslik_ders_duzenle);
            // Ekran döndüğünde alanlar kendiliğinden geri gelir, o yüzden sadece ilk açılışta doldur
            if (savedInstanceState == null) {
                formuDoldur();
            }
        }

        btnHocaSec.setOnClickListener(v -> hocaSecTiklandi());
        btnKaydet.setOnClickListener(v -> kaydet());
    }

    private void formuDoldur() {
        Ders d = db.tekOku(dersId);
        if (d == null) {
            finish();
            return;
        }
        etAd.setText(d.ad);
        etKredi.setText(String.valueOf(d.kredi));
        etDonem.setText(d.donem);
        for (int i = 0; i < Sabitler.HARF_NOTLARI.length; i++) {
            if (Sabitler.HARF_NOTLARI[i].equals(d.harfNotu)) {
                spHarf.setSelection(i);
                break;
            }
        }
    }

    private void hocaSecTiklandi() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                == PackageManager.PERMISSION_GRANTED) {
            kisiSec();
        } else {
            izinIstegi.launch(Manifest.permission.READ_CONTACTS);
        }
    }

    private void kisiSec() {
        kisiSecici.launch(new Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI));
    }

    private void kisiAdiniYaz(Uri uri) {
        if (uri == null) {
            return;
        }
        String[] sutunlar = {ContactsContract.Contacts.DISPLAY_NAME};
        try (Cursor c = getContentResolver().query(uri, sutunlar, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                String hoca = c.getString(0);
                String mevcut = etDonem.getText().toString().trim();
                etDonem.setText(mevcut.isEmpty() ? hoca : mevcut + AYRAC + hoca);
            }
        } catch (SecurityException e) {
            Toast.makeText(this, R.string.izin_reddedildi, Toast.LENGTH_LONG).show();
        }
    }

    private void kaydet() {
        String ad = etAd.getText().toString().trim();
        String krediMetni = etKredi.getText().toString().trim();
        String donem = etDonem.getText().toString().trim();
        String harf = (String) spHarf.getSelectedItem();

        if (ad.isEmpty()) {
            etAd.setError(getString(R.string.hata_ad_bos));
            etAd.requestFocus();
            return;
        }
        if (krediMetni.isEmpty()) {
            etKredi.setError(getString(R.string.hata_kredi_bos));
            etKredi.requestFocus();
            return;
        }
        int kredi;
        try {
            kredi = Integer.parseInt(krediMetni);
        } catch (NumberFormatException e) {
            etKredi.setError(getString(R.string.hata_kredi_gecersiz));
            etKredi.requestFocus();
            return;
        }
        if (kredi < KREDI_MIN || kredi > KREDI_MAX) {
            etKredi.setError(getString(R.string.hata_kredi_gecersiz));
            etKredi.requestFocus();
            return;
        }
        if (harf == null) {
            Toast.makeText(this, R.string.hata_harf_gecersiz, Toast.LENGTH_SHORT).show();
            return;
        }

        Ders d = new Ders(dersId == YENI_KAYIT ? 0 : dersId, ad, kredi, harf, donem);
        boolean basarili;
        try {
            basarili = (dersId == YENI_KAYIT) ? db.ekle(d) != -1 : db.guncelle(d) > 0;
        } catch (SQLException e) {
            basarili = false;
        }

        if (basarili) {
            Toast.makeText(this, R.string.mesaj_kaydedildi, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, R.string.mesaj_kayit_hatasi, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }
}
