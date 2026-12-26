package tetris.ui.component;

import tetris.ui.animation.effects;
import tetris.ui.theme.gfx;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import javax.swing.JComponent;
import javax.swing.Timer;

//M01: Logo TETRIS ở Menu, có hiệu ứng rơi vào (chay).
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
    private static final int roi_ms = 520, cach_chu = 110, cach_hang = 35, chu_ky_sang = 4200, sang_ms = 900;

    private final Timer nhip = new Timer(16, e -> repaint());
    private long bat_dau = Long.MIN_VALUE / 2;

    public logo() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(552, 120));
    }

    public void chay() {
        bat_dau = System.currentTimeMillis();
        repaint();
    }

    public long thoi_gian_vao() {
        return (chu.length - 1) * cach_chu + 4 * cach_hang + roi_ms;
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (!java.beans.Beans.isDesignTime()) {
            nhip.start();
        }
    }

    @Override
    public void removeNotify() {
        nhip.stop();
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        gfx.net(g);
        double o = getHeight() / 5.0;
        boolean tinh = java.beans.Beans.isDesignTime() || effects.giam_chuyen_dong();
        long t = System.currentTimeMillis() - bat_dau;
        long sau_vao = t - thoi_gian_vao();
        double vet_sang = -1;
        if (!tinh && sau_vao > 0) {
            long pha = sau_vao % chu_ky_sang;
            if (pha < sang_ms) {
                vet_sang = effects.cham_hai_dau(pha / (double) sang_ms) * (getWidth() + 200) - 100;
            }
        }
        for (int k = 0; k < chu.length; k++) {
            double nhun = tinh || sau_vao < 0 ? 0 : Math.sin(sau_vao / 520.0 - k * 0.7) * 2.5;
            for (int r = 0; r < 5; r++) {
                for (int c = 0; c < 3; c++) {
                    if (chu[k][r].charAt(c) != '#') {
                        continue;
                    }
                    double x = k * 4 * o + c * o, y = r * o + nhun;
                    float mo = 1f;
                    if (!tinh) {
                        double p = (t - k * cach_chu - (4 - r) * cach_hang) / (double) roi_ms;
                        if (p <= 0) {
                            continue;
                        }
                        if (p < 1) {
                            y -= (1 - effects.nay(p)) * (r * o + o * 3);
                            mo = (float) Math.min(1, p * 2.5);
                        }
                    }
                    Graphics2D go = (Graphics2D) g.create();
                    go.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, mo));
                    gfx.ve_o(go, mau[k], x, y, o, false);
                    if (vet_sang >= 0) {
                        double d = Math.abs(x + o / 2 + y * 0.5 - vet_sang);
                        if (d < 70) {
                            go.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) (0.55 * (1 - d / 70))));
                            go.setColor(Color.WHITE);
                            go.fill(new Rectangle2D.Double(x + 1, y + 1, o - 2, o - 2));
                        }
                    }
                    go.dispose();
                }
            }
        }
        g.dispose();
    }
}
