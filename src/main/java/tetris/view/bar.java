package tetris.view;

import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

public class bar extends JComponent {
    public bar() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(174, 4));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        gfx.net(g);
        String n = getName() == null ? "" : getName();
        g.setColor(n.isEmpty() ? theme.vien_1 : theme.mau_ten(n));
        g.fill(gfx.bo(0, 0, getWidth(), getHeight(), getHeight() / 2.0));
        g.dispose();
    }
}
