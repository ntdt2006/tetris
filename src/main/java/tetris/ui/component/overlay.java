package tetris.ui.component;

import tetris.ui.theme.gfx;
import tetris.ui.theme.theme;
import java.awt.Graphics;
import javax.swing.JComponent;

//Lớp phủ tối phía sau hộp thoại
public class overlay extends JComponent {
    public overlay() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(800, 720));
    }

    @Override
    protected void paintComponent(Graphics g) {
        String n = getName() == null ? "" : getName();
        g.setColor(gfx.alpha(theme.nen_0, n.isEmpty() ? 0.72 : Integer.parseInt(n) / 100.0));
        g.fillRect(0, 0, getWidth(), getHeight());
    }
}
