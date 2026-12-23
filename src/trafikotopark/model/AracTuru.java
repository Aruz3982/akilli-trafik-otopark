package trafikotopark.model;

import java.time.LocalDateTime;
import trafikotopark.hata.GecersizPlakaException;

/** Araç türleri. Türe göre doğru alt sınıfın nesnesini de üretir. */
public enum AracTuru {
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
