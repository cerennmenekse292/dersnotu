package com.example.dersnotu;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DbHelper extends SQLiteOpenHelper {

    public DbHelper(Context context) {
        super(context, Sabitler.DB_AD, null, Sabitler.DB_SURUM);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + Sabitler.TABLO_DERSLER + "("
                + Sabitler.SUTUN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + Sabitler.SUTUN_AD + " TEXT NOT NULL, "
                + Sabitler.SUTUN_KREDI + " INTEGER NOT NULL, "
                + Sabitler.SUTUN_HARF + " TEXT NOT NULL, "
                + Sabitler.SUTUN_DONEM + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int eski, int yeni) {
        db.execSQL("DROP TABLE IF EXISTS " + Sabitler.TABLO_DERSLER);
        onCreate(db);
    }

    private ContentValues degerlereCevir(Ders d) {
        ContentValues v = new ContentValues();
        v.put(Sabitler.SUTUN_AD, d.ad);
        v.put(Sabitler.SUTUN_KREDI, d.kredi);
        v.put(Sabitler.SUTUN_HARF, d.harfNotu);
        v.put(Sabitler.SUTUN_DONEM, d.donem);
        return v;
    }

    // EKLE: yeni satırın id'sini döndürür, hata olursa -1
    public long ekle(Ders d) {
        return getWritableDatabase().insert(Sabitler.TABLO_DERSLER, null, degerlereCevir(d));
    }

    // GÜNCELLE: etkilenen satır sayısını döndürür
    public int guncelle(Ders d) {
        return getWritableDatabase().update(Sabitler.TABLO_DERSLER, degerlereCevir(d),
                Sabitler.SUTUN_ID + "=?", new String[]{String.valueOf(d.id)});
    }

    // SİL
    public int sil(int id) {
        return getWritableDatabase().delete(Sabitler.TABLO_DERSLER,
                Sabitler.SUTUN_ID + "=?", new String[]{String.valueOf(id)});
    }

    // OKU (hepsi): sıralama SharedPreferences'tan gelir
    public List<Ders> hepsiniOku(int siralama) {
        List<Ders> liste = new ArrayList<>();
        String orderBy = (siralama == Sabitler.SIRALA_HARF)
                ? Sabitler.SUTUN_HARF : Sabitler.SUTUN_AD;
        Cursor c = getReadableDatabase().query(Sabitler.TABLO_DERSLER,
                null, null, null, null, null, orderBy);
        try {
            while (c.moveToNext()) {
                liste.add(satirdanDers(c));
            }
        } finally {
            c.close();
        }
        return liste;
    }

    // OKU (tek): düzenleme ekranı için, yoksa null
    public Ders tekOku(int id) {
        Cursor c = getReadableDatabase().query(Sabitler.TABLO_DERSLER, null,
                Sabitler.SUTUN_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);
        try {
            return c.moveToFirst() ? satirdanDers(c) : null;
        } finally {
            c.close();
        }
    }

    private Ders satirdanDers(Cursor c) {
        return new Ders(
                c.getInt(c.getColumnIndexOrThrow(Sabitler.SUTUN_ID)),
                c.getString(c.getColumnIndexOrThrow(Sabitler.SUTUN_AD)),
                c.getInt(c.getColumnIndexOrThrow(Sabitler.SUTUN_KREDI)),
                c.getString(c.getColumnIndexOrThrow(Sabitler.SUTUN_HARF)),
                c.getString(c.getColumnIndexOrThrow(Sabitler.SUTUN_DONEM)));
    }
}
