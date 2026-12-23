import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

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

// ===== Ekranlar =====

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

// ===== Çizim ve görünüm =====

/** Kavşağı, kuyrukları, ışıkları ve otopark tabelasını çizer. */
class KavsakCizimi extends JPanel {
    private static final int YOL = 110;
    private static final int CIZILEN_EN_COK = 5;

    private final Kavsak kavsak;
    private final Otopark otopark;

    KavsakCizimi(Kavsak kavsak, Otopark otopark) {
        this.kavsak = kavsak;
        this.otopark = otopark;
        setBackground(new Color(0xCFE3D0));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int mx = getWidth() / 2;
        int my = getHeight() / 2;

        yollariCiz(g2, mx, my);
        for (Yon yon : Yon.values()) {
            yonuCiz(g2, yon, mx, my);
        }
        g2.setColor(Color.WHITE);
        g2.setFont(Tema.yazi(Font.BOLD, 26));
        ortala(g2, kavsak.getKalanSure() + " sn", mx, my + 9);
        tabelaCiz(g2);
        g2.dispose();
    }

    private void yollariCiz(Graphics2D g2, int mx, int my) {
        g2.setColor(new Color(0x4A5560));
        g2.fillRect(mx - YOL / 2, 0, YOL, getHeight());
        g2.fillRect(0, my - YOL / 2, getWidth(), YOL);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1, new float[] {12, 10}, 0));
        g2.drawLine(mx, 0, mx, my - YOL / 2);
        g2.drawLine(mx, my + YOL / 2, mx, getHeight());
        g2.drawLine(0, my, mx - YOL / 2, my);
        g2.drawLine(mx + YOL / 2, my, getWidth(), my);
    }

    /** Bir yönün araçlarını, ışığını ve kuyruk yazısını çizer (sağdan akan trafik). */
    private void yonuCiz(Graphics2D g2, Yon yon, int mx, int my) {
        // (dx, dy): kavşaktan dışarı doğru yön. (sx, sy): gelen şeridin yana kayması.
        int dx = yon == Yon.DOGU ? 1 : yon == Yon.BATI ? -1 : 0;
        int dy = yon == Yon.GUNEY ? 1 : yon == Yon.KUZEY ? -1 : 0;
        int sx = dy;
        int sy = -dx;
        int serit = YOL / 4;

        int adet = kavsak.getKuyruk(yon);
        boolean dikey = yon.kuzeyGuneyMi();
        int en = dikey ? 22 : 34;
        int boy = dikey ? 34 : 22;
        for (int i = 0; i < Math.min(adet, CIZILEN_EN_COK); i++) {
            int uzaklik = YOL / 2 + 24 + i * 40;
            int x = mx + dx * uzaklik + sx * serit;
            int y = my + dy * uzaklik + sy * serit;
            g2.setColor(i % 2 == 0 ? new Color(0x5DADE2) : new Color(0xF5B041));
            g2.fillRoundRect(x - en / 2, y - boy / 2, en, boy, 9, 9);
        }

        int kose = YOL / 2 + 20;
        int ix = mx + dx * kose + sx * kose;
        int iy = my + dy * kose + sy * kose;
        g2.setColor(Tema.KOYU);
        g2.fillOval(ix - 15, iy - 15, 30, 30);
        g2.setColor(renk(kavsak.getIsik(yon)));
        g2.fillOval(ix - 11, iy - 11, 22, 22);

        g2.setColor(Tema.KOYU);
        g2.setFont(Tema.yazi(Font.BOLD, 15));
        int yaziX = dikey ? mx + sx * (YOL / 2 + 95) : mx + dx * (YOL / 2 + 130);
        int yaziY = dikey ? my + dy * (YOL / 2 + 65) : my + sy * (YOL / 2 + 22);
        ortala(g2, yon.getAd() + ": " + adet + " araç", yaziX, yaziY);
    }

    /** Sürücülere otoparktaki boş yeri gösteren yönlendirme tabelası. */
    private void tabelaCiz(Graphics2D g2) {
        int bos = otopark.bosYerSayisi();
        g2.setColor(Tema.MAVI);
        g2.fillRoundRect(18, 18, 170, 58, 12, 12);
        g2.setColor(Color.WHITE);
        g2.setFont(Tema.yazi(Font.BOLD, 34));
        g2.drawString("P", 34, 60);
        g2.setFont(Tema.yazi(Font.BOLD, 17));
        g2.drawString(bos > 0 ? bos + " boş yer" : "DOLU", 72, 53);
    }

    private static Color renk(IsikRengi isik) {
        return switch (isik) {
            case KIRMIZI -> new Color(0xE74C3C);
            case SARI -> new Color(0xF4D03F);
            case YESIL -> new Color(0x2ECC71);
        };
    }

    private static void ortala(Graphics2D g2, String metin, int x, int y) {
        g2.drawString(metin, x - g2.getFontMetrics().stringWidth(metin) / 2, y);
    }
}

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
