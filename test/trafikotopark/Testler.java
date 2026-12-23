package trafikotopark;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Random;
import trafikotopark.hata.*;
import trafikotopark.model.*;
import trafikotopark.veri.DosyaDeposu;

/** Ek kütüphane gerektirmeyen küçük test programı. */
public class Testler {
    private static int gecen;
    private static int kalan;

    interface Islem { void calistir() throws Exception; }

    static void kontrol(String ad, boolean sonuc) {
        System.out.println((sonuc ? "[GEÇTİ] " : "[KALDI] ") + ad);
        if (sonuc) gecen++; else kalan++;
    }

    static void hataBekle(String ad, Class<? extends Exception> beklenen, Islem islem) {
        try {
            islem.calistir();
            kontrol(ad, false);
        } catch (Exception e) {
            kontrol(ad, beklenen.isInstance(e));
        }
    }

    public static void main(String[] args) throws Exception {
        LocalDateTime simdi = LocalDateTime.now();

        kontrol("Otomobil 3 saat = 120 TL", new Otomobil("34ABC123").ucretHesapla(3) == 120);
        kontrol("Motosiklet 3 saat = 60 TL", new Motosiklet("34ABC123").ucretHesapla(3) == 60);
        kontrol("Kamyon 3 saat = 290 TL", new Kamyon("34ABC123").ucretHesapla(3) == 290);
        kontrol("Abone indirimi (overload) = 96 TL", new Otomobil("34ABC123").ucretHesapla(3, 20) == 96);
        kontrol("Plaka düzenleniyor", new Otomobil("34 abc 123").getPlaka().equals("34ABC123"));
        kontrol("61 dakika = 2 saat", new Otomobil("34ABC123", simdi).parkSaati(simdi.plusMinutes(61)) == 2);
        kontrol("Yeni giren araç en az 1 saat", new Otomobil("34ABC123", simdi).parkSaati(simdi) == 1);

        Otopark kucuk = new Otopark(1);
        kucuk.aracGirisi(new Otomobil("06AA111"));
        hataBekle("Aynı plaka iki kez giremez", GecersizPlakaException.class,
                () -> kucuk.aracGirisi(new Otomobil("06AA111")));
        hataBekle("Dolu otopark hata verir", OtoparkDoluException.class,
                () -> kucuk.aracGirisi(new Otomobil("06AA222")));
        hataBekle("Olmayan araç çıkamaz", AracBulunamadiException.class,
                () -> kucuk.aracCikisi("06AA999", false));
        hataBekle("82 il kodu geçersiz", GecersizPlakaException.class, () -> new Otomobil("82AA111"));
        hataBekle("Q, W, X harfleri geçersiz", GecersizPlakaException.class, () -> new Otomobil("34QWX11"));

        Path klasor = Files.createTempDirectory("otopark-test");
        DosyaDeposu depo = new DosyaDeposu(klasor);
        Otopark ilk = new Otopark();
        ilk.aracGirisi(new Kamyon("41KM500", simdi.minusHours(2)));
        ilk.aracGirisi(new Motosiklet("35MT77"));
        ilk.aracCikisi("41KM500", true);
        Kavsak k1 = new Kavsak(new AkilliStrateji(), new Random(1));
        for (int i = 0; i < 100; i++) k1.ilerle();
        depo.otoparkKaydet(ilk);
        depo.kavsakKaydet(k1);

        Otopark ikinci = new Otopark();
        Kavsak k2 = new Kavsak();
        DosyaDeposu yeniDepo = new DosyaDeposu(klasor);
        yeniDepo.otoparkYukle(ikinci);
        yeniDepo.kavsakYukle(k2);
        kontrol("Park eden araç aynı yerde yüklendi", ikinci.getArac(0) == null
                && ikinci.getArac(1).getPlaka().equals("35MT77") && ikinci.getArac(1) instanceof Motosiklet);
        kontrol("Geçmiş ve gelir yüklendi", ikinci.getGecmis().size() == 1
                && ikinci.toplamGelir() == ilk.toplamGelir());
        kontrol("Trafik sayaçları yüklendi", k2.getGecenArac() == k1.getGecenArac()
                && k2.getKuyruk(Yon.KUZEY) == k1.getKuyruk(Yon.KUZEY));

        Files.writeString(klasor.resolve("otopark.csv"), "bozuk satır");
        hataBekle("Bozuk dosya VeriException verir", VeriException.class,
                () -> yeniDepo.otoparkYukle(new Otopark()));

        Kavsak isik = new Kavsak(new AkilliStrateji(), new Random(3));
        boolean cakisma = false;
        for (int i = 0; i < 5000; i++) {
            isik.ilerle();
            cakisma |= isik.getIsik(Yon.KUZEY) != IsikRengi.KIRMIZI && isik.getIsik(Yon.DOGU) != IsikRengi.KIRMIZI;
        }
        kontrol("Kesişen yönler aynı anda geçemez", !cakisma);

        karsilastir();
        System.out.println("\nSonuç: " + gecen + " geçti, " + kalan + " kaldı");
        System.exit(kalan == 0 ? 0 : 1);
    }

    /** İki ışık kuralını aynı araç gelişleriyle (aynı tohum) 1'er saat çalıştırır. */
    static void karsilastir() {
        double sabit = 0, akilli = 0;
        int sabitGecen = 0, akilliGecen = 0, tekrar = 30;
        for (int tohum = 1; tohum <= tekrar; tohum++) {
            Kavsak s = new Kavsak(new SabitStrateji(), new Random(tohum));
            Kavsak a = new Kavsak(new AkilliStrateji(), new Random(tohum));
            for (int i = 0; i < 3600; i++) {
                s.ilerle();
                a.ilerle();
            }
            sabit += s.ortalamaBekleme() / tekrar;
            akilli += a.ortalamaBekleme() / tekrar;
            sabitGecen += s.getGecenArac();
            akilliGecen += a.getGecenArac();
        }
        System.out.printf("%n%d x 1 saat | Sabit: %.1f sn, %d araç | Akıllı: %.1f sn, %d araç%n",
                tekrar, sabit, sabitGecen / tekrar, akilli, akilliGecen / tekrar);
    }
}
