package tetris.ui.theme;

import tetris.ui.component.key;
import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.event.ActionEvent;
import java.awt.font.TextAttribute;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.KeyStroke;

/**
 * Bảng màu, font và tiện ích giao diện.
 * mau_khoi: màu từng loại khối. mau_ten: lấy màu theo tên (dùng cho thuộc tính name trong form).
 * chakra / vietnam: 2 font chữ. phim(man, phím, việc): gán một phím cho một màn.
 */
public final class theme {
    private theme() {
    }

    public static final Color nen_0 = new Color(0x060D1F), nen_1 = new Color(0x0A1530), nen_3 = new Color(0x16295A);
    public static final Color gieng = new Color(0x040A18), luoi = new Color(0x0E1D3D);
    public static final Color vien_1 = new Color(0x1B305C), vien_2 = new Color(0x2A4579);
    public static final Color nhan = new Color(0x3D7BFF), nhan_sang = new Color(0x6C9CFF), nhan_bang = new Color(0x8FD3FF);
    public static final Color phat_sang = new Color(0x3D7AFF);
    public static final Color chu_1 = new Color(0xEAF0FF), chu_2 = new Color(0xA3B3D6), chu_3 = new Color(0x6E80A8);
    public static final Color canh_bao = new Color(0xFFB547), nguy_hiem = new Color(0xFF6B6B), thanh_cong = new Color(0x4ADE9B);
    public static final Color xam = new Color(0x3A4766);
    public static final Color vang = new Color(0xFFD166), bac = new Color(0xC9D4E8), dong = new Color(0xE0A27A);

    public static Color[] mau_khoi(char k) {
        switch (k) {
            case 'I': return mau(0x7FE3F5, 0x2EC4E6, 0x1A8FAE);
            case 'O': return mau(0xFFE58A, 0xF5C933, 0xC29A12);
            case 'T': return mau(0xC2A8FF, 0x9B6BFF, 0x6E43D1);
            case 'S': return mau(0x8EEAB0, 0x3FCB7A, 0x239457);
            case 'Z': return mau(0xFF9A93, 0xF2554C, 0xB8332C);
            case 'J': return mau(0x8FB2FF, 0x3D72F5, 0x2449B8);
            case 'L': return mau(0xFFC08A, 0xF78A2E, 0xBD5F14);
            default:  return mau(0x55617F, 0x3A4766, 0x283250);
        }
    }

    private static Color[] mau(int a, int b, int c) {
        return new Color[]{new Color(a), new Color(b), new Color(c)};
    }

    public static Color mau_ten(String ten) {
        switch (ten == null ? "" : ten) {
            case "nhan_bang": return nhan_bang;
            case "thanh_cong": return thanh_cong;
            case "canh_bao": return canh_bao;
            case "nguy_hiem": return nguy_hiem;
            case "vang": return vang;
            case "bac": return bac;
            case "dong": return dong;
            default: return nhan;
        }
    }

    private static final String[] ten_font = {"chakra_petch_semibold", "chakra_petch_bold", "chakra_petch_bold_italic",
        "be_vietnam_pro_regular", "be_vietnam_pro_semibold"};
    private static final Map<String, Font> font_goc = new HashMap<>();
    private static boolean da_nap;

    public static synchronized void nap_font() {
        if (da_nap) {
            return;
        }
        da_nap = true;
        System.setProperty("awt.useSystemAAFontSettings", "on");
        for (String t : ten_font) {
            Font f = font(t);
            if (f != null) {
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(f);
            }
        }
    }

    private static Font font(String ten) {
        return font_goc.computeIfAbsent(ten, t -> {
            try (InputStream in = theme.class.getResourceAsStream("/fonts/" + t + ".ttf")) {
                return Font.createFont(Font.TRUETYPE_FONT, in);
            } catch (Exception e) {
                System.err.println("Không nạp được font " + t);
                return new Font("SansSerif", Font.BOLD, 12);
            }
        });
    }

    public static Font chakra(boolean dam, boolean nghieng, float size, float gian) {
        Font f = font(nghieng ? "chakra_petch_bold_italic" : dam ? "chakra_petch_bold" : "chakra_petch_semibold").deriveFont(size);
        return gian == 0 ? f : gian(f, gian);
    }

    public static Font vietnam(boolean dam, float size) {
        return font(dam ? "be_vietnam_pro_semibold" : "be_vietnam_pro_regular").deriveFont(size);
    }

    private static Font gian(Font f, float px) {
        Map<TextAttribute, Object> m = new HashMap<>();
        m.put(TextAttribute.TRACKING, px / f.getSize2D());
        return f.deriveFont(m);
    }

    public static void gian_chu(JLabel l, float px) {
        l.setFont(gian(l.getFont(), px));
    }

    private static String chu_phim(String key_stroke) {
        switch (key_stroke.replace("pressed ", "")) {
            case "ESCAPE": return "ESC";
            case "DELETE": case "BACK_SPACE": return "DEL";
            default: return key_stroke.replace("pressed ", "");
        }
    }

    private static final Map<String, String> phim_wasd = Map.of("UP", "W", "DOWN", "S", "LEFT", "A", "RIGHT", "D");

    private static String mui_ten(String key_stroke) {
        switch (key_stroke.replace("pressed ", "")) {
            case "UP": return "len";
            case "DOWN": return "xuong";
            case "LEFT": return "trai";
            case "RIGHT": return "phai";
            default: return null;
        }
    }

    public static void phim_huong(JComponent c, String mui_ten_phim, Runnable viec) {
        phim(c, mui_ten_phim, viec);
        gan(c, phim_wasd.get(mui_ten_phim), viec, mui_ten(mui_ten_phim));
    }

    public static void phim(JComponent c, String key_stroke, Runnable viec) {
        gan(c, key_stroke, viec, mui_ten(key_stroke));
    }

    private static void gan(JComponent c, String key_stroke, Runnable viec, String mui_ten) {
        String ten = c.getClass().getSimpleName() + ":" + key_stroke;
        c.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key_stroke), ten);
        c.getActionMap().put(ten, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (c.isShowing()) {
                    viec.run();
                    if (mui_ten != null) {
                        key.nhan(c, mui_ten);
                    } else {
                        key.nhan_chu(c, chu_phim(key_stroke));
                    }
                }
            }
        });
    }
}
