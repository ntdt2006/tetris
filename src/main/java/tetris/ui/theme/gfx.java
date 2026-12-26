package tetris.ui.theme;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Hàm vẽ dùng chung: khử net, khung bo góc (khung, bo), chữ căn giữa,
 * vẽ ô và khối (ve_o, ve_khoi, hinh_khoi), bóng đổ có bộ nhớ đệm (bong).
 */
public final class gfx {
    private gfx() {
    }

    public static Color alpha(Color c, double a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) Math.round(Math.max(0, Math.min(1, a)) * 255));
    }

    public static void net(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    public static Shape chu_giua(Graphics2D g, String s, Font f, Color c, double cx, double cy) {
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        double w = f.getStringBounds(s, g.getFontRenderContext()).getWidth();
        double base = cy + (fm.getAscent() - fm.getDescent()) / 2.0;
        Shape hinh = new java.awt.font.TextLayout(s, f, g.getFontRenderContext())
                .getOutline(AffineTransform.getTranslateInstance(cx - w / 2, base));
        if (c != null) {
            g.setColor(c);
            g.drawString(s, (float) (cx - w / 2), (float) base);
        }
        return hinh;
    }

    public static RoundRectangle2D bo(double x, double y, double w, double h, double r) {
        return new RoundRectangle2D.Double(x, y, w, h, r * 2, r * 2);
    }

    public static void khung(Graphics2D g, double x, double y, double w, double h, double r, Color nen, Color vien, double day) {
        if (nen != null) {
            g.setColor(nen);
            g.fill(bo(x, y, w, h, r));
        }
        if (vien != null) {
            Area a = new Area(bo(x, y, w, h, r));
            a.subtract(new Area(bo(x + day, y + day, w - 2 * day, h - 2 * day, Math.max(0, r - day))));
            g.setColor(vien);
            g.fill(a);
        }
    }

    private static Path2D tu_giac(double... p) {
        Path2D.Double path = new Path2D.Double();
        path.moveTo(p[0], p[1]);
        for (int k = 2; k < p.length; k += 2) {
            path.lineTo(p[k], p[k + 1]);
        }
        path.closePath();
        return path;
    }

    public static void ve_o(Graphics2D g, char k, double x, double y, double s, boolean ky_hieu) {
        if (k == 'g') {
            g.setColor(alpha(theme.nhan_bang, 0.10));
            g.fill(new Rectangle2D.Double(x, y, s, s));
            Area a = new Area(new Rectangle2D.Double(x, y, s, s));
            a.subtract(new Area(new Rectangle2D.Double(x + 2, y + 2, s - 4, s - 4)));
            g.setColor(alpha(theme.nhan_bang, 0.60));
            g.fill(a);
            return;
        }
        if (k == 'f') {
            g.setColor(alpha(theme.chu_1, 0.95));
            g.fill(new Rectangle2D.Double(x, y, s, s));
            return;
        }
        Color[] m = theme.mau_khoi(k);
        double b = s * 4 / 30.0;
        g.setColor(m[1]);
        g.fill(new Rectangle2D.Double(x, y, s, s));
        Composite cu = g.getComposite();
        g.setColor(m[0]);
        g.fill(tu_giac(x, y, x + s, y, x + s - b, y + b, x + b, y + b));
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.75f));
        g.fill(tu_giac(x, y, x + b, y + b, x + b, y + s - b, x, y + s));
        g.setComposite(cu);
        g.setColor(m[2]);
        g.fill(tu_giac(x, y + s, x + s, y + s, x + s - b, y + s - b, x + b, y + s - b));
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.80f));
        g.fill(tu_giac(x + s, y, x + s, y + s, x + s - b, y + s - b, x + s - b, y + b));
        g.setComposite(cu);
        g.setColor(m[1]);
        g.fill(new Rectangle2D.Double(x + b, y + b, s - 2 * b, s - 2 * b));
        if (ky_hieu && k != 'X') {
            chu_giua(g, String.valueOf(k), theme.chakra(true, false, (float) (s * 11 / 30), 0), alpha(theme.nen_0, 0.65), x + s / 2, y + s / 2);
        }
    }

    public static int[][] hinh_khoi(char k) {
        switch (Character.toUpperCase(k)) {
            case 'I': return new int[][]{{0, 0}, {1, 0}, {2, 0}, {3, 0}};
            case 'O': return new int[][]{{0, 0}, {1, 0}, {0, 1}, {1, 1}};
            case 'T': return new int[][]{{0, 0}, {1, 0}, {2, 0}, {1, 1}};
            case 'S': return new int[][]{{1, 0}, {2, 0}, {0, 1}, {1, 1}};
            case 'Z': return new int[][]{{0, 0}, {1, 0}, {1, 1}, {2, 1}};
            case 'J': return new int[][]{{0, 0}, {0, 1}, {1, 1}, {2, 1}};
            case 'L': return new int[][]{{2, 0}, {0, 1}, {1, 1}, {2, 1}};
            default:  return new int[0][];
        }
    }

    public static void ve_khoi(Graphics2D g, char k, double x, double y, double o) {
        ve_khoi(g, k, x, y, o, false);
    }

    public static void ve_khoi(Graphics2D g, char k, double x, double y, double o, boolean ky_hieu) {
        for (int[] c : hinh_khoi(k)) {
            ve_o(g, Character.toUpperCase(k), x + c[0] * o, y + c[1] * o, o, ky_hieu);
        }
    }


    private static final Map<String, BufferedImage> cache = new LinkedHashMap<>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, BufferedImage> e) {
            return size() > 48;
        }
    };

    public static void bong(Graphics2D g, Shape hinh, Color mau, double blur, double dx, double dy, String khoa) {
        Rectangle2D b = hinh.getBounds2D();
        int pad = (int) Math.ceil(blur * 1.5) + 2;
        String k = khoa + b + mau.getRGB() + blur;
        BufferedImage img = cache.get(k);
        if (img == null) {
            int w = (int) Math.ceil(b.getWidth()) + pad * 2, h = (int) Math.ceil(b.getHeight()) + pad * 2;
            img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D gi = img.createGraphics();
            net(gi);
            gi.translate(pad - b.getX(), pad - b.getY());
            gi.setColor(Color.WHITE);
            gi.fill(hinh);
            gi.dispose();
            lam_mo(img, blur / 2.0, mau);
            cache.put(k, img);
        }
        g.drawImage(img, (int) Math.round(b.getX() - pad + dx), (int) Math.round(b.getY() - pad + dy), null);
    }

    private static void lam_mo(BufferedImage img, double sigma, Color mau) {
        int w = img.getWidth(), h = img.getHeight();
        int[] px = img.getRGB(0, 0, w, h, null, 0, w);
        float[] a = new float[w * h], t = new float[w * h];
        for (int k = 0; k < a.length; k++) {
            a[k] = (px[k] >>> 24) / 255f;
        }
        int r = Math.max(1, (int) Math.round(sigma * 0.94));
        for (int lan = 0; lan < 3; lan++) {
            hop(a, t, w, h, r, true);
            hop(t, a, w, h, r, false);
        }
        float al = mau.getAlpha() / 255f;
        int rgb = mau.getRGB() & 0xFFFFFF;
        for (int k = 0; k < a.length; k++) {
            px[k] = (Math.min(255, Math.round(a[k] * al * 255)) << 24) | rgb;
        }
        img.setRGB(0, 0, w, h, px, 0, w);
    }

    private static void hop(float[] in, float[] out, int w, int h, int r, boolean ngang) {
        float k = 1f / (2 * r + 1);
        if (ngang) {
            for (int y = 0; y < h; y++) {
                float s = 0;
                for (int x = -r; x <= r; x++) s += in[y * w + Math.max(0, Math.min(w - 1, x))];
                for (int x = 0; x < w; x++) {
                    out[y * w + x] = s * k;
                    s += in[y * w + Math.min(w - 1, x + r + 1)] - in[y * w + Math.max(0, x - r)];
                }
            }
        } else {
            for (int x = 0; x < w; x++) {
                float s = 0;
                for (int y = -r; y <= r; y++) s += in[Math.max(0, Math.min(h - 1, y)) * w + x];
                for (int y = 0; y < h; y++) {
                    out[y * w + x] = s * k;
                    s += in[Math.min(h - 1, y + r + 1) * w + x] - in[Math.max(0, y - r) * w + x];
                }
            }
        }
    }
}
