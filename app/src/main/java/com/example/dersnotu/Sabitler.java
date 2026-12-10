package com.example.dersnotu;

public final class Sabitler {
    private Sabitler() {}

    // Veritabanı
    public static final String DB_AD = "dersnotu.db";
    public static final int DB_SURUM = 1;
    public static final String TABLO_DERSLER = "dersler";
    public static final String SUTUN_ID = "id";
    public static final String SUTUN_AD = "ad";
    public static final String SUTUN_KREDI = "kredi";
    public static final String SUTUN_HARF = "harf_notu";
    public static final String SUTUN_DONEM = "donem";

    // Intent anahtarı
    public static final String EXTRA_DERS_ID = "ders_id";

    // SharedPreferences
    public static final String PREFS_AD = "ayarlar";
    public static final String PREF_SIRALAMA = "siralama";
    public static final int SIRALA_AD = 0;
    public static final int SIRALA_HARF = 1;

    // Harf notları
    public static final String[] HARF_NOTLARI =
            {"AA", "BA", "BB", "CB", "CC", "DC", "DD", "FD", "FF"};

    // Ağ: katsayılar bu repodaki katsayilar.json dosyasından çekilir
    public static final String KATSAYI_URL =
            "https://raw.githubusercontent.com/cerennmenekse292/dersnotu/main/katsayilar.json";
}
