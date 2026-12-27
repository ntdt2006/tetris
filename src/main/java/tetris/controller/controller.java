package tetris.controller;

import java.awt.event.ActionEvent;
import java.util.HashSet;
import java.util.Set;
import java.util.function.BooleanSupplier;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.Timer;

/**
 * M03 - Điều khiển khối bằng bàn phím.
 * Phím của 7 thao tác lấy từ core/model/keymap (đổi được ở màn Thiết lập bàn phím);
 * mặc định ←/→ hoặc A/D di chuyển, ↑/X xoay phải, Z/Ctrl xoay trái, ↓/S rơi nhanh, SPACE/W thả thẳng, C/Shift giữ khối.
 * Giữ phím ngang: chờ DAS rồi lặp mỗi ARR mili giây. Có độ trễ khóa khối.
 * Không biết gì về bàn chơi: mọi thao tác đi qua giao diện hanh_dong (do ctrl_game cung cấp).
 * Hàm chính: dat_phim (gán phím cho màn), bat_dau / dung, khoi_moi, dat_das, dat_arr, dat_trong_luc.
 * ten_phim(ma): đổi mã phím Java sang tên dùng trong keymap.
 */
public class controller {

    /**
     * Các thao tác M03 cần trên khối đang rơi (ctrl_game cung cấp).
     */
    public interface hanh_dong {
        char loai_khoi();

        int huong();

        int y();

        boolean di_chuyen(int dx, int dy);

        boolean xoay(int huong_moi, int dx, int dy);

        boolean cham_day();

        int tha_thang();

        void khoa();

        void giu();

        default void khi_roi_nhanh(int so_o) {
        }

        default void khi_tha_thang(int so_o) {
        }

        default void khi_xoay(boolean duoc) {
        }

        default void khi_di_chuyen() {
        }
    }

    public static final int das_mac_dinh = 170, arr_mac_dinh = 50, khoa_tre = 500, so_lan_dat_lai = 15, nhip = 10;
    private static final String[] to_hop_phim = {"", "shift ", "ctrl ", "alt ", "meta ", "shift ctrl ", "shift alt ",
        "shift meta ", "ctrl alt ", "ctrl meta ", "alt meta "};

    private static final int[][][] da_tuong_jlstz = {
        {{0, 0}, {-1, 0}, {-1, 1}, {0, -2}, {-1, -2}},
        {{0, 0}, {1, 0}, {1, -1}, {0, 2}, {1, 2}},
        {{0, 0}, {1, 0}, {1, 1}, {0, -2}, {1, -2}},
        {{0, 0}, {-1, 0}, {-1, -1}, {0, 2}, {-1, 2}}
    };
    private static final int[][][] da_tuong_i = {
        {{0, 0}, {-2, 0}, {1, 0}, {-2, -1}, {1, 2}},
        {{0, 0}, {-1, 0}, {2, 0}, {-1, 2}, {2, -1}},
        {{0, 0}, {2, 0}, {-1, 0}, {2, 1}, {-1, -2}},
        {{0, 0}, {1, 0}, {-2, 0}, {1, -2}, {-2, 1}}
    };

    private final hanh_dong khoi;
    private BooleanSupplier cho_phep = () -> true;
    private int das = das_mac_dinh, arr = arr_mac_dinh, trong_luc = 800;
    private final java.util.List<KeyStroke> da_gan = new java.util.ArrayList<>();

    private final Set<String> dang_giu = new HashSet<>();
    private int huong_ngang;
    private long ngang_bat_dau, ngang_lan_cuoi;
    private long roi_lan_cuoi;
    private int so_o_roi_nhanh;

    private long cham_luc = -1;
    private int lan_dat_lai, y_thap_nhat = Integer.MIN_VALUE;

    private final Timer dong_ho = new Timer(nhip, e -> moi_nhip());

    public controller(hanh_dong khoi) {
        this.khoi = khoi;
    }

    public void dat_cho_phep(BooleanSupplier cho_phep) {
        this.cho_phep = cho_phep;
    }

    public void dat_das(int ms) {
        das = Math.max(100, Math.min(300, ms));
    }

