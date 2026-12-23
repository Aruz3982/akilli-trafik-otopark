package trafikotopark.veri;

import trafikotopark.hata.VeriException;
import trafikotopark.model.Kavsak;
import trafikotopark.model.Otopark;

/** Verinin nerede saklandığını gizler; ileride veritabanı da takılabilir. */
public interface VeriDeposu {
    void otoparkKaydet(Otopark otopark) throws VeriException;

    void otoparkYukle(Otopark otopark) throws VeriException;

    void kavsakKaydet(Kavsak kavsak) throws VeriException;

    void kavsakYukle(Kavsak kavsak) throws VeriException;
}
