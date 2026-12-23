import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Park yerlerini ve çıkış yapmış araçların geçmişini yönetir. */
public class Otopark {
    public static final int VARSAYILAN_KAPASITE = 20;
    public static final double ABONE_INDIRIMI = 20;

    private final Arac[] yerler;
    private final List<ParkKaydi> gecmis = new ArrayList<>();

    public Otopark() {
        this(VARSAYILAN_KAPASITE);
    }

    public Otopark(int kapasite) {
        if (kapasite <= 0) {
            throw new IllegalArgumentException("Kapasite pozitif olmalıdır.");
        }
        yerler = new Arac[kapasite];
    }

    /** Aracı ilk boş yere koyar ve yerin sırasını (0'dan başlar) döndürür. */
    public int aracGirisi(Arac arac) throws OtoparkDoluException, GecersizPlakaException {
        if (yerBul(arac.getPlaka()) >= 0) {
            throw new GecersizPlakaException(arac.getPlaka() + " plakalı araç zaten otoparkta.");
        }
        for (int i = 0; i < yerler.length; i++) {
            if (yerler[i] == null) {
                yerler[i] = arac;
                return i;
            }
        }
        throw new OtoparkDoluException(yerler.length);
    }

    /** Aracı çıkarır, ücreti hesaplar ve geçmişe ekler. */
    public ParkKaydi aracCikisi(String plaka, boolean abone)
            throws AracBulunamadiException, GecersizPlakaException {
        String aranan = Arac.plakaDuzenle(plaka);
        int yer = yerBul(aranan);
        if (yer < 0) {
            throw new AracBulunamadiException(aranan);
        }
        Arac arac = yerler[yer];
        LocalDateTime cikis = LocalDateTime.now();
        long saat = arac.parkSaati(cikis);
        double ucret = abone ? arac.ucretHesapla(saat, ABONE_INDIRIMI) : arac.ucretHesapla(saat);

        ParkKaydi kayit = new ParkKaydi(aranan, arac.getTur(), arac.getGirisZamani(), cikis, ucret);
        yerler[yer] = null;
        gecmis.add(kayit);
        return kayit;
    }

    private int yerBul(String plaka) {
        for (int i = 0; i < yerler.length; i++) {
            if (yerler[i] != null && yerler[i].getPlaka().equals(plaka)) {
                return i;
            }
        }
        return -1;
    }

    /** Dosyadan okunan aracı kayıtlı yerine koyar. */
    public void yereKoy(int yer, Arac arac) {
        if (yerler[yer] != null) {
            throw new IllegalArgumentException("Yer dolu: " + (yer + 1));
        }
        yerler[yer] = arac;
    }

    public void gecmiseEkle(ParkKaydi kayit) {
        gecmis.add(kayit);
    }

    public Arac getArac(int yer) {
        return yerler[yer];
    }

    public int getKapasite() {
        return yerler.length;
    }

    public int bosYerSayisi() {
        int bos = 0;
        for (Arac arac : yerler) {
            if (arac == null) {
                bos++;
            }
        }
        return bos;
    }

    public double toplamGelir() {
        double toplam = 0;
        for (ParkKaydi kayit : gecmis) {
            toplam += kayit.getUcret();
        }
        return toplam;
    }

    /** Liste dışarıdan değiştirilemesin diye salt okunur verilir. */
    public List<ParkKaydi> getGecmis() {
        return Collections.unmodifiableList(gecmis);
    }
}

/** Otoparktan çıkmış bir aracın değişmeyen kaydı. */
class ParkKaydi {
    private final String plaka;
    private final AracTuru tur;
    private final LocalDateTime giris;
    private final LocalDateTime cikis;
    private final double ucret;

    public ParkKaydi(String plaka, AracTuru tur, LocalDateTime giris, LocalDateTime cikis, double ucret) {
        this.plaka = plaka;
        this.tur = tur;
        this.giris = giris;
        this.cikis = cikis;
        this.ucret = ucret;
    }

