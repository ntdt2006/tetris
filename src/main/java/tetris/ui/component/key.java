package tetris.ui.component;

import tetris.ui.animation.effects;
import tetris.ui.theme.gfx;
import tetris.ui.theme.theme;
import java.awt.BasicStroke;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Area;
import java.awt.geom.Path2D;
import javax.swing.JComponent;

/**
 * Biểu tượng phím (ESC, ENTER, …).
 * key.nhan(man, ten): làm sáng phím có tên ten trên một màn.
 * chu(phim): chữ hiện cho một phím (CONTROL → CTRL, LEFT → ←). hien_phim(o, nhan, phim): vẽ phím lên một ô.
 */
public class key extends JComponent {
    public static final int sang_ms = 220;

    private long lan_nhan;
    private final javax.swing.Timer dong_ho = new javax.swing.Timer(15, e -> {
        if (do_sang() <= 0) {
            ((javax.swing.Timer) e.getSource()).stop();
        }
        repaint();
    });

    public key() {
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(40, 26));
    }

    public static String chu(String p) {
        switch (p) {
            case "": return "—";
            case "LEFT": return "←";
            case "RIGHT": return "→";
            case "UP": return "↑";
            case "DOWN": return "↓";
            case "CONTROL": return "CTRL";
            case "ESCAPE": return "ESC";
            case "BACK_SPACE": return "⌫";
            case "META": return "CMD";
            case "CAPS_LOCK": return "CAPS";
            case "PAGE_UP": return "PG UP";
            case "PAGE_DOWN": return "PG DN";
            case "DELETE": return "DEL";
            case "INSERT": return "INS";
            case "SEMICOLON": return ";";
            case "COMMA": return ",";
            case "PERIOD": return ".";
            case "SLASH": return "/";
            case "BACK_SLASH": return "\\";
            case "OPEN_BRACKET": return "[";
            case "CLOSE_BRACKET": return "]";
            case "QUOTE": return "'";
            case "MINUS": return "-";
            case "EQUALS": return "=";
            case "BACK_QUOTE": return "`";
            default:
                if (p.startsWith("NUMPAD")) return "NUM " + p.substring(6);
                return p.replace('_', ' ');
        }
    }

    public static String mui_ten(String p) {
        switch (p) {
            case "LEFT": return "trai";
            case "RIGHT": return "phai";
            case "UP": return "len";
            case "DOWN": return "xuong";
            default: return null;
        }
    }

    public static void hien_phim(key o, javax.swing.JLabel nhan, String phim) {
        String mui = mui_ten(phim);
        o.setName(mui);
        nhan.setText(mui == null ? chu(phim) : "");
        o.repaint();
    }

    public void nhan() {
        lan_nhan = System.currentTimeMillis();
        dong_ho.restart();
        repaint();
    }

    public static void nhan(java.awt.Container man, String ten) {
        for (java.awt.Component c : man.getComponents()) {
            if (c instanceof key && ten.equals(c.getName())) {
                ((key) c).nhan();
            } else if (c instanceof java.awt.Container) {
                nhan((java.awt.Container) c, ten);
            }
        }
    }

    public static void nhan_chu(java.awt.Container man, String chu) {
        for (java.awt.Component c : man.getComponents()) {
            if (c instanceof javax.swing.JLabel && c.isVisible() && chu.equalsIgnoreCase(((javax.swing.JLabel) c).getText())) {
                key k = key_duoi(man, c.getBounds());
                if (k != null) {
                    k.nhan();
                } else {
                    sang_chu((javax.swing.JLabel) c);
                }
            } else if (c instanceof java.awt.Container && c.isVisible()) {
                nhan_chu((java.awt.Container) c, chu);
            }
        }
    }

    private static key key_duoi(java.awt.Container man, java.awt.Rectangle chu) {
        int cx = chu.x + chu.width / 2, cy = chu.y + chu.height / 2;
        for (java.awt.Component c : man.getComponents()) {
            if (c instanceof key && c.getBounds().contains(cx, cy)) {
                return (key) c;
            }
        }
        return null;
    }

    private static void sang_chu(javax.swing.JLabel l) {
        java.awt.Color goc = l.getForeground();
        if (goc.equals(theme.nhan_sang)) {
            return;
        }
        l.setForeground(theme.nhan_sang);
        javax.swing.Timer t = new javax.swing.Timer(sang_ms, e -> {
            if (l.getForeground().equals(theme.nhan_sang)) {
                l.setForeground(goc);
            }
        });
        t.setRepeats(false);
        t.start();
    }

    private double do_sang() {
        double t = (System.currentTimeMillis() - lan_nhan) / (double) sang_ms;
        return t >= 1 ? 0 : 1 - effects.cham_dan(t);
    }

    private static java.awt.Color tron(java.awt.Color a, java.awt.Color b, double t) {
        return new java.awt.Color((int) effects.noi_suy(a.getRed(), b.getRed(), t),
                (int) effects.noi_suy(a.getGreen(), b.getGreen(), t), (int) effects.noi_suy(a.getBlue(), b.getBlue(), t));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        gfx.net(g);
        int w = getWidth(), h = getHeight();
        double sang = do_sang();
        int lun = sang > 0.5 ? 1 : 0;
        g.setColor(theme.nen_3);
        g.fill(gfx.bo(0, 0, w, h, 5));
        if (sang > 0) {
            g.setColor(gfx.alpha(theme.nhan, 0.55 * sang));
            g.fill(gfx.bo(0, 0, w, h, 5));
        }
        Area vien = new Area(gfx.bo(0, 0, w, h, 5));
        vien.subtract(new Area(gfx.bo(1, 1 + lun, w - 2, h - 4 + lun, 4)));
        g.setColor(sang > 0 ? tron(theme.vien_2, theme.nhan_sang, sang) : theme.vien_2);
        g.fill(vien);
        g.translate(0, lun);
        String n = getName() == null ? "" : getName();
        double goc = -1;
        switch (n) {
            case "phai": goc = 0; break;
            case "xuong": goc = Math.PI / 2; break;
            case "trai": goc = Math.PI; break;
            case "len": goc = -Math.PI / 2; break;
            default: break;
        }
        if (goc != -1) {
            g.translate(w / 2.0, (h - 2) / 2.0 + 1);
            g.rotate(goc);
            g.setColor(theme.chu_1);
            g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D.Double p = new Path2D.Double();
            p.moveTo(-4, 0);
            p.lineTo(4, 0);
            p.moveTo(1.2, -2.8);
            p.lineTo(4, 0);
            p.lineTo(1.2, 2.8);
            g.draw(p);
        }
        g.dispose();
    }
}
