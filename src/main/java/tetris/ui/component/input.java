package tetris.ui.component;

import tetris.ui.animation.effects;
import tetris.ui.theme.gfx;
import tetris.ui.theme.theme;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

//Ô nhập tên ở Game Over.
public class input extends JComponent {
    private long loe_luc = Long.MIN_VALUE / 2;
    private long luc_ve = System.currentTimeMillis();
    private boolean loi;
    private final javax.swing.Timer nhip = new javax.swing.Timer(16, e -> {
        luc_ve = System.currentTimeMillis();
        repaint();
        if (luc_ve - loe_luc > 650) {
            ((javax.swing.Timer) e.getSource()).stop();
        }
    });

    public input() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(382, 52));
    }

    public void loe() {
        bat(false);
    }

    public void bao_loi() {
        bat(true);
    }

    private void bat(boolean la_loi) {
        if (effects.giam_chuyen_dong()) {
            return;
        }
        loi = la_loi;
        loe_luc = luc_ve = System.currentTimeMillis();
        nhip.restart();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        gfx.net(g);
        double p = Math.max(0, 1 - (luc_ve - loe_luc) / (loi ? 620.0 : 260.0));
        java.awt.Color a = theme.nhan_sang, b = loi ? theme.nguy_hiem : theme.nhan_bang;
        java.awt.Color vien = new java.awt.Color((int) Math.round(effects.noi_suy(a.getRed(), b.getRed(), p)),
                (int) Math.round(effects.noi_suy(a.getGreen(), b.getGreen(), p)),
                (int) Math.round(effects.noi_suy(a.getBlue(), b.getBlue(), p)));
        gfx.khung(g, 0, 0, getWidth(), getHeight(), 8, theme.gieng, vien, 2 + p);
        g.dispose();
    }
}