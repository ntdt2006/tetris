package tetris.ui.component;

import tetris.ui.theme.gfx;
import java.awt.AlphaComposite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

//Khối nhỏ hiển thị trong ô Giữ / Tiếp theo và màn Hướng dẫn.
public class piece extends JComponent {
    private boolean mo, ky_hieu;

    public piece() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(64, 32));
    }

    public void dat_khoi(char k) {
        String n = getName() == null ? "" : getName();
        String co = n.contains("@") ? n.substring(n.indexOf('@')) : "";
        setName(k == 0 ? "" : k + co);
        repaint();
    }

    public void dat_mo(boolean mo) {
        this.mo = mo;
        repaint();
    }

    public void dat_ky_hieu(boolean ky_hieu) {
        this.ky_hieu = ky_hieu;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        String n = getName();
        if (n == null || n.isEmpty()) {
            return;
        }
        Graphics2D g = (Graphics2D) g0.create();
        gfx.net(g);
        if (mo) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
        }
        char k = n.charAt(0);
        if (n.contains("@")) {
            double o = Double.parseDouble(n.substring(n.indexOf('@') + 1));
            gfx.ve_khoi(g, k, 0, 0, o, ky_hieu);
        } else {
            int cot = 0, hang = 0;
            for (int[] c : gfx.hinh_khoi(k)) {
                cot = Math.max(cot, c[0] + 1);
                hang = Math.max(hang, c[1] + 1);
            }
            double o = getWidth() / 4.0;
            gfx.ve_khoi(g, k, (getWidth() - cot * o) / 2, (getHeight() - hang * o) / 2, o, ky_hieu);
        }
        g.dispose();
    }
}
