package trafikotopark.model;

/** Yeşil ışığın kaç saniye yanacağına karar veren kural. */
public interface IsikStratejisi {
    int yesilSuresi(int bekleyenArac);

    String getAd();
}
