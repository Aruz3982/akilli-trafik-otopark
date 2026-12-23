package trafikotopark.arayuz;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JPanel;

/** Açılış ekranı: diğer ekranlara giden butonlar. */
class MenuPaneli extends JPanel {
    MenuPaneli(AnaPencere pencere) {
        super(new GridBagLayout());
        setBackground(Tema.ZEMIN);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(4, 0, 4, 0);
        add(Tema.etiket("Akıllı Trafik ve Otopark", Font.BOLD, 34, Tema.KOYU), c);
        c.insets = new Insets(0, 0, 28, 0);
        add(Tema.etiket("Yönetim Simülatörü", Font.PLAIN, 20, Tema.GRI), c);

        c.insets = new Insets(7, 0, 7, 0);
        add(menuButonu("Trafik Simülasyonu", Tema.MAVI, () -> pencere.ekranGoster(AnaPencere.TRAFIK)), c);
        add(menuButonu("Otopark Yönetimi", Tema.MAVI, () -> pencere.ekranGoster(AnaPencere.OTOPARK)), c);
        add(menuButonu("Kayıtlar ve Rapor", Tema.MAVI, () -> pencere.ekranGoster(AnaPencere.RAPOR)), c);
        add(menuButonu("Kaydet ve Çık", Tema.GRI, pencere::cikisYap), c);
    }

    private static JButton menuButonu(String metin, Color renk, Runnable islem) {
        JButton buton = Tema.buton(metin, renk);
        buton.setFont(Tema.yazi(Font.BOLD, 17));
        buton.setPreferredSize(new Dimension(320, 54));
        buton.addActionListener(e -> islem.run());
        return buton;
    }
}
