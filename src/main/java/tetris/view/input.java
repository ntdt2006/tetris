package tetris.view;

import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

public class input extends JComponent {
    public input() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(382, 52));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        gfx.net(g);
        gfx.khung(g, 0, 0, getWidth(), getHeight(), 8, theme.gieng, theme.nhan_sang, 2);
        g.dispose();
    }
}
