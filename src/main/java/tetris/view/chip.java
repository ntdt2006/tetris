package tetris.view;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

public class chip extends JComponent {
    public chip() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(88, 26));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        gfx.net(g);
        Color c = theme.mau_ten(getName());
        gfx.khung(g, 0, 0, getWidth(), getHeight(), 4, gfx.alpha(c, 0.14), gfx.alpha(c, 0.55), 1);
        g.dispose();
    }
}
