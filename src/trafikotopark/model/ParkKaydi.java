package trafikotopark.model;

import java.time.LocalDateTime;

/** Otoparktan çıkmış bir aracın değişmeyen kaydı. */
public class ParkKaydi {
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
