package tetris.view;

import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

public class volume extends JComponent {
    public volume() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(167, 10));
    }

    public void dat_muc(int muc) {
        setName(String.valueOf(Math.max(0, Math.min(100, muc))));
        repaint();
    }

    public int muc() {
        String n = getName();
        return n == null || n.isEmpty() ? 0 : Integer.parseInt(n);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        gfx.net(g);
        int v = muc();
        for (int k = 0; k < 10; k++) {
            g.setColor(k < v / 10 ? theme.nhan : theme.vien_1);
            g.fill(gfx.bo(k * 17, 0, 14, getHeight(), 2));
        }
        g.dispose();
    }
}
