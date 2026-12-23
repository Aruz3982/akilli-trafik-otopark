package trafikotopark.model;

import java.time.LocalDateTime;
import trafikotopark.hata.GecersizPlakaException;

/** Saatlik ücrete ek olarak sabit ağır araç bedeli ödeyen araç. */
public class Kamyon extends Arac {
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
