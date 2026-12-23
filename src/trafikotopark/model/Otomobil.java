package trafikotopark.model;

import java.time.LocalDateTime;
import trafikotopark.hata.GecersizPlakaException;

/** Saatlik ücreti 40 TL olan standart araç. */
public class Otomobil extends Arac {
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
