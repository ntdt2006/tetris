package tetris.ui.component;

import tetris.ui.animation.effects;
import tetris.ui.theme.gfx;
import tetris.ui.theme.theme;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

//M07 - Thanh âm lượng 0-100 ở màn Cài đặt (dat_muc, muc).
public class volume extends JComponent {
    public volume() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(167, 10));
    }

    private double muc_ve = -1, muc_cu;
    private long doi_luc;
    private final javax.swing.Timer chay = new javax.swing.Timer(15, e -> {
        if (System.currentTimeMillis() - doi_luc >= 150) {
            ((javax.swing.Timer) e.getSource()).stop();
        }
        repaint();
    });

    public void dat_muc(int muc) {
        muc_cu = muc_hien();
        setName(String.valueOf(Math.max(0, Math.min(100, muc))));
        doi_luc = System.currentTimeMillis();
        muc_ve = 0;
        if (isShowing() && !effects.giam_chuyen_dong()) {
            chay.restart();
        } else {
            muc_ve = -1;
        }
        repaint();
    }

    private double muc_hien() {
        if (muc_ve < 0) {
            return muc();
        }
        double p = effects.cham_dan((System.currentTimeMillis() - doi_luc) / 150.0);
        if (p >= 1) {
            muc_ve = -1;
            return muc();
        }
        return effects.noi_suy(muc_cu, muc(), p);
    }

    public int muc() {
        String n = getName();
        return n == null || n.isEmpty() ? 0 : Integer.parseInt(n);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        gfx.net(g);
        double v = muc_hien() / 10.0;
        for (int k = 0; k < 10; k++) {
            g.setColor(theme.vien_1);
            g.fill(gfx.bo(k * 17, 0, 14, getHeight(), 2));
            double phan = Math.max(0, Math.min(1, v - k));
            if (phan > 0) {
                g.setColor(theme.nhan);
                g.fill(gfx.bo(k * 17, 0, 14 * phan, getHeight(), 2));
            }
        }
        g.dispose();
    }
}
