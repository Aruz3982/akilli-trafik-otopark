package trafikotopark.arayuz;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import trafikotopark.model.IsikRengi;
import trafikotopark.model.Kavsak;
import trafikotopark.model.Otopark;
import trafikotopark.model.Yon;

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
