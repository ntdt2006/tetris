package tetris.ui.animation;

import tetris.ui.component.highlight;
import tetris.ui.theme.theme;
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

/**
 * Hiệu ứng chuyển động dùng chung.
 * Hàm làm mượt (cham_dan, nay, …) và hiệu ứng có sẵn: rung, truot, nay_ve, co_gian, nhay_mau, doi_mau, dem_so,
 * ve_bat_ra (hộp thoại bật ra), chon_dong (khung chọn trượt tới), mo_cheo (mờ dần khi đổi màn).
 */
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

    private static final Map<javax.swing.JLabel, Timer> dang_nhay = new HashMap<>();
    private static final Map<javax.swing.JLabel, java.awt.Color> mau_goc = new HashMap<>();

    public static void nhay_mau(javax.swing.JLabel l, java.awt.Color sang, int ms) {
        if (giam_chuyen_dong || l == null) {
            return;
        }
        Timer cu = dang_nhay.remove(l);
        if (cu != null) {
            cu.stop();
        }
        java.awt.Color goc = mau_goc.computeIfAbsent(l, k -> l.getForeground());
        long bat_dau = System.currentTimeMillis();
        Timer t = new Timer(16, null);
        t.addActionListener(e -> {
            double p = Math.min(1, (System.currentTimeMillis() - bat_dau) / (double) ms);
            double q = nhanh_dan(p);
            l.setForeground(new java.awt.Color(
                    (int) Math.round(noi_suy(sang.getRed(), goc.getRed(), q)),
                    (int) Math.round(noi_suy(sang.getGreen(), goc.getGreen(), q)),
                    (int) Math.round(noi_suy(sang.getBlue(), goc.getBlue(), q))));
            if (p >= 1) {
                t.stop();
                dang_nhay.remove(l);
                mau_goc.remove(l);
            }
        });
        dang_nhay.put(l, t);
        t.start();
    }

    private static final Map<javax.swing.JLabel, Timer> dang_dem = new HashMap<>();

    public static String dinh_dang(long v) {
        return String.format("%,d", v).replace(',', '.');
    }

    public static void dem_so(javax.swing.JLabel l, long dich, int ms) {
        Timer cu = dang_dem.remove(l);
        if (cu != null) {
            cu.stop();
        }
        if (giam_chuyen_dong || ms <= 0) {
            l.setText(dinh_dang(dich));
            return;
        }
        long bat_dau = System.currentTimeMillis();
        Timer t = new Timer(16, null);
        t.addActionListener(e -> {
            double p = Math.min(1, (System.currentTimeMillis() - bat_dau) / (double) ms);
            l.setText(dinh_dang(Math.round(dich * cham_dan(p))));
            if (p >= 1) {
                t.stop();
                dang_dem.remove(l);
            }
        });
        dang_dem.put(l, t);
        l.setText("0");
        t.start();
    }

    private static final Map<Component, Point> goc_nay = new HashMap<>();

    public static void nay_ve(Component c, int dx, int dy, int ms) {
        if (giam_chuyen_dong || c == null) {
            return;
        }
        Point goc = dang_truot.containsKey(c) ? goc_nay.getOrDefault(c, c.getLocation()) : c.getLocation();
        goc_nay.put(c, goc);
        c.setLocation(goc.x + dx, goc.y + dy);
        truot(c, goc.x, goc.y, ms);
    }

    private static final Map<Component, Timer> dang_gian = new HashMap<>();

    public static void co_gian(Component c, int w, int h, int ms) {
        Timer cu = dang_gian.remove(c);
        if (cu != null) {
            cu.stop();
        }
        if (giam_chuyen_dong || ms <= 0 || !c.isShowing()) {
            c.setSize(w, h);
            return;
        }
        java.awt.Dimension tu = c.getSize();
        long bat_dau = System.currentTimeMillis();
        Timer t = new Timer(16, null);
        t.addActionListener(e -> {
            double p = cham_dan(Math.min(1, (System.currentTimeMillis() - bat_dau) / (double) ms));
            c.setSize((int) Math.round(noi_suy(tu.width, w, p)), (int) Math.round(noi_suy(tu.height, h, p)));
            if (p >= 1) {
                t.stop();
                dang_gian.remove(c);
            }
        });
        dang_gian.put(c, t);
        t.start();
    }

    public static void ve_bat_ra(java.awt.Container man, Graphics g, Component nen, Component hop, double p) {
        if (nen != null && nen.isVisible()) {
            Graphics gn = g.create(nen.getX(), nen.getY(), nen.getWidth(), nen.getHeight());
            nen.paint(gn);
            gn.dispose();
        }
        double s = noi_suy(0.72, 1, nay(p));
        double cx = hop.getX() + hop.getWidth() / 2.0, cy = hop.getY() + hop.getHeight() / 2.0;
        Graphics2D gs = (Graphics2D) g.create();
        gs.translate(cx, cy + (1 - cham_dan(p)) * 40);
        gs.scale(s, s);
        gs.translate(-cx, -cy);
        for (int i = man.getComponentCount() - 1; i >= 0; i--) {
            Component c = man.getComponent(i);
            if (c == nen || !c.isVisible()) {
                continue;
            }
            Graphics gc = gs.create(c.getX(), c.getY(), c.getWidth(), c.getHeight());
            c.paint(gc);
            gc.dispose();
        }
        gs.dispose();
    }

    private static final Map<javax.swing.JLabel, Integer> x_goc = new HashMap<>();
    private static final Map<javax.swing.JLabel, Timer> dang_doi_mau = new HashMap<>();

    public static void doi_mau(javax.swing.JLabel l, java.awt.Color dich, int ms) {
        Timer cu = dang_doi_mau.remove(l);
        if (cu != null) {
            cu.stop();
        }
        if (giam_chuyen_dong || ms <= 0 || !l.isShowing()) {
            l.setForeground(dich);
            return;
        }
        java.awt.Color tu = l.getForeground();
        long bat_dau = System.currentTimeMillis();
        Timer t = new Timer(16, null);
        t.addActionListener(e -> {
            double p = cham_dan(Math.min(1, (System.currentTimeMillis() - bat_dau) / (double) ms));
            l.setForeground(new java.awt.Color(
                    (int) Math.round(noi_suy(tu.getRed(), dich.getRed(), p)),
                    (int) Math.round(noi_suy(tu.getGreen(), dich.getGreen(), p)),
                    (int) Math.round(noi_suy(tu.getBlue(), dich.getBlue(), p))));
            if (p >= 1) {
                t.stop();
                dang_doi_mau.remove(l);
            }
        });
        dang_doi_mau.put(l, t);
        t.start();
    }

    public static void chon_dong(Component khung, int kx, int ky, javax.swing.JLabel[] muc, javax.swing.JLabel[] phim,
            int i, int so) {
        boolean dong = khung.isShowing() && !giam_chuyen_dong;
        for (int k = 0; k < so; k++) {
            java.awt.Color c1 = k == i ? theme.chu_1 : theme.chu_2;
            if (dong) {
                doi_mau(muc[k], c1, 180);
            } else {
                muc[k].setForeground(c1);
            }
            if (phim != null) {
                java.awt.Color c2 = k == i ? theme.nhan_bang : theme.chu_3;
                if (dong) {
                    doi_mau(phim[k], c2, 180);
                } else {
                    phim[k].setForeground(c2);
                }
            }
            int x = x_goc.computeIfAbsent(muc[k], l -> l.getX()) + (k == i ? 8 : 0);
            truot(muc[k], x, muc[k].getY(), dong ? 160 : 0);
        }
        truot(khung, kx, ky, dong ? 130 : 0);
        if (dong && khung instanceof highlight) {
            Timer t = new Timer(110, e -> ((highlight) khung).cham());
            t.setRepeats(false);
            t.start();
        }
    }

    private BufferedImage man_cu;
    private int man_x, man_y;
    private long bat_dau;
    private String thong_bao;
    private long thong_bao_luc;
    private static final int thong_bao_ms = 1600;
    private final Timer dong_ho = new Timer(15, e -> {
        long bay_gio = System.currentTimeMillis();
        if (man_cu != null && bay_gio - bat_dau >= mo_cheo_ms) {
            man_cu = null;
        }
        if (thong_bao != null && bay_gio - thong_bao_luc >= thong_bao_ms) {
            thong_bao = null;
        }
        if (man_cu == null && thong_bao == null) {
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
        java.awt.Point p = javax.swing.SwingUtilities.convertPoint(man_hien_tai, 0, 0, this);
        man_x = p.x;
        man_y = p.y;
        bat_dau = System.currentTimeMillis();
        setVisible(true);
        dong_ho.restart();
    }

    public void thong_bao(String chu) {
        thong_bao = chu;
        thong_bao_luc = System.currentTimeMillis();
        setVisible(true);
        dong_ho.restart();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        if (man_cu != null) {
            double t = cham_hai_dau((System.currentTimeMillis() - bat_dau) / (double) mo_cheo_ms);
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) (1 - t)));
            g.drawImage(man_cu, man_x, man_y, null);
            g.setComposite(AlphaComposite.SrcOver);
        }
        if (thong_bao != null) {
            double t = (System.currentTimeMillis() - thong_bao_luc) / (double) thong_bao_ms;
            double hien = giam_chuyen_dong ? 1 : Math.min(1, Math.min(t / 0.12, (1 - t) / 0.2));
            tetris.ui.theme.gfx.net(g);
            java.awt.Font f = tetris.ui.theme.theme.vietnam(true, 13);
            g.setFont(f);
            int w = g.getFontMetrics().stringWidth(thong_bao) + 36, h = 34;
            double x = (getWidth() - w) / 2.0;
            double y = Math.max(0, (getHeight() - 720) / 2) + 24 - (giam_chuyen_dong ? 0 : (1 - hien) * 10);
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) Math.max(0, hien)));
            tetris.ui.theme.gfx.khung(g, x, y, w, h, 17, tetris.ui.theme.theme.nen_3, tetris.ui.theme.theme.nhan, 1);
            tetris.ui.theme.gfx.chu_giua(g, thong_bao, f, tetris.ui.theme.theme.chu_1, x + w / 2.0, y + h / 2.0);
        }
        g.dispose();
    }
}
