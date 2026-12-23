package trafikotopark.model;

/** Kavşağa araç gelen yönler. */
public enum Yon {
    KUZEY("Kuzey", 0.35),
    GUNEY("Güney", 0.35),
    DOGU("Doğu", 0.15),
    BATI("Batı", 0.15);

    private final String ad;
    private final double gelisOlasiligi;

    Yon(String ad, double gelisOlasiligi) {
        this.ad = ad;
        this.gelisOlasiligi = gelisOlasiligi;
    }

    public String getAd() {
        return ad;
    }

    /** Bir saniye içinde bu yönden araç gelme olasılığı. */
    public double getGelisOlasiligi() {
        return gelisOlasiligi;
    }

    public boolean kuzeyGuneyMi() {
        return this == KUZEY || this == GUNEY;
    }
}
