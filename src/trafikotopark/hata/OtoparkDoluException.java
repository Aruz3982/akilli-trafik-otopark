package trafikotopark.hata;

/** Boş park yeri kalmadığında fırlatılır. */
public class OtoparkDoluException extends OtoparkException {
    public OtoparkDoluException(int kapasite) {
        super("Otopark dolu! Kapasite: " + kapasite + " araç.");
    }
}
