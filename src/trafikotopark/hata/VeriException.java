package trafikotopark.hata;

/** Veri dosyası okunamadığında veya yazılamadığında fırlatılır. */
public class VeriException extends Exception {
    public VeriException(String mesaj, Throwable neden) {
        super(mesaj, neden);
    }
}