    public String getPlaka() { return plaka; }
    public AracTuru getTur() { return tur; }
    public LocalDateTime getGiris() { return giris; }
    public LocalDateTime getCikis() { return cikis; }
    public double getUcret() { return ucret; }
}

// ===== Araçlar =====

/** Saate göre ücreti hesaplanabilen her şeyin uyması gereken sözleşme. */
interface Ucretlendirilebilir {
    double ucretHesapla(long saat);
}

/** Bütün araçların ortak özelliklerini tutan soyut sınıf. */
abstract class Arac implements Ucretlendirilebilir {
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

/** Saatlik ücreti 40 TL olan standart araç. */
class Otomobil extends Arac {
    private static final double SAATLIK = 40;

    public Otomobil(String plaka) throws GecersizPlakaException {
        super(plaka);
    }

    public Otomobil(String plaka, LocalDateTime girisZamani) throws GecersizPlakaException {
        super(plaka, girisZamani);
    }

    @Override
    public double ucretHesapla(long saat) {
        return saat * SAATLIK;
    }

    @Override
    public AracTuru getTur() {
        return AracTuru.OTOMOBIL;
    }
}

/** Az yer kapladığı için yarı ücret ödeyen araç. */
class Motosiklet extends Arac {
    private static final double SAATLIK = 20;

    public Motosiklet(String plaka) throws GecersizPlakaException {
        super(plaka);
    }

    public Motosiklet(String plaka, LocalDateTime girisZamani) throws GecersizPlakaException {
        super(plaka, girisZamani);
    }

    @Override
    public double ucretHesapla(long saat) {
        return saat * SAATLIK;
    }

    @Override
    public AracTuru getTur() {
        return AracTuru.MOTOSIKLET;
    }
}

/** Saatlik ücrete ek olarak sabit ağır araç bedeli ödeyen araç. */
class Kamyon extends Arac {
    private static final double SAATLIK = 80;
    private static final double AGIR_ARAC_BEDELI = 50;

    public Kamyon(String plaka) throws GecersizPlakaException {
        super(plaka);
    }

    public Kamyon(String plaka, LocalDateTime girisZamani) throws GecersizPlakaException {
        super(plaka, girisZamani);
    }

    @Override
    public double ucretHesapla(long saat) {
        return saat * SAATLIK + AGIR_ARAC_BEDELI;
    }

    @Override
    public AracTuru getTur() {
        return AracTuru.KAMYON;
    }
}

/** Araç türleri. Türe göre doğru alt sınıfın nesnesini de üretir. */
enum AracTuru {
    OTOMOBIL("Otomobil"),
    MOTOSIKLET("Motosiklet"),
    KAMYON("Kamyon");

    private final String ad;

    AracTuru(String ad) {
        this.ad = ad;
    }

    public String getAd() {
        return ad;
    }

    public Arac olustur(String plaka, LocalDateTime giris) throws GecersizPlakaException {
        return switch (this) {
            case OTOMOBIL -> new Otomobil(plaka, giris);
            case MOTOSIKLET -> new Motosiklet(plaka, giris);
            case KAMYON -> new Kamyon(plaka, giris);
        };
    }

    @Override
    public String toString() {
        return ad;
    }
}

// ===== Hatalar =====

/** Otoparkla ilgili bütün hataların ortak üst sınıfı. */
class OtoparkException extends Exception {
    public OtoparkException(String mesaj) {
        super(mesaj);
    }
}

/** Boş park yeri kalmadığında fırlatılır. */
class OtoparkDoluException extends OtoparkException {
    public OtoparkDoluException(int kapasite) {
        super("Otopark dolu! Kapasite: " + kapasite + " araç.");
    }
}

/** Plaka biçimi yanlışsa veya aynı plaka zaten içerideyse fırlatılır. */
class GecersizPlakaException extends OtoparkException {
    public GecersizPlakaException(String mesaj) {
        super(mesaj);
    }
}

/** Çıkışı istenen araç otoparkta yoksa fırlatılır. */
class AracBulunamadiException extends OtoparkException {
    public AracBulunamadiException(String plaka) {
        super(plaka + " plakalı araç otoparkta bulunamadı.");
    }
}
