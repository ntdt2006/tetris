package tetris.ui.component;

import tetris.ui.theme.gfx;
import tetris.ui.theme.theme;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

//Khung thẻ bo góc. Thuộc tính name là bán kính bo góc, hoặc "vang" cho viền vàng.
public class card extends JComponent {
    public card() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(229, 142));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        gfx.net(g);
        String n = getName() == null ? "" : getName();
        if (n.equals("vang")) {
            gfx.khung(g, 0, 0, getWidth(), getHeight(), 10, theme.nen_3, theme.vang, 1);
        } else {
            int bo = n.isEmpty() ? 10 : Integer.parseInt(n);
            gfx.khung(g, 0, 0, getWidth(), getHeight(), bo, theme.nen_1, theme.vien_1, 1);
        }
        g.dispose();
    }
}
