package trafikotopark.hata;

/** Çıkışı istenen araç otoparkta yoksa fırlatılır. */
public class AracBulunamadiException extends OtoparkException {
    public AracBulunamadiException(String plaka) {
        super(plaka + " plakalı araç otoparkta bulunamadı.");
    }
}
