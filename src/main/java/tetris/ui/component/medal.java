package tetris.ui.component;

import tetris.ui.theme.gfx;
import tetris.ui.theme.theme;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import javax.swing.JComponent;

//Huy chương tròn cho top 3 ở Bảng xếp hạng.
public class medal extends JComponent {
    public medal() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(28, 28));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        gfx.net(g);
        g.setColor(theme.mau_ten(getName() == null || getName().isEmpty() ? "vang" : getName()));
        g.fill(new Ellipse2D.Double(0, 0, getWidth(), getHeight()));
        g.dispose();
    }
}
