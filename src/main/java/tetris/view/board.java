package tetris.view;

import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import javax.swing.JComponent;

public class board extends JComponent {
    public static final int cot = 10, hang = 20, o = 30, le = 40, gx = le + 4, gy = le + 4;

    private static final String[] mau = {
        "..........", "..........", "..........", "..........", "....TTT...", ".....T....",
        "..........", "..........", "..........", "..........", "..........", "..........",
        "..........", "..........", "J.........", "JJJ...ggg.", "ZZ.LL..gOO", "SZZLII.IOO",
        "SSOO.LLLJJ", "ISOOZZLTTJ"};

    private char[][] luoi = new char[hang][cot];
    private boolean hien_luoi = true, ky_hieu, nguy_hiem;
    private int dem_nguoc;
    private String chu, chu_phu, level;

    private static final Font font_dem = theme.chakra(true, false, 120, 0);
    private static final Font font_nhan = theme.chakra(false, false, 12, 2.4f);
    private static final Font font_chu = theme.chakra(true, true, 48, 1);
    private static final Font font_so = theme.chakra(false, false, 22, 0);
    private static final Font font_level = theme.chakra(true, false, 40, 2);

    public board() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(388, 688));
        dat_luoi(mau);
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
    }

    public void dat_hien_luoi(boolean b) {
        hien_luoi = b;
        repaint();
    }

    public void dat_ky_hieu(boolean b) {
        ky_hieu = b;
        repaint();
    }

    public void dat_nguy_hiem(boolean b) {
        nguy_hiem = b;
        repaint();
    }

    public void dat_dem_nguoc(int so) {
        dem_nguoc = so;
        repaint();
    }

    public void dat_chu(String chu, String chu_phu) {
        this.chu = chu;
        this.chu_phu = chu_phu;
        repaint();
    }

    public void dat_level(String level) {
        this.level = level;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        gfx.net(g);
        Shape khung = gfx.bo(le, le, 308, 608, 6);
        Composite cu = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, nguy_hiem ? 0.4f : 0.18f));
        gfx.bong(g, khung, nguy_hiem ? theme.canh_bao : theme.phat_sang, 32, 0, 0, "gieng");
        g.setComposite(cu);
        gfx.khung(g, le, le, 308, 608, 6, theme.gieng, nguy_hiem ? theme.canh_bao : theme.vien_2, 2);
        if (hien_luoi) {
            g.setColor(theme.luoi);
            for (int c = 1; c < cot; c++) {
                g.fill(new Rectangle2D.Double(gx + c * o, gy, 1, hang * o));
            }
            for (int r = 1; r < hang; r++) {
                g.fill(new Rectangle2D.Double(gx, gy + r * o, cot * o, 1));
            }
        }
        for (int r = 0; r < hang; r++) {
            for (int c = 0; c < cot; c++) {
                if (luoi[r][c] != '.') {
                    gfx.ve_o(g, luoi[r][c], gx + c * o, gy + r * o, o, ky_hieu);
                }
            }
        }
        if (nguy_hiem) {
            g.setPaint(new GradientPaint(0, gy, gfx.alpha(theme.nguy_hiem, 0.22), 0, gy + 120, gfx.alpha(theme.nguy_hiem, 0)));
            g.fill(new Rectangle2D.Double(gx, gy, cot * o, 120));
            gfx.khung(g, 132, 8, 125, 26, 4, gfx.alpha(theme.canh_bao, 0.16), gfx.alpha(theme.canh_bao, 0.60), 1);
            gfx.chu_giua(g, "SẮP CHẠM ĐỈNH", theme.chakra(false, false, 12, 1), theme.canh_bao, 195, 21);
        }
        if (dem_nguoc > 0) {
            g.setColor(theme.nen_0);
            g.fill(new Rectangle2D.Double(gx, gy, cot * o, hang * o));
            Shape hinh = gfx.chu_giua(g, String.valueOf(dem_nguoc), font_dem, null, 194.5, 334);
            gfx.bong(g, hinh, gfx.alpha(theme.phat_sang, 0.6), 24, 0, 0, "so" + dem_nguoc);
            gfx.chu_giua(g, String.valueOf(dem_nguoc), font_dem, theme.chu_1, 194.5, 334);
            gfx.chu_giua(g, "SẴN SÀNG", font_nhan, theme.nhan_bang, 195.7, 407);
        }
        if (chu != null) {
            AffineTransform tf = g.getTransform();
            g.translate(194.5, 450);
            Shape hinh = gfx.chu_giua(g, chu, font_chu, null, 0, 0);
            gfx.bong(g, hinh, gfx.alpha(theme.phat_sang, 0.8), 20, 0, 0, "chu" + chu);
            gfx.chu_giua(g, chu, font_chu, theme.chu_1, 0, 0);
            if (chu_phu != null) {
                gfx.chu_giua(g, chu_phu, font_so, theme.nhan_bang, 0, 38);
            }
            g.setTransform(tf);
        }
        if (level != null) {
            gfx.chu_giua(g, level, font_level, theme.nhan_bang, 194, 250);
        }
        g.dispose();
    }
}
