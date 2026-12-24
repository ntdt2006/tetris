package tetris.view;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import javax.swing.JComponent;

public class highlight extends JComponent {
    public static final int le = 30;

    public highlight() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(420, 116));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        gfx.net(g);
        boolean dong = "dong".equals(getName());
        int l = dong ? 0 : le;
        double w = getWidth() - 2 * l, h = getHeight() - 2 * l;
        if (!dong) {
            gfx.bong(g, gfx.bo(l, l, w, h, 8), gfx.alpha(theme.phat_sang, 0.28), 18, 0, 0, "chon");
        }
        gfx.khung(g, l, l, w, h, 8, theme.nen_3, theme.nhan, 1);
        Path2D.Double tam_giac = new Path2D.Double();
        double cy = l + h / 2;
        tam_giac.moveTo(l + 19, cy - 7);
        tam_giac.lineTo(l + 31, cy);
        tam_giac.lineTo(l + 19, cy + 7);
        tam_giac.closePath();
        g.setColor(theme.nhan_sang);
        g.fill(tam_giac);
        g.dispose();
    }
}
