package trafikotopark.arayuz;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/** Ekranların ortak renkleri, yazı tipleri ve buton görünümü. */
final class Tema {
    static final Color ZEMIN = new Color(0xF3F5F7);
    static final Color KOYU = new Color(0x1F2D3A);
    static final Color MAVI = new Color(0x1F6FB2);
    static final Color YESIL = new Color(0x2E8B57);
    static final Color KIRMIZI = new Color(0xC0392B);
    static final Color SARI = new Color(0xE0A100);
    static final Color GRI = new Color(0x6B7885);

    private Tema() {
    }

    /** Windows görünümünü ve Türkçe pencere butonlarını ayarlar. */
    static void uygula() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
            // Sistem görünümü yoksa Java'nın varsayılan görünümü kullanılır.
        }
        UIManager.put("OptionPane.okButtonText", "Tamam");
        UIManager.put("OptionPane.yesButtonText", "Evet");
        UIManager.put("OptionPane.noButtonText", "Hayır");
    }

    static Font yazi(int stil, int boyut) {
        return new Font("Segoe UI", stil, boyut);
    }

    static JButton buton(String metin, Color renk) {
        JButton buton = new JButton(metin);
        buton.setFont(yazi(Font.BOLD, 14));
        buton.setForeground(Color.WHITE);
        buton.setBackground(renk);
        buton.setContentAreaFilled(false);
        buton.setOpaque(true);
        buton.setFocusPainted(false);
        buton.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        buton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return buton;
    }

    static JLabel etiket(String metin, int stil, int boyut, Color renk) {
        JLabel etiket = new JLabel(metin);
        etiket.setFont(yazi(stil, boyut));
        etiket.setForeground(renk);
        etiket.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8)); // yazı kenarda kesilmesin
        return etiket;
    }
}
