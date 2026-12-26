package tetris.ui.component;

import tetris.ui.animation.effects;
import tetris.ui.theme.gfx;
import tetris.ui.theme.theme;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.Timer;

/**
 * M02: vẽ lưới, khối, bóng khối và các hiệu ứng của ván
 * (đếm ngược, nháy hàng khi xóa, chữ SINGLE…TETRIS, lên level, thua, rung).
 * Chỉ vẽ, không giữ luật. dat_luoi(chuỗi 20 hàng): đặt nội dung; mỗi ký tự là loại khối, '.' là trống, 'g' là bóng khối.
 */
public class board extends JComponent {
    public static final int cot = 10, hang = 20, o = 30, le = 40, gx = le + 4, gy = le + 4;
    public static final int nhay_ms = 340, chu_ms = 700, level_ms = 1500, thua_ms_moi_hang = 40;

    private static final String[] mau = {
        "..........", "..........", "..........", "..........", "....TTT...", ".....T....",
        "..........", "..........", "..........", "..........", "..........", "..........",
        "..........", "..........", "J.........", "JJJ...ggg.", "ZZ.LL..gOO", "SZZLII.IOO",
        "SSOO.LLLJJ", "ISOOZZLTTJ"};

    private final char[][] luoi = new char[hang][cot];
    private boolean hien_luoi = true, ky_hieu, nguy_hiem, giam_chuyen_dong;

    private int so_dem;
    private long dem_bat_dau;
    private Timer dem_dong_ho;

    private String chu_dung, chu_phu_dung, level_dung;

    private static class chu_bay {
        final String chu, phu;
        final long bat_dau = System.currentTimeMillis();

        chu_bay(String chu, String phu) {
            this.chu = chu;
            this.phu = phu;
        }
    }

    private final List<chu_bay> chu_bay = new ArrayList<>();
    private int level_moi;
    private long level_bat_dau = -1;

    private int[] hang_nhay = new int[0];
    private long nhay_bat_dau = -1;
    private Runnable nhay_xong;

    private long thua_bat_dau = -1;
    private Runnable thua_xong;

    private int[][] o_sang = new int[0][];
    private long sang_bat_dau = -1;

    private int[] vet_cot = new int[0];
    private int vet_tu, vet_den;
    private long vet_bat_dau = -1;

    private final long goc_thoi_gian = System.currentTimeMillis();
    private final Timer khung_hinh = new Timer(16, e -> moi_khung());

    private static final Font font_dem = theme.chakra(true, false, 120, 0);
    private static final Font font_nhan = theme.chakra(false, false, 12, 2.4f);
    private static final Font font_chu = theme.chakra(true, true, 48, 1);
    private static final Font font_so = theme.chakra(false, false, 22, 0);
    private static final Font font_level = theme.chakra(true, false, 40, 2);
    private static final Font font_canh_bao = theme.chakra(false, false, 12, 1);

