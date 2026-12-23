package trafikotopark.arayuz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import trafikotopark.hata.OtoparkException;
import trafikotopark.model.Arac;
import trafikotopark.model.AracTuru;
import trafikotopark.model.Otopark;
import trafikotopark.model.ParkKaydi;

/** Araç giriş ve çıkışının yapıldığı, park yerlerini gösteren ekran. */
class OtoparkPaneli extends EkranPaneli {
    private final Otopark otopark;
    private final JButton[] yerler;
    private final JTextField plaka = new JTextField(10);
    private final JComboBox<AracTuru> tur = new JComboBox<>(AracTuru.values());
    private final JCheckBox abone = new JCheckBox("Abone (%20 indirim)");
    private final JLabel durum = Tema.etiket(" ", Font.BOLD, 15, Tema.KOYU);
    private final JLabel doluluk = Tema.etiket("", Font.BOLD, 15, Tema.KOYU);

    OtoparkPaneli(AnaPencere pencere, Otopark otopark) {
        super(pencere, "Otopark Yönetimi");
        this.otopark = otopark;

        JPanel izgara = new JPanel(new GridLayout(0, 5, 10, 10));
        izgara.setOpaque(false);
        yerler = new JButton[otopark.getKapasite()];
        for (int i = 0; i < yerler.length; i++) {
            int yer = i;
            yerler[i] = Tema.buton("", Tema.YESIL);
            yerler[i].addActionListener(e -> yerSec(yer));
            izgara.add(yerler[i]);
        }
        add(izgara, BorderLayout.CENTER);

        plaka.setFont(Tema.yazi(Font.PLAIN, 16));
        tur.setFont(Tema.yazi(Font.PLAIN, 14));
        abone.setFont(Tema.yazi(Font.PLAIN, 14));
        abone.setOpaque(false);
        JButton giris = Tema.buton("Araç Girişi", Tema.YESIL);
        giris.addActionListener(e -> girisYap());
        JButton cikis = Tema.buton("Araç Çıkışı", Tema.KIRMIZI);
        cikis.addActionListener(e -> cikisYap());

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        form.setOpaque(false);
        form.add(Tema.etiket("Plaka:", Font.PLAIN, 14, Tema.KOYU));
        form.add(plaka);
        form.add(tur);
        form.add(giris);
        form.add(cikis);
        form.add(abone);

        JPanel bilgi = new JPanel(new BorderLayout());
        bilgi.setOpaque(false);
        bilgi.add(durum, BorderLayout.WEST);
        bilgi.add(doluluk, BorderLayout.EAST);

        JPanel alt = new JPanel(new GridLayout(2, 1, 0, 10));
        alt.setOpaque(false);
        alt.add(form);
        alt.add(bilgi);
        add(alt, BorderLayout.SOUTH);
        yenile();
    }

    private void girisYap() {
        try {
            AracTuru secilen = (AracTuru) tur.getSelectedItem();
            Arac arac = secilen.olustur(plaka.getText(), LocalDateTime.now());
            int yer = otopark.aracGirisi(arac);
            islemBitti(arac + " → " + (yer + 1) + " numaralı yere park etti.");
        } catch (OtoparkException e) {
            pencere.hataGoster(e.getMessage());
        }
    }

    private void cikisYap() {
        try {
            ParkKaydi kayit = otopark.aracCikisi(plaka.getText(), abone.isSelected());
            islemBitti(String.format("%s çıkış yaptı. Ücret: %.2f TL", kayit.getPlaka(), kayit.getUcret()));
        } catch (OtoparkException e) {
            pencere.hataGoster(e.getMessage());
        }
    }

    private void islemBitti(String mesaj) {
        durum.setText(mesaj);
        plaka.setText("");
        abone.setSelected(false);
        pencere.kaydet();
        yenile();
    }

    /** Dolu bir yere tıklanınca plakası forma yazılır. */
    private void yerSec(int yer) {
        Arac arac = otopark.getArac(yer);
        if (arac != null) {
            plaka.setText(arac.getPlaka());
        }
    }

    @Override
    void yenile() {
        for (int i = 0; i < yerler.length; i++) {
            Arac arac = otopark.getArac(i);
            String icerik = arac == null ? "BOŞ" : arac.getTur().getAd() + "<br>" + arac.getPlaka();
            yerler[i].setText("<html><center>" + (i + 1) + "<br>" + icerik + "</center></html>");
            yerler[i].setBackground(arac == null ? Tema.YESIL : new Color(0xB03A2E));
        }
        int dolu = otopark.getKapasite() - otopark.bosYerSayisi();
        doluluk.setText("Doluluk: " + dolu + " / " + otopark.getKapasite());
    }
}
