package tetris.ui.component;

import tetris.ui.animation.effects;
import tetris.ui.theme.gfx;
import tetris.ui.theme.theme;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import javax.swing.JComponent;

//Mũi tên ‹ › ở màn Cài đặt. Hướng đặt qua thuộc tính name trong form.
public class arrow extends JComponent {
    private long nhan_luc = Long.MIN_VALUE / 2;
    private final javax.swing.Timer nhip = new javax.swing.Timer(16, e -> {
        repaint();
        if (System.currentTimeMillis() - nhan_luc > 300) {
            ((javax.swing.Timer) e.getSource()).stop();
        }
    });

    public arrow() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(5, 6));
    }

    public void nhan() {
        if (effects.giam_chuyen_dong()) {
            return;
        }
        nhan_luc = System.currentTimeMillis();
        nhip.restart();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        gfx.net(g);
        int w = getWidth(), h = getHeight();
        Path2D.Double p = new Path2D.Double();
        if ("trai".equals(getName())) {
            p.moveTo(0, h / 2.0);
            p.lineTo(w, 0);
            p.lineTo(w, h);
        } else {
            p.moveTo(w, h / 2.0);
            p.lineTo(0, 0);
            p.lineTo(0, h);
        }
        p.closePath();
        double sang = Math.max(0, 1 - (System.currentTimeMillis() - nhan_luc) / 280.0);
        java.awt.Color a = theme.chu_3, b = theme.nhan_bang;
        g.setColor(new java.awt.Color((int) Math.round(effects.noi_suy(a.getRed(), b.getRed(), sang)),
                (int) Math.round(effects.noi_suy(a.getGreen(), b.getGreen(), sang)),
                (int) Math.round(effects.noi_suy(a.getBlue(), b.getBlue(), sang))));
        g.fill(p);
        g.dispose();
    }
}
