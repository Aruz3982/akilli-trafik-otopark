package trafikotopark.model;

import java.time.LocalDateTime;
import trafikotopark.hata.GecersizPlakaException;

/** Az yer kapladığı için yarı ücret ödeyen araç. */
public class Motosiklet extends Arac {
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