    public void dat_arr(int ms) {
        arr = Math.max(0, Math.min(100, ms));
    }

    public void dat_trong_luc(int ms) {
        trong_luc = Math.max(1, ms);
    }

    public void bat_dau() {
        dang_giu.clear();
        huong_ngang = 0;
        khoi_moi();
        dong_ho.start();
    }

    public void dung() {
        dong_ho.stop();
        dang_giu.clear();
        huong_ngang = 0;
    }

    public void khoi_moi() {
        cham_luc = -1;
        lan_dat_lai = 0;
        y_thap_nhat = Integer.MIN_VALUE;
        so_o_roi_nhanh = 0;
    }

    public void dat_phim(JComponent man, tetris.core.model.keymap k, Set<String> phim_do_man_xu_ly) {
        javax.swing.InputMap im = man.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        for (KeyStroke ks : da_gan) {
            im.remove(ks);
        }
        da_gan.clear();
        dang_giu.clear();
        huong_ngang = 0;
        for (int i = 0; i < tetris.core.model.keymap.viec.length; i++) {
            String viec = tetris.core.model.keymap.viec[i];
            for (String phim : k.phim[i]) {
                if (phim.isEmpty()) {
                    continue;
                }
                gan_mot(man, im, phim_nhan(phim), "controller:nhan:" + viec, () -> nhan(viec),
                        phim_do_man_xu_ly.contains(phim));
                gan_mot(man, im, phim_tha(phim), "controller:tha:" + viec, () -> tha(viec), false);
            }
        }
    }

    public static String ten_phim(int ma) {
        for (java.lang.reflect.Field f : java.awt.event.KeyEvent.class.getFields()) {
            if (f.getName().startsWith("VK_") && f.getType() == int.class) {
                try {
                    if (f.getInt(null) == ma) return f.getName().substring(3);
                } catch (IllegalAccessException e) {
                    return null;
                }
            }
        }
        return null;
    }

    private static String phim_nhan(String p) {
        switch (p) {
            case "CONTROL": return "ctrl pressed CONTROL";
            case "SHIFT": return "shift pressed SHIFT";
            case "ALT": return "alt pressed ALT";
            case "META": return "meta pressed META";
            case "ALT_GRAPH": return "altGraph pressed ALT_GRAPH";
            default: return "pressed " + p;
        }
    }

    private static String phim_tha(String p) {
        return "released " + p;
    }

