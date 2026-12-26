package tetris.ui.animation;

import java.awt.AlphaComposite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.Timer;

//Hiệu ứng mở màn
public final class reveal {
    private static final int dai = 24, lui = 16, tre = 60, moi_dai_ms = 380;
    private static final double ms_moi_px = 0.55;

    private final JComponent man;
    private final Timer nhip;
    private BufferedImage dem;
    private long bat_dau = -1;
    private boolean nguoc;
    private Runnable xong;

    public reveal(JComponent man) {
        this.man = man;
        nhip = new Timer(16, e -> {
            man.repaint();
            if (het()) {
                ((Timer) e.getSource()).stop();
                dem = null;
                bat_dau = -1;
                Runnable r = xong;
                xong = null;
                if (r != null) {
                    r.run();
                }
            }
        });
    }

    private long tong() {
        return tre + (long) (man.getHeight() * ms_moi_px) + moi_dai_ms;
    }

    private boolean het() {
        return bat_dau < 0 || System.currentTimeMillis() - bat_dau > tong();
    }

    public void chay() {
        bat_dau(false, null);
    }

    public void an(Runnable sau) {
        bat_dau(true, sau);
    }

    private void bat_dau(boolean nguoc, Runnable sau) {
        if (effects.giam_chuyen_dong() || java.beans.Beans.isDesignTime()) {
            bat_dau = -1;
            if (sau != null) {
                sau.run();
            }
            return;
        }
        this.nguoc = nguoc;
        this.xong = sau;
        bat_dau = System.currentTimeMillis();
        nhip.restart();
        man.repaint();
    }

    public boolean ve(Graphics g0, Consumer<Graphics> ve_goc) {
        if (bat_dau < 0) {
            return false;
        }
        Graphics2D g = (Graphics2D) g0.create();
        double s = Math.max(1, g.getTransform().getScaleX());
        int w = man.getWidth(), h = man.getHeight();
        int rw = (int) Math.ceil(w * s), rh = (int) Math.ceil(h * s);
        if (dem == null || dem.getWidth() != rw || dem.getHeight() != rh) {
            dem = new BufferedImage(rw, rh, BufferedImage.TYPE_INT_ARGB);
        }
        Graphics2D gd = dem.createGraphics();
        gd.setComposite(AlphaComposite.Clear);
        gd.fillRect(0, 0, rw, rh);
        gd.setComposite(AlphaComposite.SrcOver);
        gd.scale(s, s);
        ve_goc.accept(gd);
        gd.dispose();
        g.setColor(man.getBackground());
        g.fillRect(0, 0, w, h);
        long t = System.currentTimeMillis() - bat_dau;
        for (int y = 0; y < h; y += dai) {
            double p = (t - tre - (nguoc ? (h - y) : y) * ms_moi_px) / moi_dai_ms;
            p = Math.max(0, Math.min(1, p));
            double e = effects.cham_dan(p);
            if (nguoc) {
                e = 1 - e;
            }
            if (e <= 0) {
                continue;
            }
            int dy = (int) Math.round((1 - e) * (nguoc ? -lui : lui));
            int y2 = Math.min(h, y + dai);
            Graphics2D gs = (Graphics2D) g.create();
            gs.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) e));
            gs.drawImage(dem, 0, y + dy, w, y2 + dy, 0, (int) Math.round(y * s), rw, (int) Math.round(y2 * s), null);
            gs.dispose();
        }
        g.dispose();
        return true;
    }
}
