package trafikotopark.arayuz;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import trafikotopark.hata.VeriException;
import trafikotopark.model.Kavsak;
import trafikotopark.model.Otopark;
import trafikotopark.veri.VeriDeposu;

/** Ana pencere: ekranlar arasında geçişi ve kaydetmeyi yönetir. */
public class AnaPencere extends JFrame {
    static final String MENU = "menu";
    static final String TRAFIK = "trafik";
    static final String OTOPARK = "otopark";
    static final String RAPOR = "rapor";

    private final Otopark otopark;
    private final Kavsak kavsak;
    private final VeriDeposu depo;
    private final CardLayout kartlar = new CardLayout();
    private final JPanel icerik = new JPanel(kartlar);
    private final Map<String, EkranPaneli> ekranlar = new LinkedHashMap<>();

    public AnaPencere(Otopark otopark, Kavsak kavsak, VeriDeposu depo) {
        super("Akıllı Trafik ve Otopark Yönetim Simülatörü");
        this.otopark = otopark;
        this.kavsak = kavsak;
        this.depo = depo;
        Tema.uygula(); // ekranlar oluşturulmadan önce

        ekranlar.put(TRAFIK, new TrafikPaneli(this, kavsak, otopark));
        ekranlar.put(OTOPARK, new OtoparkPaneli(this, otopark));
        ekranlar.put(RAPOR, new RaporPaneli(this, otopark, kavsak));

        icerik.add(new MenuPaneli(this), MENU);
        ekranlar.forEach((ad, panel) -> icerik.add(panel, ad));
        setContentPane(icerik);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cikisYap();
            }
        });
        setMinimumSize(new Dimension(900, 640));
        setSize(980, 700);
        setLocationRelativeTo(null);
    }

    void ekranGoster(String ad) {
        if (ekranlar.containsKey(ad)) {
            ekranlar.get(ad).yenile();
        }
        kartlar.show(icerik, ad);
    }

    /** Bütün verileri kaydeder; başarılıysa true döner. */
    boolean kaydet() {
        try {
            depo.otoparkKaydet(otopark);
            depo.kavsakKaydet(kavsak);
            return true;
        } catch (VeriException e) {
            hataGoster(e.getMessage());
            return false;
        }
    }

    void hataGoster(String mesaj) {
        JOptionPane.showMessageDialog(this, mesaj, "Hata", JOptionPane.ERROR_MESSAGE);
    }

    void cikisYap() {
        if (!kaydet()) {
            int cevap = JOptionPane.showConfirmDialog(this,
                    "Veriler kaydedilemedi. Yine de çıkılsın mı?", "Çıkış", JOptionPane.YES_NO_OPTION);
            if (cevap != JOptionPane.YES_OPTION) {
                return;
            }
        }
        System.exit(0);
    }
}
