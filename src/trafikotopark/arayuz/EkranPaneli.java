package trafikotopark.arayuz;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;

/** Alt ekranların ortak iskeleti: üstte başlık ve Ana Menü butonu. */
abstract class EkranPaneli extends JPanel {
    protected final AnaPencere pencere;

    protected EkranPaneli(AnaPencere pencere, String baslik) {
        super(new BorderLayout(0, 14));
        this.pencere = pencere;
        setBackground(Tema.ZEMIN);
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel ust = new JPanel(new BorderLayout());
        ust.setOpaque(false);
        ust.add(Tema.etiket(baslik, Font.BOLD, 24, Tema.KOYU), BorderLayout.WEST);
        JButton menu = Tema.buton("Ana Menü", Tema.GRI);
        menu.addActionListener(e -> pencere.ekranGoster(AnaPencere.MENU));
        ust.add(menu, BorderLayout.EAST);
        add(ust, BorderLayout.NORTH);
    }

    /** Ekran her açıldığında verileri tazeler. */
    abstract void yenile();
}
