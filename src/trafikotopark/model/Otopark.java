package trafikotopark.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import trafikotopark.hata.AracBulunamadiException;
import trafikotopark.hata.GecersizPlakaException;
import trafikotopark.hata.OtoparkDoluException;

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
