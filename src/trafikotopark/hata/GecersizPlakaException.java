package trafikotopark.hata;

/** Plaka biçimi yanlışsa veya aynı plaka zaten içerideyse fırlatılır. */
public class GecersizPlakaException extends OtoparkException {
    public GecersizPlakaException(String mesaj) {
        super(mesaj);
    }
}
