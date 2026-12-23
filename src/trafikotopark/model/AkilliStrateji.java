package trafikotopark.model;

/** Akıllı ışık: kuyruk uzadıkça yeşil süresini uzatır. */
public class AkilliStrateji implements IsikStratejisi {
    private static final int EN_AZ = 4;
    private static final int EN_COK = 25;

    @Override
    public int yesilSuresi(int bekleyenArac) {
        return Math.max(EN_AZ, Math.min(EN_COK, bekleyenArac + 2));
    }

    @Override
    public String getAd() {
        return "Akıllı";
    }
}
