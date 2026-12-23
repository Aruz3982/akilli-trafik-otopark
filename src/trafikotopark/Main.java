package trafikotopark;

import java.nio.file.Path;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import trafikotopark.arayuz.AnaPencere;
import trafikotopark.hata.VeriException;
import trafikotopark.model.Kavsak;
import trafikotopark.model.Otopark;
import trafikotopark.veri.DosyaDeposu;
import trafikotopark.veri.VeriDeposu;

/** Programın başlangıç noktası: kayıtlı veriyi yükler ve pencereyi açar. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::baslat);
    }

    private static void baslat() {
        try {
            Otopark otopark = new Otopark();
            Kavsak kavsak = new Kavsak();
            VeriDeposu depo = new DosyaDeposu(Path.of("veri"));
            depo.otoparkYukle(otopark);
            depo.kavsakYukle(kavsak);
            new AnaPencere(otopark, kavsak, depo).setVisible(true);
        } catch (VeriException e) {
            // Bozuk dosyanın üzerine yazmamak için program açılmaz.
            JOptionPane.showMessageDialog(null, e.getMessage(), "Veri hatası", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}
