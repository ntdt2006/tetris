package tetris.ui.component;

import tetris.ui.theme.gfx;
import tetris.ui.theme.theme;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Rectangle2D;
import javax.swing.JComponent;

//Khung hộp thoại có bóng đổ và vạch màu ở đầu (dat_mau). Dùng cho 4 hộp thoại.
 
public class box extends JComponent {
    public static final int le = 100;

    public box() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(600, 487));
    }

    public void dat_mau(String mau) {
        setName(mau);
        repaint();
    }

    private Color mau_vach() {
        String n = getName() == null ? "" : getName();
        switch (n) {
            case "canh_bao": return theme.canh_bao;
            case "nguy_hiem": return theme.nguy_hiem;
            case "thanh_cong": return theme.thanh_cong;
            default: return theme.nhan;
        }
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        gfx.net(g);
        double w = getWidth() - 2 * le, h = getHeight() - 2 * le;
        Shape hop = gfx.bo(le, le, w, h, 10);
        gfx.bong(g, hop, gfx.alpha(Color.BLACK, 0.5), 60, 0, 20, "hop");
        gfx.khung(g, le, le, w, h, 10, theme.nen_1, theme.vien_2, 1);
        g.clip(hop);
        g.setColor(mau_vach());
        g.fill(new Rectangle2D.Double(le, le, w, 3));
        g.dispose();
    }
}
