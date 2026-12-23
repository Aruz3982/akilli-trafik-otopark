package trafikotopark.arayuz;

import java.awt.BorderLayout;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import trafikotopark.model.Kavsak;
import trafikotopark.model.Otopark;
import trafikotopark.model.ParkKaydi;

/** Geçmiş park kayıtlarını ve toplamları gösteren ekran. */
class RaporPaneli extends EkranPaneli {
    private static final DateTimeFormatter TARIH = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final Otopark otopark;
    private final Kavsak kavsak;
    private final JLabel ozet = Tema.etiket("", Font.BOLD, 15, Tema.KOYU);
    private final DefaultTableModel tablo =
            new DefaultTableModel(new String[] {"Plaka", "Tür", "Giriş", "Çıkış", "Ücret (TL)"}, 0) {
                @Override
                public boolean isCellEditable(int satir, int sutun) {
                    return false;
                }
            };

    RaporPaneli(AnaPencere pencere, Otopark otopark, Kavsak kavsak) {
        super(pencere, "Kayıtlar ve Rapor");
        this.otopark = otopark;
        this.kavsak = kavsak;

        JTable gorunum = new JTable(tablo);
        gorunum.setFont(Tema.yazi(Font.PLAIN, 14));
        gorunum.setRowHeight(28);
        gorunum.setFillsViewportHeight(true);
        gorunum.getTableHeader().setFont(Tema.yazi(Font.BOLD, 14));
        add(new JScrollPane(gorunum), BorderLayout.CENTER);
        add(ozet, BorderLayout.SOUTH);
        yenile();
    }

    @Override
    void yenile() {
        tablo.setRowCount(0);
        List<ParkKaydi> gecmis = otopark.getGecmis();
        for (int i = gecmis.size() - 1; i >= 0; i--) { // en yeni üstte
            ParkKaydi k = gecmis.get(i);
            tablo.addRow(new Object[] {k.getPlaka(), k.getTur(), k.getGiris().format(TARIH),
                    k.getCikis().format(TARIH), String.format("%.2f", k.getUcret())});
        }
        ozet.setText(String.format("Toplam çıkış: %d   |   Toplam gelir: %.2f TL   |   Kavşaktan geçen araç: %d",
                gecmis.size(), otopark.toplamGelir(), kavsak.getGecenArac()));
    }
}
