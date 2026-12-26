package tetris.ui.component;

import tetris.ui.animation.effects;
import tetris.ui.theme.gfx;
import tetris.ui.theme.theme;
import java.awt.AlphaComposite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.swing.JComponent;
import javax.swing.Timer;

//M01: các khối trôi và sao lấp lánh.
public class decor extends JComponent {
    private static final Object[][] khoi = {
        {'I', 70, 80, 14.0, 0.10}, {'S', 650, 60, 9.0, -0.14}, {'T', 110, 420, 18.0, 0.12}, {'L', 660, 380, 11.0, -0.09},
        {'O', 40, 600, 7.0, 0.06}, {'Z', 700, 600, 16.0, -0.12}, {'J', 560, 190, 12.0, 0.08}};
    private static final int so_sao = 46;

    private final BufferedImage[] anh = new BufferedImage[khoi.length];
    private final double[][] sao = new double[so_sao][4];
    private final Timer nhip = new Timer(33, e -> repaint());
    private final long bat_dau = System.currentTimeMillis();

    public decor() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(800, 720));
        java.util.Random r = new java.util.Random(16);
        for (double[] s : sao) {
            s[0] = r.nextDouble() * 800;
            s[1] = r.nextDouble() * 720;
            s[2] = 0.8 + r.nextDouble() * 1.6;
            s[3] = r.nextDouble() * Math.PI * 2;
        }
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (!java.beans.Beans.isDesignTime()) {
            nhip.start();
        }
    }

    @Override
    public void removeNotify() {
        nhip.stop();
        super.removeNotify();
    }

    private BufferedImage anh(int i) {
        if (anh[i] == null) {
            anh[i] = new BufferedImage(130, 130, BufferedImage.TYPE_INT_ARGB);
            Graphics2D gi = anh[i].createGraphics();
            gfx.net(gi);
            int[][] o = gfx.hinh_khoi((Character) khoi[i][0]);
            int rong = 0, cao = 0;
            for (int[] c : o) {
                rong = Math.max(rong, c[0] + 1);
                cao = Math.max(cao, c[1] + 1);
            }
            gfx.ve_khoi(gi, (Character) khoi[i][0], 65 - rong * 15, 65 - cao * 15, 30);
            gi.dispose();
        }
        return anh[i];
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        gfx.net(g);
        boolean tinh = java.beans.Beans.isDesignTime() || effects.giam_chuyen_dong();
        double t = tinh ? 0 : (System.currentTimeMillis() - bat_dau) / 1000.0;
        int h = Math.max(1, getHeight());
        g.setColor(theme.nhan_sang);
        for (double[] s : sao) {
            double a = tinh ? 0.25 : 0.12 + 0.30 * (0.5 + 0.5 * Math.sin(t * s[2] + s[3]));
            double y = (s[1] + t * s[2] * 4) % h;
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) a));
            g.fill(new java.awt.geom.Ellipse2D.Double(s[0], y, s[2], s[2]));
        }
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.14f));
        for (int i = 0; i < khoi.length; i++) {
            double toc_do = (Double) khoi[i][3], quay = (Double) khoi[i][4];
            double x = (Integer) khoi[i][1] + 15 + Math.sin(t * 0.4 + i) * 12;
            double y = ((Integer) khoi[i][2] + 30 + t * toc_do) % (h + 160) - 80;
            Graphics2D gk = (Graphics2D) g.create();
            gk.translate(x, y);
            gk.rotate(t * quay);
            gk.drawImage(anh(i), -65, -65, null);
            gk.dispose();
        }
        g.dispose();
    }
}
