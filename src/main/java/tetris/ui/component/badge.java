package tetris.ui.component;

import tetris.ui.theme.gfx;
import tetris.ui.theme.theme;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

//Nền nhãn bo góc (ví dụ "KỶ LỤC MỚI").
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
