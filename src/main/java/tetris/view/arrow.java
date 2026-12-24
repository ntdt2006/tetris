package tetris.view;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import javax.swing.JComponent;

public class arrow extends JComponent {
    public arrow() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(5, 6));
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
        g.setColor(theme.chu_3);
        g.fill(p);
        g.dispose();
    }
}
