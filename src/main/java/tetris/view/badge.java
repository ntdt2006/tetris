package tetris.view;

import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

public class badge extends JComponent {
    public badge() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(153, 24));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        gfx.net(g);
        g.setColor(theme.mau_ten(getName() == null || getName().isEmpty() ? "thanh_cong" : getName()));
        g.fill(gfx.bo(0, 0, getWidth(), getHeight(), 4));
        g.dispose();
    }
}
