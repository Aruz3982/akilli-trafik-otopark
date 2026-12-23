import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

/** Dört yönlü kavşak. Her ilerle() çağrısı bir saniyelik simülasyondur. */
public class Kavsak {
    private static final int SARI_SURESI = 2;

    private final Map<Yon, Integer> kuyruk = new EnumMap<>(Yon.class);
    private final Random rastgele;
    private IsikStratejisi strateji;

    private boolean kuzeyGuneyAcik = true;
    private boolean sariYaniyor = false;
    private int kalanSure;
    private int gecenArac;
    private long toplamBekleme; // araç-saniye

    public Kavsak() {
        this(new AkilliStrateji(), new Random());
    }

    public Kavsak(IsikStratejisi strateji, Random rastgele) {
        this.strateji = strateji;
        this.rastgele = rastgele;
        for (Yon yon : Yon.values()) {
            kuyruk.put(yon, 0);
        }
        kalanSure = strateji.yesilSuresi(0);
    }

    /** Simülasyonu bir saniye ilerletir. */
    public void ilerle() {
        for (Yon yon : Yon.values()) {
            if (rastgele.nextDouble() < yon.getGelisOlasiligi()) {
                kuyruk.merge(yon, 1, Integer::sum);
            }
            if (getIsik(yon) == IsikRengi.YESIL && kuyruk.get(yon) > 0) {
                kuyruk.merge(yon, -1, Integer::sum);
                gecenArac++;
            }
            toplamBekleme += kuyruk.get(yon);
        }
        kalanSure--;
        if (kalanSure <= 0) {
            isikDegistir();
        }
    }

    private void isikDegistir() {
        if (sariYaniyor) {
            sariYaniyor = false;
            kuzeyGuneyAcik = !kuzeyGuneyAcik;
            kalanSure = strateji.yesilSuresi(enUzunKuyruk());
        } else {
            sariYaniyor = true;
            kalanSure = SARI_SURESI;
        }
    }

    /** Geçiş hakkı olan iki yönden kuyruğu uzun olanı döndürür. */
    private int enUzunKuyruk() {
        return kuzeyGuneyAcik
                ? Math.max(kuyruk.get(Yon.KUZEY), kuyruk.get(Yon.GUNEY))
                : Math.max(kuyruk.get(Yon.DOGU), kuyruk.get(Yon.BATI));
    }

    public IsikRengi getIsik(Yon yon) {
        if (yon.kuzeyGuneyMi() != kuzeyGuneyAcik) {
            return IsikRengi.KIRMIZI;
        }
        return sariYaniyor ? IsikRengi.SARI : IsikRengi.YESIL;
    }

    /** Kayıtlı sayaçları geri yükler. */
    public void durumYukle(int gecenArac, long toplamBekleme, Map<Yon, Integer> kayitliKuyruk) {
        this.gecenArac = gecenArac;
        this.toplamBekleme = toplamBekleme;
        kuyruk.putAll(kayitliKuyruk);
    }

    public void sifirla() {
        kuyruk.replaceAll((yon, adet) -> 0);
        gecenArac = 0;
        toplamBekleme = 0;
        kuzeyGuneyAcik = true;
        sariYaniyor = false;
        kalanSure = strateji.yesilSuresi(0);
    }

    /** Araç başına ortalama bekleme (saniye). */
    public double ortalamaBekleme() {
        return gecenArac == 0 ? 0 : (double) toplamBekleme / gecenArac;
    }

    /** Yeni kural bir sonraki yeşil ışıkta geçerli olur. */
    public void setStrateji(IsikStratejisi strateji) {
        this.strateji = strateji;
    }

    public IsikStratejisi getStrateji() { return strateji; }
    public int getKuyruk(Yon yon) { return kuyruk.get(yon); }
    public int getKalanSure() { return kalanSure; }
    public int getGecenArac() { return gecenArac; }
    public long getToplamBekleme() { return toplamBekleme; }
}

/** Kavşağa araç gelen yönler. */
enum Yon {
    KUZEY("Kuzey", 0.35),
    GUNEY("Güney", 0.35),
    DOGU("Doğu", 0.15),
    BATI("Batı", 0.15);

    private final String ad;
    private final double gelisOlasiligi;

    Yon(String ad, double gelisOlasiligi) {
        this.ad = ad;
        this.gelisOlasiligi = gelisOlasiligi;
    }

    public String getAd() {
        return ad;
    }

    /** Bir saniye içinde bu yönden araç gelme olasılığı. */
    public double getGelisOlasiligi() {
        return gelisOlasiligi;
    }

    public boolean kuzeyGuneyMi() {
        return this == KUZEY || this == GUNEY;
    }
}

/** Trafik ışığının renkleri. */
enum IsikRengi {
    KIRMIZI, SARI, YESIL
}

// ===== Işık kuralları =====

/** Yeşil ışığın kaç saniye yanacağına karar veren kural. */
interface IsikStratejisi {
    int yesilSuresi(int bekleyenArac);

    String getAd();
}

/** Akıllı ışık: kuyruk uzadıkça yeşil süresini uzatır. */
class AkilliStrateji implements IsikStratejisi {
    private static final int EN_AZ = 4;
    private static final int EN_COK = 25;

    @Override
    public int yesilSuresi(int bekleyenArac) {
        return Math.max(EN_AZ, Math.min(EN_COK, bekleyenArac + 2));
    }

    @Override
    public String getAd() {
        return "Akıllı";
    }
}

/** Klasik ışık: yoğunluğa bakmadan hep aynı süre. */
class SabitStrateji implements IsikStratejisi {
    private static final int SURE = 10;

    @Override
    public int yesilSuresi(int bekleyenArac) {
        return SURE;
    }

    @Override
    public String getAd() {
        return "Sabit süre";
    }
}
