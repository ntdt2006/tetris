package tetris.view;

import java.awt.AlphaComposite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.swing.JComponent;

public class decor extends JComponent {
    private static final Object[][] khoi = {
        {'I', 70, 80}, {'S', 650, 60}, {'T', 110, 420}, {'L', 660, 380}, {'O', 40, 600}, {'Z', 700, 600}, {'J', 560, 190}};

    private BufferedImage lop;

    public decor() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(800, 720));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        if (lop == null || lop.getWidth() != getWidth() || lop.getHeight() != getHeight()) {
            lop = new BufferedImage(Math.max(1, getWidth()), Math.max(1, getHeight()), BufferedImage.TYPE_INT_ARGB);
            Graphics2D gi = lop.createGraphics();
            gfx.net(gi);
            for (Object[] k : khoi) {
                gfx.ve_khoi(gi, (Character) k[0], (Integer) k[1], (Integer) k[2], 30);
            }
            gi.dispose();
        }
        Graphics2D g = (Graphics2D) g0.create();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.14f));
        g.drawImage(lop, 0, 0, null);
        g.dispose();
    }
}
