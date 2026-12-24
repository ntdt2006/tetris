package tetris.view;

import java.awt.AlphaComposite;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.Timer;

public class effects extends JComponent {
    public static final int mo_cheo_ms = 150;

    public static double tuyen_tinh(double t) {
        return gioi_han(t);
    }

    public static double cham_dan(double t) {
        t = gioi_han(t);
        return 1 - Math.pow(1 - t, 3);
    }

    public static double nhanh_dan(double t) {
        t = gioi_han(t);
        return t * t * t;
    }

    public static double cham_hai_dau(double t) {
        t = gioi_han(t);
        return t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;
    }

    public static double nay(double t) {
        t = gioi_han(t);
        double c1 = 1.70158, c3 = c1 + 1;
        return 1 + c3 * Math.pow(t - 1, 3) + c1 * Math.pow(t - 1, 2);
    }

    public static double noi_suy(double tu, double den, double t) {
        return tu + (den - tu) * t;
    }

    private static double gioi_han(double t) {
        return Math.max(0, Math.min(1, t));
    }

    private static boolean giam_chuyen_dong;
    private static final Map<Component, Timer> dang_rung = new HashMap<>();
    private static final Map<Component, Point> vi_tri_goc = new HashMap<>();

    public static void dat_giam_chuyen_dong(boolean b) {
        giam_chuyen_dong = b;
    }

    public static boolean giam_chuyen_dong() {
        return giam_chuyen_dong;
    }

    public static void rung(Component c, double px, int ms) {
        if (giam_chuyen_dong || c == null) {
            return;
        }
        Timer cu = dang_rung.remove(c);
        if (cu != null) {
            cu.stop();
        }
        Point goc = vi_tri_goc.computeIfAbsent(c, k -> c.getLocation());
        long bat_dau = System.currentTimeMillis();
        Timer t = new Timer(15, null);
        t.addActionListener(e -> {
            double p = (System.currentTimeMillis() - bat_dau) / (double) ms;
            if (p >= 1) {
                t.stop();
                dang_rung.remove(c);
                vi_tri_goc.remove(c);
                c.setLocation(goc);
                return;
            }
            double bien_do = px * (1 - cham_dan(p));
            c.setLocation(goc.x + (int) Math.round((Math.random() * 2 - 1) * bien_do),
                    goc.y + (int) Math.round((Math.random() * 2 - 1) * bien_do));
        });
        dang_rung.put(c, t);
        t.start();
    }

    private static final Map<Component, Timer> dang_truot = new HashMap<>();

    public static void truot(Component c, int x, int y, int ms) {
        Timer cu = dang_truot.remove(c);
        if (cu != null) {
            cu.stop();
        }
        if (ms <= 0 || giam_chuyen_dong) {
            c.setLocation(x, y);
            return;
        }
        Point tu = c.getLocation();
        long bat_dau = System.currentTimeMillis();
        Timer t = new Timer(15, null);
        t.addActionListener(e -> {
            double p = cham_dan((System.currentTimeMillis() - bat_dau) / (double) ms);
            c.setLocation((int) Math.round(noi_suy(tu.x, x, p)), (int) Math.round(noi_suy(tu.y, y, p)));
            if (p >= 1) {
                t.stop();
                dang_truot.remove(c);
            }
        });
        dang_truot.put(c, t);
        t.start();
    }

    private BufferedImage man_cu;
    private long bat_dau;
    private final Timer dong_ho = new Timer(15, e -> {
        if (System.currentTimeMillis() - bat_dau >= mo_cheo_ms) {
            man_cu = null;
            ((Timer) e.getSource()).stop();
            setVisible(false);
        }
        repaint();
    });

    public effects() {
        setOpaque(false);
    }

    public void mo_cheo(JComponent man_hien_tai) {
        if (man_hien_tai == null || man_hien_tai.getWidth() <= 0) {
            return;
        }
        man_cu = new BufferedImage(man_hien_tai.getWidth(), man_hien_tai.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = man_cu.createGraphics();
        man_hien_tai.paint(g);
        g.dispose();
        bat_dau = System.currentTimeMillis();
        setVisible(true);
        dong_ho.restart();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        if (man_cu == null) {
            return;
        }
        double t = cham_hai_dau((System.currentTimeMillis() - bat_dau) / (double) mo_cheo_ms);
        Graphics2D g = (Graphics2D) g0.create();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) (1 - t)));
        g.drawImage(man_cu, 0, 0, null);
        g.dispose();
    }
}
