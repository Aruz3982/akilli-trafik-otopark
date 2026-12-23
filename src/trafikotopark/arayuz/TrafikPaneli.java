package trafikotopark.arayuz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import trafikotopark.model.AkilliStrateji;
import trafikotopark.model.IsikStratejisi;
import trafikotopark.model.Kavsak;
import trafikotopark.model.Otopark;
import trafikotopark.model.SabitStrateji;

/** Kavşak simülasyonunu başlatan, durduran ve gösteren ekran. */
class TrafikPaneli extends EkranPaneli {
    private static final int ADIM_MS = 400; // ekranda 0,4 sn = simülasyonda 1 sn

    private final Kavsak kavsak;
    private final KavsakCizimi cizim;
    private final JButton baslat = Tema.buton("Başlat", Tema.YESIL);
    private final JLabel bilgi = Tema.etiket("", Font.BOLD, 15, Tema.KOYU);
    private final Timer zamanlayici;

    TrafikPaneli(AnaPencere pencere, Kavsak kavsak, Otopark otopark) {
        super(pencere, "Trafik Simülasyonu");
        this.kavsak = kavsak;
        cizim = new KavsakCizimi(kavsak, otopark);
        add(cizim, BorderLayout.CENTER);

        zamanlayici = new Timer(ADIM_MS, e -> {
            kavsak.ilerle();
            yenile();
        });
        baslat.addActionListener(e -> baslatDurdur());

        JButton sifirla = Tema.buton("Sıfırla", Tema.KIRMIZI);
        sifirla.addActionListener(e -> {
            kavsak.sifirla();
            pencere.kaydet();
            yenile();
        });

        JComboBox<String> mod = new JComboBox<>();
        IsikStratejisi[] stratejiler = {new AkilliStrateji(), new SabitStrateji()};
        for (IsikStratejisi s : stratejiler) {
            mod.addItem(s.getAd());
        }
        mod.setFont(Tema.yazi(Font.PLAIN, 14));
        mod.addActionListener(e -> kavsak.setStrateji(stratejiler[mod.getSelectedIndex()]));

        JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        butonlar.setOpaque(false);
        butonlar.add(baslat);
        butonlar.add(sifirla);
        butonlar.add(Tema.etiket("Işık modu:", Font.PLAIN, 14, Tema.KOYU));
        butonlar.add(mod);

        JPanel alt = new JPanel(new BorderLayout());
        alt.setOpaque(false);
        alt.add(butonlar, BorderLayout.WEST);
        alt.add(bilgi, BorderLayout.EAST);
        add(alt, BorderLayout.SOUTH);
        yenile();
    }

    private void baslatDurdur() {
        if (zamanlayici.isRunning()) {
            zamanlayici.stop();
            pencere.kaydet();
        } else {
            zamanlayici.start();
        }
        baslat.setText(zamanlayici.isRunning() ? "Durdur" : "Başlat");
        baslat.setBackground(zamanlayici.isRunning() ? Tema.SARI : Tema.YESIL);
    }

    @Override
    void yenile() {
        bilgi.setText(String.format("Geçen araç: %d   |   Ort. bekleme: %.1f sn",
                kavsak.getGecenArac(), kavsak.ortalamaBekleme()));
        cizim.repaint();
    }
}
