package com.example.dersnotu;

import android.os.Handler;
import android.os.Looper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AgIstemci {

    public interface Sonuc {
        void basarili(String govde);
        void hata(String mesaj);
    }

    private static final int ZAMAN_ASIMI_MS = 8000;

    private final ExecutorService arkaPlan = Executors.newSingleThreadExecutor();
    private final Handler anaThread = new Handler(Looper.getMainLooper());

    // İstek arka plan thread'inde yapılır, sonuç ana thread'e geri verilir
    public void getir(String adres, Sonuc sonuc) {
        arkaPlan.execute(() -> {
            HttpURLConnection baglanti = null;
            try {
                URL url = new URL(adres);
                baglanti = (HttpURLConnection) url.openConnection();
                baglanti.setRequestMethod("GET");
                baglanti.setConnectTimeout(ZAMAN_ASIMI_MS);
                baglanti.setReadTimeout(ZAMAN_ASIMI_MS);

                int kod = baglanti.getResponseCode();
                if (kod != HttpURLConnection.HTTP_OK) {
                    anaThread.post(() -> sonuc.hata("HTTP " + kod));
                    return;
                }

                StringBuilder govde = new StringBuilder();
                try (BufferedReader okuyucu = new BufferedReader(
                        new InputStreamReader(baglanti.getInputStream(), StandardCharsets.UTF_8))) {
                    String satir;
                    while ((satir = okuyucu.readLine()) != null) {
                        govde.append(satir).append('\n');
                    }
                }
                final String metin = govde.toString();
                anaThread.post(() -> sonuc.basarili(metin));
            } catch (IOException e) {
                final String mesaj = String.valueOf(e.getMessage());
                anaThread.post(() -> sonuc.hata(mesaj));
            } finally {
                if (baglanti != null) {
                    baglanti.disconnect();
                }
            }
        });
    }
}