    public board() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(388, 688));
        dat_luoi(java.beans.Beans.isDesignTime() ? mau : new String[0]);
    }

    public void dat_luoi(String[] cac_hang) {
        for (int r = 0; r < hang; r++) {
            for (int c = 0; c < cot; c++) {
                luoi[r][c] = r < cac_hang.length && c < cac_hang[r].length() ? cac_hang[r].charAt(c) : '.';
            }
        }
        repaint();
    }

    public void dat_o(int r, int c, char k) {
        luoi[r][c] = k;
        repaint();
    }

    public void xoa_het() {
        dat_luoi(new String[0]);
        dung_tat_ca();
    }

    public void dat_hien_luoi(boolean b) {
        hien_luoi = b;
        repaint();
    }

    public void dat_ky_hieu(boolean b) {
        ky_hieu = b;
        repaint();
    }

    public void dat_giam_chuyen_dong(boolean b) {
        giam_chuyen_dong = b;
        effects.dat_giam_chuyen_dong(b);
        repaint();
    }

    public void dat_nguy_hiem(boolean b) {
        nguy_hiem = b;
        chay();
        repaint();
    }

    public void dat_dem_nguoc(int so) {
        so_dem = so;
        dem_bat_dau = System.currentTimeMillis();
        chay();
        repaint();
    }

    public void dat_chu(String chu, String chu_phu) {
        chu_dung = chu;
        chu_phu_dung = chu_phu;
        repaint();
    }

    public void dat_level(String level) {
        level_dung = level;
        repaint();
    }

    public void dem_nguoc(Runnable xong) {
        if (dem_dong_ho != null) {
            dem_dong_ho.stop();
        }
        final int[] so = {3};
        dat_dem_nguoc(3);
        dem_dong_ho = new Timer(1000, e -> {
            so[0]--;
            dat_dem_nguoc(so[0]);
            if (so[0] <= 0) {
                ((Timer) e.getSource()).stop();
                if (xong != null) {
                    xong.run();
                }
            }
        });
        dem_dong_ho.start();
    }

    public void them_chu(String chu, String chu_phu) {
        chu_bay.add(new chu_bay(chu, chu_phu));
        chay();
    }

    public void len_level(int level) {
        level_moi = level;
        level_bat_dau = System.currentTimeMillis();
        chay();
    }

    public void nhay_hang(int[] cac_hang, Runnable xong) {
        hang_nhay = cac_hang.clone();
        nhay_xong = xong;
        nhay_bat_dau = System.currentTimeMillis();
        chay();
    }

    public void khi_thua(Runnable xong) {
        thua_xong = xong;
        thua_bat_dau = System.currentTimeMillis();
        chay();
    }

    public void sang_o(int[][] cac_o) {
        o_sang = cac_o.clone();
        sang_bat_dau = System.currentTimeMillis();
        chay();
    }

    public void vet_roi(int[] cac_cot, int tu_hang, int den_hang) {
        vet_cot = cac_cot.clone();
        vet_tu = tu_hang;
        vet_den = den_hang;
        vet_bat_dau = System.currentTimeMillis();
        chay();
    }

    public void rung(double px, int ms) {
        effects.rung(this, px, ms);
    }

    public void tha_thang() {
        rung(2, 80);
    }

    public void tetris() {
        rung(4, 150);
    }

    public boolean dang_chay_hieu_ung() {
        return nhay_bat_dau >= 0 || thua_bat_dau >= 0;
    }

    private void dung_tat_ca() {
        if (dem_dong_ho != null) {
            dem_dong_ho.stop();
        }
        so_dem = 0;
        chu_bay.clear();
        level_bat_dau = -1;
        nhay_bat_dau = -1;
        thua_bat_dau = -1;
        sang_bat_dau = -1;
        vet_bat_dau = -1;
        hang_nhay = new int[0];
        chu_dung = null;
        level_dung = null;
        repaint();
    }

    private void chay() {
        if (!khung_hinh.isRunning()) {
            khung_hinh.start();
        }
    }

    private long da_qua(long bat_dau) {
        return System.currentTimeMillis() - bat_dau;
    }

    private double toc_do() {
        return giam_chuyen_dong ? 3 : 1;
    }

    private void moi_khung() {
        long bay_gio = System.currentTimeMillis();
        chu_bay.removeIf(c -> (bay_gio - c.bat_dau) * toc_do() >= chu_ms);
        if (level_bat_dau >= 0 && da_qua(level_bat_dau) * toc_do() >= level_ms) {
            level_bat_dau = -1;
        }
        if (sang_bat_dau >= 0 && da_qua(sang_bat_dau) * toc_do() >= 90) {
            sang_bat_dau = -1;
        }
        if (vet_bat_dau >= 0 && da_qua(vet_bat_dau) >= (giam_chuyen_dong ? 40 : 120)) {
            vet_bat_dau = -1;
        }
        if (nhay_bat_dau >= 0 && da_qua(nhay_bat_dau) >= nhay_ms) {
            nhay_bat_dau = -1;
            hang_nhay = new int[0];
            Runnable xong = nhay_xong;
            nhay_xong = null;
            if (xong != null) {
                xong.run();
            }
        }
        if (thua_bat_dau >= 0 && da_qua(thua_bat_dau) >= (long) thua_ms_moi_hang * hang && thua_xong != null) {
            Runnable xong = thua_xong;
            thua_xong = null;
            xong.run();
        }
        boolean con = !chu_bay.isEmpty() || level_bat_dau >= 0 || sang_bat_dau >= 0 || vet_bat_dau >= 0
                || nhay_bat_dau >= 0 || (thua_bat_dau >= 0 && thua_xong != null) || nguy_hiem
                || (so_dem > 0 && da_qua(dem_bat_dau) < 200);
        if (!con) {
            khung_hinh.stop();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        gfx.net(g);
        boolean thua = thua_bat_dau >= 0;
        boolean nguy = nguy_hiem && !thua;
        ve_khung(g, nguy);
        Shape cat = g.getClip();
        g.clip(new Rectangle2D.Double(gx, gy, cot * o, hang * o));
        ve_o(g, thua);
        ve_sang_va_vet(g);
        g.setClip(cat);
        if (nguy) {
            ve_nguy_hiem(g);
        }
        if (so_dem > 0) {
            ve_dem_nguoc(g);
        }
        ve_chu(g);
        ve_level(g);
        g.dispose();
    }

    private void ve_khung(Graphics2D g, boolean nguy) {
        Shape khung = gfx.bo(le, le, 308, 608, 6);
        Composite cu = g.getComposite();
        double a = 0.18;
        if (nguy) {
            double nhip = giam_chuyen_dong ? 0.5 : 0.5 - 0.5 * Math.cos(da_qua(goc_thoi_gian) / 1200.0 * 2 * Math.PI);
            a = 0.20 + 0.25 * nhip;
        }
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) a));
        gfx.bong(g, khung, nguy ? theme.canh_bao : theme.phat_sang, 32, 0, 0, "gieng");
        g.setComposite(cu);
        gfx.khung(g, le, le, 308, 608, 6, theme.gieng, nguy ? theme.canh_bao : theme.vien_2, 2);
        if (hien_luoi) {
            g.setColor(theme.luoi);
            for (int c = 1; c < cot; c++) {
                g.fill(new Rectangle2D.Double(gx + c * o, gy, 1, hang * o));
            }
            for (int r = 1; r < hang; r++) {
                g.fill(new Rectangle2D.Double(gx, gy + r * o, cot * o, 1));
            }
        }
    }

    private boolean dang_nhay(int r) {
        for (int h : hang_nhay) {
            if (h == r) {
                return true;
            }
        }
        return false;
    }

    private void ve_o(Graphics2D g, boolean thua) {
        int hang_xam = thua ? (int) (da_qua(thua_bat_dau) / thua_ms_moi_hang) : 0;
        long t_nhay = nhay_bat_dau >= 0 ? da_qua(nhay_bat_dau) : 0;
        for (int r = 0; r < hang; r++) {
            boolean xam = hang - 1 - r < hang_xam;
            boolean nhay = nhay_bat_dau >= 0 && dang_nhay(r);
            for (int c = 0; c < cot; c++) {
                char k = luoi[r][c];
                if (k == '.') {
                    continue;
                }
                double px = gx + c * o, py = gy + r * o;
                if (nhay) {
                    if (t_nhay < 280) {
                        gfx.ve_o(g, (t_nhay % 140) < 80 ? 'f' : k, px, py, o, ky_hieu);
                    } else {
                        double p = effects.nhanh_dan((t_nhay - 280) / 60.0);
                        double rong = cot * o * (1 - p);
                        Shape c2 = g.getClip();
                        g.clip(new Rectangle2D.Double(gx + cot * o / 2.0 - rong / 2, py, rong, o));
                        gfx.ve_o(g, 'f', px, py, o, false);
                        g.setClip(c2);
                    }
                } else {
                    gfx.ve_o(g, xam && k != 'g' ? 'X' : k, px, py, o, ky_hieu && !xam);
                }
            }
        }
    }

    private void ve_sang_va_vet(Graphics2D g) {
        if (sang_bat_dau >= 0) {
            double a = 1 - effects.cham_dan(da_qua(sang_bat_dau) * toc_do() / 90.0);
            g.setColor(gfx.alpha(Color.WHITE, 0.45 * a));
            for (int[] c : o_sang) {
                g.fill(new Rectangle2D.Double(gx + c[1] * o, gy + c[0] * o, o, o));
            }
        }
        if (vet_bat_dau >= 0) {
            double a = 1 - da_qua(vet_bat_dau) / (giam_chuyen_dong ? 40.0 : 120.0);
            double y0 = gy + vet_tu * o, y1 = gy + (vet_den + 1) * o;
            for (int c : vet_cot) {
                g.setPaint(new GradientPaint(0, (float) y0, gfx.alpha(theme.nhan_bang, 0), 0, (float) y1,
                        gfx.alpha(theme.nhan_bang, 0.35 * Math.max(0, a))));
                g.fill(new Rectangle2D.Double(gx + c * o + 3, y0, o - 6, Math.max(0, y1 - y0)));
            }
        }
    }

    private void ve_nguy_hiem(Graphics2D g) {
        g.setPaint(new GradientPaint(0, gy, gfx.alpha(theme.nguy_hiem, 0.22), 0, gy + 120, gfx.alpha(theme.nguy_hiem, 0)));
        g.fill(new Rectangle2D.Double(gx, gy, cot * o, 120));
        gfx.khung(g, 132, 8, 125, 26, 4, gfx.alpha(theme.canh_bao, 0.16), gfx.alpha(theme.canh_bao, 0.60), 1);
        gfx.chu_giua(g, "SẮP CHẠM ĐỈNH", font_canh_bao, theme.canh_bao, 195, 21);
    }

    private void ve_dem_nguoc(Graphics2D g) {
        g.setColor(theme.nen_0);
        g.fill(new Rectangle2D.Double(gx, gy, cot * o, hang * o));
        String so = String.valueOf(so_dem);
        double p = effects.cham_dan(da_qua(dem_bat_dau) / 180.0);
        double ty_le = giam_chuyen_dong ? 1 : effects.noi_suy(1.4, 1, p);
        AffineTransform tf = g.getTransform();
        g.translate(194.5, 334);
        g.scale(ty_le, ty_le);
        Shape hinh = gfx.chu_giua(g, so, font_dem, null, 0, 0);
        gfx.bong(g, hinh, gfx.alpha(theme.phat_sang, 0.6), 24, 0, 0, "so" + so);
        gfx.chu_giua(g, so, font_dem, theme.chu_1, 0, 0);
        g.setTransform(tf);
        gfx.chu_giua(g, "SẴN SÀNG", font_nhan, theme.nhan_bang, 195.7, 407);
    }

    private void ve_mot_chu(Graphics2D g, String chu, String phu, double y, double a) {
        Composite cu = g.getComposite();
        AffineTransform tf = g.getTransform();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) Math.max(0, Math.min(1, a))));
        g.translate(194.5, y);
        Shape hinh = gfx.chu_giua(g, chu, font_chu, null, 0, 0);
        gfx.bong(g, hinh, gfx.alpha(theme.phat_sang, 0.8), 20, 0, 0, "chu" + chu);
        gfx.chu_giua(g, chu, font_chu, theme.chu_1, 0, 0);
        if (phu != null) {
            gfx.chu_giua(g, phu, font_so, theme.nhan_bang, 0, 38);
        }
        g.setTransform(tf);
        g.setComposite(cu);
    }

    private void ve_chu(Graphics2D g) {
        if (chu_dung != null) {
            ve_mot_chu(g, chu_dung, chu_phu_dung, 450, 1);
        }
        double y = 450;
        for (chu_bay c : chu_bay) {
            double p = Math.min(1, da_qua(c.bat_dau) * toc_do() / chu_ms);
            double a = p < 0.6 ? 1 : 1 - (p - 0.6) / 0.4;
            double dy = giam_chuyen_dong ? 0 : -24 * effects.cham_dan(p);
            ve_mot_chu(g, c.chu, c.phu, y + dy, a);
            y -= 84;
        }
    }

    private void ve_level(Graphics2D g) {
        String chu = null;
        double ty_le = 1, a = 1;
        if (level_bat_dau >= 0) {
            double t = da_qua(level_bat_dau) * toc_do();
            chu = "LEVEL " + level_moi;
            ty_le = giam_chuyen_dong ? 1 : (t < 200 ? effects.noi_suy(1.2, 1, effects.cham_dan(t / 200)) : 1);
            a = t > level_ms - 300 ? (level_ms - t) / 300 : 1;
        } else if (level_dung != null) {
            chu = level_dung;
        }
        if (chu == null) {
            return;
        }
        AffineTransform tf = g.getTransform();
        Composite cu = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) Math.max(0, Math.min(1, a))));
        g.translate(194, 250);
        g.scale(ty_le, ty_le);
        gfx.chu_giua(g, chu, font_level, theme.nhan_bang, 0, 0);
        g.setTransform(tf);
        g.setComposite(cu);
    }
}
