import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Verinin nerede saklandığını gizler; ileride veritabanı da takılabilir. */
interface VeriDeposu {
    void otoparkKaydet(Otopark otopark) throws VeriException;

    void otoparkYukle(Otopark otopark) throws VeriException;

    void kavsakKaydet(Kavsak kavsak) throws VeriException;

    void kavsakYukle(Kavsak kavsak) throws VeriException;
}

/** Verileri noktalı virgülle ayrılmış metin dosyalarında saklar. */
public class DosyaDeposu implements VeriDeposu {
    private static final String AYRAC = ";";

    private final Path otoparkDosyasi;
    private final Path gecmisDosyasi;
    private final Path trafikDosyasi;

    public DosyaDeposu(Path klasor) throws VeriException {
        otoparkDosyasi = klasor.resolve("otopark.csv");
        gecmisDosyasi = klasor.resolve("gecmis.csv");
        trafikDosyasi = klasor.resolve("trafik.csv");
        try {
            Files.createDirectories(klasor);
        } catch (IOException e) {
            throw new VeriException("Veri klasörü oluşturulamadı: " + klasor, e);
        }
    }

    @Override
    public void otoparkKaydet(Otopark otopark) throws VeriException {
        List<String> araclar = new ArrayList<>();
        for (int i = 0; i < otopark.getKapasite(); i++) {
            Arac arac = otopark.getArac(i);
            if (arac != null) {
                araclar.add(birlestir(i, arac.getTur().name(), arac.getPlaka(), arac.getGirisZamani()));
            }
        }
        List<String> gecmis = new ArrayList<>();
        for (ParkKaydi k : otopark.getGecmis()) {
            gecmis.add(birlestir(k.getPlaka(), k.getTur().name(), k.getGiris(), k.getCikis(), k.getUcret()));
        }
        yaz(otoparkDosyasi, araclar);
        yaz(gecmisDosyasi, gecmis);
    }

    @Override
    public void otoparkYukle(Otopark otopark) throws VeriException {
        for (String satir : oku(otoparkDosyasi)) {
            try {
                String[] p = satir.split(AYRAC);
                Arac arac = AracTuru.valueOf(p[1]).olustur(p[2], LocalDateTime.parse(p[3]));
                otopark.yereKoy(Integer.parseInt(p[0]), arac);
            } catch (RuntimeException | OtoparkException e) {
                throw bozukSatir(otoparkDosyasi, satir, e);
            }
        }
        for (String satir : oku(gecmisDosyasi)) {
            try {
                String[] p = satir.split(AYRAC);
                otopark.gecmiseEkle(new ParkKaydi(p[0], AracTuru.valueOf(p[1]),
                        LocalDateTime.parse(p[2]), LocalDateTime.parse(p[3]), Double.parseDouble(p[4])));
            } catch (RuntimeException e) {
                throw bozukSatir(gecmisDosyasi, satir, e);
            }
        }
    }

    @Override
    public void kavsakKaydet(Kavsak kavsak) throws VeriException {
        yaz(trafikDosyasi, List.of(birlestir(kavsak.getGecenArac(), kavsak.getToplamBekleme(),
                kavsak.getKuyruk(Yon.KUZEY), kavsak.getKuyruk(Yon.GUNEY),
                kavsak.getKuyruk(Yon.DOGU), kavsak.getKuyruk(Yon.BATI))));
    }

    @Override
    public void kavsakYukle(Kavsak kavsak) throws VeriException {
        for (String satir : oku(trafikDosyasi)) {
            try {
                String[] p = satir.split(AYRAC);
                Map<Yon, Integer> kuyruk = new EnumMap<>(Yon.class);
                for (Yon yon : Yon.values()) {
                    kuyruk.put(yon, Integer.parseInt(p[2 + yon.ordinal()]));
                }
                kavsak.durumYukle(Integer.parseInt(p[0]), Long.parseLong(p[1]), kuyruk);
            } catch (RuntimeException e) {
                throw bozukSatir(trafikDosyasi, satir, e);
            }
        }
    }

    private static String birlestir(Object... alanlar) {
        List<String> parcalar = new ArrayList<>();
        for (Object alan : alanlar) {
            parcalar.add(String.valueOf(alan));
        }
        return String.join(AYRAC, parcalar);
    }

    private static List<String> oku(Path dosya) throws VeriException {
        if (!Files.exists(dosya)) {
            return List.of(); // ilk açılış
        }
        try {
            return Files.readAllLines(dosya);
        } catch (IOException e) {
            throw new VeriException("Dosya okunamadı: " + dosya, e);
        }
    }

    private static void yaz(Path dosya, List<String> satirlar) throws VeriException {
        try {
            Files.write(dosya, satirlar);
        } catch (IOException e) {
            throw new VeriException("Dosya yazılamadı: " + dosya, e);
        }
    }

    private static VeriException bozukSatir(Path dosya, String satir, Exception neden) {
        return new VeriException(dosya + " dosyasında bozuk satır: " + satir, neden);
    }
}

/** Veri dosyası okunamadığında veya yazılamadığında fırlatılır. */
class VeriException extends Exception {
    public VeriException(String mesaj, Throwable neden) {
        super(mesaj, neden);
    }
}
