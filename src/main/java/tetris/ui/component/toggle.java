package tetris.ui.component;

import tetris.ui.animation.effects;
import tetris.ui.theme.gfx;
import tetris.ui.theme.theme;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import javax.swing.JComponent;

//M07 - Công tắc bật/tắt ở màn Cài đặt (dat_bat, bat).
public class toggle extends JComponent {
    public toggle() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(46, 24));
    }

    private double vi_tri = -1;
    private long doi_luc;
    private final javax.swing.Timer truot = new javax.swing.Timer(15, e -> {
        if (System.currentTimeMillis() - doi_luc >= 120) {
            ((javax.swing.Timer) e.getSource()).stop();
        }
        repaint();
    });

    public void dat_bat(boolean bat) {
        if (bat == bat()) {
            return;
        }
        vi_tri = bat ? 0 : 1;
        setName(bat ? "bat" : "tat");
        doi_luc = System.currentTimeMillis();
        if (isShowing() && !effects.giam_chuyen_dong()) {
            truot.restart();
        } else {
            vi_tri = -1;
        }
        repaint();
    }

    private double tien_do() {
        double dich = bat() ? 1 : 0;
        if (vi_tri < 0) {
            return dich;
        }
        double p = effects.cham_dan((System.currentTimeMillis() - doi_luc) / 120.0);
        if (p >= 1) {
            vi_tri = -1;
            return dich;
        }
        return effects.noi_suy(vi_tri, dich, p);
    }

    public boolean bat() {
        return !"tat".equals(getName());
    }

    private static Color tron(Color a, Color b, double t) {
        return new Color((int) effects.noi_suy(a.getRed(), b.getRed(), t),
                (int) effects.noi_suy(a.getGreen(), b.getGreen(), t), (int) effects.noi_suy(a.getBlue(), b.getBlue(), t));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        gfx.net(g);
        int w = getWidth(), h = getHeight();
        double p = tien_do();
        g.setColor(tron(theme.vien_2, theme.nhan, p));
        g.fill(gfx.bo(0, 0, w, h, h / 2.0));
        g.setColor(tron(theme.chu_2, Color.WHITE, p));
        g.fill(new Ellipse2D.Double(effects.noi_suy(3, w - h + 3, p), 3, h - 6, h - 6));
        g.dispose();
    }
}
