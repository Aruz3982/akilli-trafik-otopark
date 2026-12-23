package trafikotopark.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Locale;
import trafikotopark.hata.GecersizPlakaException;

/** Bütün araçların ortak özelliklerini tutan soyut sınıf. */
public abstract class Arac implements Ucretlendirilebilir {
    // İl kodu (01-81) + 1-3 harf (Q, W, X kullanılmaz) + 2-5 rakam
    private static final String PLAKA_KALIBI =
            "(0[1-9]|[1-7][0-9]|8[01])[A-PR-VYZ]{1,3}[0-9]{2,5}";

    private final String plaka;
    private final LocalDateTime girisZamani;

    /** Yeni gelen araç: giriş zamanı şu andır. */
    protected Arac(String plaka) throws GecersizPlakaException {
        this(plaka, LocalDateTime.now());
    }

    /** Dosyadan okunan araç: giriş zamanı bellidir. */
    protected Arac(String plaka, LocalDateTime girisZamani) throws GecersizPlakaException {
        this.plaka = plakaDuzenle(plaka);
        this.girisZamani = girisZamani;
    }

    /** Boşlukları siler, büyük harfe çevirir ve biçimi denetler. */
    public static String plakaDuzenle(String plaka) throws GecersizPlakaException {
        String duzgun = plaka == null ? "" : plaka.replaceAll("\\s+", "").toUpperCase(Locale.ENGLISH);
        if (!duzgun.matches(PLAKA_KALIBI)) {
            throw new GecersizPlakaException("Geçersiz plaka: \"" + plaka + "\". Örnek: 34 ABC 123");
        }
        return duzgun;
    }

    /** Alt sınıflar kendi türünü bildirir. */
    public abstract AracTuru getTur();

    /** Overload: abone indirimi uygulanmış ücret. */
    public double ucretHesapla(long saat, double indirimYuzdesi) {
        return ucretHesapla(saat) * (1 - indirimYuzdesi / 100);
    }

    /** Park süresi; başlayan her saat tam sayılır, en az 1 saattir. */
    public long parkSaati(LocalDateTime cikis) {
        long dakika = Duration.between(girisZamani, cikis).toMinutes();
        return Math.max(1, (dakika + 59) / 60);
    }

    public String getPlaka() {
        return plaka;
    }

    public LocalDateTime getGirisZamani() {
        return girisZamani;
    }

    @Override
    public String toString() {
        return getTur().getAd() + " - " + plaka;
    }
}
