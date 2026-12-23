package trafikotopark.model;

/** Saate göre ücreti hesaplanabilen her şeyin uyması gereken sözleşme. */
public interface Ucretlendirilebilir {
    double ucretHesapla(long saat);
}
