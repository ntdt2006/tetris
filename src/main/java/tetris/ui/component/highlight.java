package tetris.ui.component;

import tetris.ui.animation.effects;
import tetris.ui.theme.gfx;
import tetris.ui.theme.theme;
import java.awt.AlphaComposite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import javax.swing.JComponent;
import javax.swing.Timer;

/**
 * Khung chọn phát sáng (mục đang chọn ở menu, hộp thoại, cài đặt).
 * loe(): lóe sáng khi bấm. cham(): chạm nhẹ khi khung trượt tới.
 */
public class highlight extends JComponent {
    public static final int le = 30;
    private static final int loe_ms = 260;

    private final Timer nhip = new Timer(33, e -> {
        luc_ve = System.currentTimeMillis();
        repaint();
    });
    private long luc_ve = System.currentTimeMillis();
    private long loe_luc = Long.MIN_VALUE / 2;
    private double loe_manh = 1;

    public highlight() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(420, 116));
    }

    public void loe() {
        loe_luc = luc_ve = System.currentTimeMillis();
        loe_manh = 1;
        repaint();
    }

    public void cham() {
        loe_luc = luc_ve = System.currentTimeMillis();
        loe_manh = 0.55;
        repaint();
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

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        gfx.net(g);
        boolean tinh = java.beans.Beans.isDesignTime() || effects.giam_chuyen_dong();
        long now = luc_ve;
        double tho = tinh ? 0.5 : 0.5 + 0.5 * Math.sin(now / 1600.0 * Math.PI * 2);
        double loe = Math.max(0, 1 - (now - loe_luc) / (double) loe_ms) * loe_manh;
        double day = tinh ? 0 : Math.max(0, 1 - (now - loe_luc) / 220.0) * 7;
        boolean dong = "dong".equals(getName());
        int l = dong ? 0 : le;
        double w = getWidth() - 2 * l, h = getHeight() - 2 * l;
        if (!dong) {
            Graphics2D gb = (Graphics2D) g.create();
            gb.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) Math.min(1, 0.6 + 0.4 * tho + loe)));
            gfx.bong(gb, gfx.bo(l, l, w, h, 8), gfx.alpha(theme.phat_sang, 0.36), 18, 0, 0, "chon");
            gb.dispose();
        }
        gfx.khung(g, l, l, w, h, 8, theme.nen_3, theme.nhan, 1);
        if (loe > 0) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) (0.35 * loe)));
            g.setColor(theme.nhan_sang);
            g.fill(gfx.bo(l, l, w, h, 8));
            g.setComposite(AlphaComposite.SrcOver);
        }
        double nhich = tinh ? 0 : Math.max(0, Math.sin(now / 700.0 * Math.PI)) * 4 + day;
        Path2D.Double tam_giac = new Path2D.Double();
        double cy = l + h / 2;
        tam_giac.moveTo(l + 19 + nhich, cy - 7);
        tam_giac.lineTo(l + 31 + nhich, cy);
        tam_giac.lineTo(l + 19 + nhich, cy + 7);
        tam_giac.closePath();
        g.setColor(theme.nhan_sang);
        g.fill(tam_giac);
        g.dispose();
    }
}