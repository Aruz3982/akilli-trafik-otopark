package trafikotopark.hata;

/** Otoparkla ilgili bütün hataların ortak üst sınıfı. */
public class OtoparkException extends Exception {
    public OtoparkException(String mesaj) {
        super(mesaj);
    }
}
