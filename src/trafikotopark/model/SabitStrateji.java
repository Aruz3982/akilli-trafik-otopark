package trafikotopark.model;

/** Klasik ışık: yoğunluğa bakmadan hep aynı süre. */
public class SabitStrateji implements IsikStratejisi {
    private static final int SURE = 10;

    @Override
    public int yesilSuresi(int bekleyenArac) {
        return SURE;
    }

    @Override
    public String getAd() {
        return "Sabit süre";
    }
}