    private void gan_mot(JComponent man, javax.swing.InputMap im, String ma, String ten, Runnable viec, boolean bo_phim_tron) {
        man.getActionMap().put(ten, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (man.isShowing()) {
                    viec.run();
                }
            }
        });
        boolean co_san = ma.startsWith("ctrl pressed") || ma.startsWith("shift pressed") || ma.startsWith("alt pressed")
                || ma.startsWith("meta pressed") || ma.startsWith("altGraph pressed");
        for (String them : co_san ? new String[]{""} : to_hop_phim) {
            if (bo_phim_tron && them.isEmpty()) {
                continue;
            }
            KeyStroke ks = KeyStroke.getKeyStroke(them + ma);
            if (ks != null && im.get(ks) == null) {
                im.put(ks, ten);
                da_gan.add(ks);
            }
        }
    }

    public void nhan(String viec) {
        if (!cho_phep.getAsBoolean()) {
            return;
        }
        if (!dang_giu.add(viec)) {
            return;
        }
        long bay_gio = System.currentTimeMillis();
        switch (viec) {
            case "trai":
            case "phai":
                huong_ngang = viec.equals("trai") ? -1 : 1;
                ngang_bat_dau = bay_gio;
                ngang_lan_cuoi = bay_gio;
                di_ngang(huong_ngang);
                break;
            case "xoay_phai":
                xoay(1);
                break;
            case "xoay_trai":
                xoay(-1);
                break;
            case "roi_nhanh":
                roi_lan_cuoi = bay_gio;
                roi_mot_o();
                break;
            case "tha_thang":
                int so_o = khoi.tha_thang();
                khoi.khi_tha_thang(so_o);
                khoa();
                break;
            case "giu":
                khoi.giu();
                khoi_moi();
                break;
            default:
                break;
        }
    }

    public void tha(String viec) {
        dang_giu.remove(viec);
        if (viec.equals("trai") || viec.equals("phai")) {
            if (dang_giu.contains("trai")) {
                huong_ngang = -1;
            } else if (dang_giu.contains("phai")) {
                huong_ngang = 1;
            } else {
                huong_ngang = 0;
            }
            ngang_bat_dau = System.currentTimeMillis();
            ngang_lan_cuoi = ngang_bat_dau;
        }
        if (viec.equals("roi_nhanh") && so_o_roi_nhanh > 0) {
            khoi.khi_roi_nhanh(so_o_roi_nhanh);
            so_o_roi_nhanh = 0;
        }
    }

    public boolean dang_roi_nhanh() {
        return dang_giu.contains("roi_nhanh");
    }

    public int khoang_roi_nhanh() {
        return Math.min(30, Math.max(1, trong_luc / 20));
    }

    private void moi_nhip() {
        if (!cho_phep.getAsBoolean()) {
            dang_giu.clear();
            huong_ngang = 0;
            return;
        }
        long bay_gio = System.currentTimeMillis();
        if (huong_ngang != 0 && bay_gio - ngang_bat_dau >= das) {
            while (bay_gio - ngang_lan_cuoi >= arr) {
                ngang_lan_cuoi += arr;
                if (!di_ngang(huong_ngang)) {
                    ngang_lan_cuoi = bay_gio;
                    break;
                }
            }
        } else if (huong_ngang != 0) {
            ngang_lan_cuoi = ngang_bat_dau + das - arr;
        }
        if (dang_roi_nhanh()) {
            int k = khoang_roi_nhanh();
            while (bay_gio - roi_lan_cuoi >= k) {
                roi_lan_cuoi += k;
                if (!roi_mot_o()) {
                    roi_lan_cuoi = bay_gio;
                    break;
                }
            }
        }
        kiem_tra_khoa(bay_gio);
    }

    private boolean roi_mot_o() {
        if (khoi.di_chuyen(0, 1)) {
            so_o_roi_nhanh++;
            return true;
        }
        return false;
    }

    private boolean di_ngang(int dx) {
        boolean duoc = khoi.di_chuyen(dx, 0);
        if (duoc) {
            khoi.khi_di_chuyen();
            dat_lai_khoa();
        }
        return duoc;
    }

    private void xoay(int chieu) {
        char loai = khoi.loai_khoi();
        if (loai == 'O') {
            khoi.khi_xoay(true);
            return;
        }
        int tu = khoi.huong(), den = (tu + chieu + 4) % 4;
        int[][] thu = chieu > 0 ? bang_da(loai)[tu] : dao(bang_da(loai)[den]);
        for (int[] d : thu) {
            if (khoi.xoay(den, d[0], -d[1])) {
                khoi.khi_xoay(true);
                dat_lai_khoa();
                return;
            }
        }
        khoi.khi_xoay(false);
    }

    private static int[][][] bang_da(char loai) {
        return loai == 'I' ? da_tuong_i : da_tuong_jlstz;
    }

    private static int[][] dao(int[][] bang) {
        int[][] kq = new int[bang.length][];
        for (int i = 0; i < bang.length; i++) {
            kq[i] = new int[]{-bang[i][0], -bang[i][1]};
        }
        return kq;
    }

    private void dat_lai_khoa() {
        if (cham_luc >= 0 && lan_dat_lai < so_lan_dat_lai) {
            lan_dat_lai++;
            cham_luc = System.currentTimeMillis();
        }
    }

    private void kiem_tra_khoa(long bay_gio) {
        int y = khoi.y();
        if (y > y_thap_nhat) {
            y_thap_nhat = y;
            lan_dat_lai = 0;
        }
        if (!khoi.cham_day()) {
            cham_luc = -1;
            return;
        }
        if (cham_luc < 0) {
            cham_luc = bay_gio;
        }
        if (bay_gio - cham_luc >= khoa_tre) {
            khoa();
        }
    }

    private void khoa() {
        khoi.khoa();
        khoi_moi();
    }
}
