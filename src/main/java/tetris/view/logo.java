package tetris.view;

import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

public class logo extends JComponent {
    private static final String[][] chu = {
        {"###", ".#.", ".#.", ".#.", ".#."},
        {"###", "#..", "##.", "#..", "###"},
        {"###", ".#.", ".#.", ".#.", ".#."},
        {"##.", "#.#", "##.", "#.#", "#.#"},
        {"###", ".#.", ".#.", ".#.", "###"},
        {"###", "#..", "###", "..#", "###"},
    };
    private static final char[] mau = {'T', 'Z', 'O', 'S', 'I', 'L'};

    public logo() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(552, 120));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        gfx.net(g);
        double o = getHeight() / 5.0;
        for (int k = 0; k < chu.length; k++) {
            for (int r = 0; r < 5; r++) {
                for (int c = 0; c < 3; c++) {
                    if (chu[k][r].charAt(c) == '#') {
                        gfx.ve_o(g, mau[k], k * 4 * o + c * o, r * o, o, false);
                    }
                }
            }
        }
        g.dispose();
    }
}
