package tetris.view;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import javax.swing.JComponent;

public class toggle extends JComponent {
    public toggle() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(46, 24));
    }

    public void dat_bat(boolean bat) {
        setName(bat ? "bat" : "tat");
        repaint();
    }

    public boolean bat() {
        return !"tat".equals(getName());
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        gfx.net(g);
        int w = getWidth(), h = getHeight();
        boolean bat = bat();
        g.setColor(bat ? theme.nhan : theme.vien_2);
        g.fill(gfx.bo(0, 0, w, h, h / 2.0));
        g.setColor(bat ? Color.WHITE : theme.chu_2);
        g.fill(new Ellipse2D.Double(bat ? w - h + 3 : 3, 3, h - 6, h - 6));
        g.dispose();
    }
}
