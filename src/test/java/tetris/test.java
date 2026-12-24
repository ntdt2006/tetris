package tetris;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import tetris.logic.controller;
import tetris.logic.va_cham;
import tetris.screen.game;
import tetris.view.board;

public class test implements controller.hanh_dong {
    private static final int cot = 10, hang = 20;
    private static final String loai = "IOTSZJL";
    private final char[][] luoi = new char[hang][cot];
    private final List<Character> tui = new ArrayList<>();
    private final game g;
    private final board b;
    private controller dk;
    private char khoi, giu_khoi;
    private boolean da_giu;
    private int x, y, huong, so_hang;
    private long diem;
    test(game g) {
        this.g = g;
        this.b = g.gieng();
        for (char[] r : luoi) {
            java.util.Arrays.fill(r, '.');
        }
    }
    static int[][] o(char k, int huong) {
        int[][] goc;
        int kich_thuoc = 3;
        switch (k) {
            case 'I': goc = new int[][]{{0, 1}, {1, 1}, {2, 1}, {3, 1}}; kich_thuoc = 4; break;
            case 'O': return new int[][]{{1, 0}, {2, 0}, {1, 1}, {2, 1}};
            case 'T': goc = new int[][]{{1, 0}, {0, 1}, {1, 1}, {2, 1}}; break;
            case 'S': goc = new int[][]{{1, 0}, {2, 0}, {0, 1}, {1, 1}}; break;
            case 'Z': goc = new int[][]{{0, 0}, {1, 0}, {1, 1}, {2, 1}}; break;
            case 'J': goc = new int[][]{{0, 0}, {0, 1}, {1, 1}, {2, 1}}; break;
            default: goc = new int[][]{{2, 0}, {0, 1}, {1, 1}, {2, 1}};
        }
        int[][] kq = goc;
        for (int lan = 0; lan < huong; lan++) {
            int[][] moi = new int[4][];
            for (int i = 0; i < 4; i++) {
                moi[i] = new int[]{kich_thuoc - 1 - kq[i][1], kq[i][0]};
            }
            kq = moi;
        }
        return kq;
    }
    private char lay_tu_tui() {
        if (tui.size() < 4) {
            List<Character> moi = new ArrayList<>();
            for (char c : loai.toCharArray()) {
                moi.add(c);
            }
            Collections.shuffle(moi);
            tui.addAll(moi);
        }
        return tui.remove(0);
    }
    private void sinh(char k) {
        khoi = k;
        huong = 0;
        x = 3;
        y = k == 'I' ? -1 : 0;
        if (!va_cham.dat_duoc(luoi, o(khoi, huong), x, y)) {
            for (char[] r : luoi) {
                java.util.Arrays.fill(r, '.');
            }
            diem = 0;
            so_hang = 0;
            g.dat_diem(0L);
            g.dat_hang(0);
        }
        g.dat_tiep_theo(tui.size() > 0 ? tui.get(0) : 0, tui.size() > 1 ? tui.get(1) : 0, tui.size() > 2 ? tui.get(2) : 0);
        ve();
    }
    private void ve() {
        String[] hien = new String[hang];
        char[][] tam = new char[hang][];
        for (int r = 0; r < hang; r++) {
            tam[r] = luoi[r].clone();
        }
        int yb = va_cham.y_tha_thang(luoi, o(khoi, huong), x, y);
        for (int[] c : o(khoi, huong)) {
            if (yb + c[1] >= 0 && tam[yb + c[1]][x + c[0]] == '.') {
                tam[yb + c[1]][x + c[0]] = 'g';
            }
        }
        for (int[] c : o(khoi, huong)) {
            if (y + c[1] >= 0) {
                tam[y + c[1]][x + c[0]] = khoi;
            }
        }
        for (int r = 0; r < hang; r++) {
            hien[r] = new String(tam[r]);
        }
        b.dat_luoi(hien);
    }

    @Override
    public char loai_khoi() {
        return khoi;
    }

    @Override
    public int huong() {
        return huong;
    }

    @Override
    public int y() {
        return y;
    }

    @Override
    public boolean di_chuyen(int dx, int dy) {
        if (!va_cham.dat_duoc(luoi, o(khoi, huong), x + dx, y + dy)) {
            return false;
        }
        x += dx;
        y += dy;
        ve();
        return true;
    }

    @Override
    public boolean xoay(int huong_moi, int dx, int dy) {
        if (!va_cham.dat_duoc(luoi, o(khoi, huong_moi), x + dx, y + dy)) {
            return false;
        }
        huong = huong_moi;
        x += dx;
        y += dy;
        ve();
        return true;
    }

    @Override
    public boolean cham_day() {
        return va_cham.cham_day(luoi, o(khoi, huong), x, y);
    }

    @Override
    public int tha_thang() {
        int tu = y;
        y = va_cham.y_tha_thang(luoi, o(khoi, huong), x, y);
        java.util.Set<Integer> cac_cot = new java.util.TreeSet<>();
        for (int[] c : o(khoi, huong)) {
            cac_cot.add(x + c[0]);
        }
        b.vet_roi(cac_cot.stream().mapToInt(Integer::intValue).toArray(), Math.max(0, tu), y + 2);
        b.tha_thang();
        return y - tu;
    }

    @Override
    public void khi_tha_thang(int so_o) {
        diem += 2L * so_o;
        g.dat_diem(diem);
    }

    @Override
    public void khi_roi_nhanh(int so_o) {
        diem += so_o;
        g.dat_diem(diem);
    }

    @Override
    public void khoa() {
        int[][] cac_o = new int[4][];
        int k = 0;
        for (int[] c : o(khoi, huong)) {
            if (y + c[1] >= 0) {
                luoi[y + c[1]][x + c[0]] = khoi;
            }
            cac_o[k++] = new int[]{y + c[1], x + c[0]};
        }
        b.sang_o(cac_o);
        List<Integer> day = new ArrayList<>();
        for (int r = 0; r < hang; r++) {
            if (new String(luoi[r]).indexOf('.') < 0) {
                day.add(r);
            }
        }
        da_giu = false;
        if (day.isEmpty()) {
            sinh(lay_tu_tui());
            return;
        }
        ve_khong_khoi();
        b.nhay_hang(day.stream().mapToInt(Integer::intValue).toArray(), () -> {
            for (int r : day) {
                for (int rr = r; rr > 0; rr--) {
                    luoi[rr] = luoi[rr - 1].clone();
                }
                java.util.Arrays.fill(luoi[0], '.');
            }
            so_hang += day.size();
            long them = new long[]{0, 100, 300, 500, 800}[day.size()];
            diem += them;
            g.dat_diem(diem);
            g.dat_hang(so_hang);
            String[] ten = {"", "SINGLE", "DOUBLE", "TRIPLE", "TETRIS!"};
            b.them_chu(ten[day.size()], "+" + game.dinh_dang(them));
            if (day.size() == 4) {
                b.tetris();
            }
            sinh(lay_tu_tui());
        });
    }
    private void ve_khong_khoi() {
        String[] hien = new String[hang];
        for (int r = 0; r < hang; r++) {
            hien[r] = new String(luoi[r]);
        }
        b.dat_luoi(hien);
    }

    @Override
    public void giu() {
        if (da_giu) {
            return;
        }
        da_giu = true;
        char cu = giu_khoi;
        giu_khoi = khoi;
        g.dat_giu(giu_khoi, true);
        sinh(cu == 0 ? lay_tu_tui() : cu);
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String[] chon = {"Chơi thử điều khiển", "Xem hiệu ứng"};
            int c = javax.swing.JOptionPane.showOptionDialog(null, "Chọn chế độ thử", "test",
                    javax.swing.JOptionPane.DEFAULT_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE, null, chon, chon[0]);
            if (c < 0) {
                System.exit(0);
            }
            f = new app();
            f.setVisible(true);
            if (c == 1) {
                sau(800, test::xem_hieu_ung);
            } else {
                choi_thu();
            }
        });
    }
    private static void choi_thu() {
        test ban = new test(f.choi);
        ban.dk = new controller(ban);
        f.choi.gan_dieu_khien(ban.dk);
        f.ap_dung_cai_dat();
        Timer roi = new Timer(800, e -> {
            if (f.choi.isShowing() && !f.choi.co_hop() && !ban.b.dang_chay_hieu_ung()) {
                ban.di_chuyen(0, 1);
            }
        });
        sau(600, () -> {
            f.mo_man(app.man_choi);
            ban.sinh(ban.lay_tu_tui());
            ban.dk.bat_dau();
            roi.start();
        });
    }
    private static final String[] ban_dau = {
        "..........", "..........", "..........", "..........", "..........", "..........",
        "..........", "..........", "..........", "..........", "..........", "..........",
        "..........", "..........", "J.........", "JJJ.......", "ZZ.LL...OO", "SZZLII.IOO",
        "SSOO.LLLJJ", "ISOOZZLTTJ"};
    private static final String[] co_khoi = {
        "..........", "....TTT...", ".....T....", "..........", "..........", "..........",
        "..........", "..........", "..........", "..........", "..........", "..........",
        "..........", "..........", "J.........", "JJJ...ggg.", "ZZ.LL..gOO", "SZZLII.IOO",
        "SSOO.LLLJJ", "ISOOZZLTTJ"};
    private static final String[] sap_tetris = {
        "..........", "..........", "..........", "..........", "..........", "..........",
        "..........", "..........", "..........", "..........", "..........", "..........",
        "..........", "..........", "..........", "..........", "IJJLLOOTTS", "IJLLZZOOTS",
        "IJSSZZLLOO", "IJSZZLLTTO"};
    private static final String[] cao = {
        "..........", "..........", "....T.....", "...TTT..O.", "J..SS..OO.", "JJSS.ZZ.LL",
        "ZZ.LL.ZZIL", "SZZLII.IOO", "SSOO.LLLJJ", "ISOOZZLTTJ", "J.ZZ.OO.LL", "JJJZZOOLL.",
        "ZZ.LL..LOO", "SZZLII.IOO", "SSOO.LLLJJ", "ISOOZZLTTJ", "JJJ.ZZOOTT", "ZZ.LL..TOO",
        "SZZLII.IOO", "ISOOZZLTTJ"};

    private static app f;

    private static void sau(int ms, Runnable viec) {
        Timer t = new Timer(ms, e -> viec.run());
        t.setRepeats(false);
        t.start();
    }
    private static void xem_hieu_ung() {
        f.mo_man(app.man_choi);
        game g = f.choi;
        board b = g.gieng();
        g.dat_ky_luc("184.200");
        b.dem_nguoc(() -> {
            b.dat_luoi(co_khoi);
            g.dat_tiep_theo('L', 'S', 'O');
            g.dat_giu('I', false);
            g.dat_diem(1200L);
            g.dat_level(7, 4);
            g.dat_hang(66);
            g.dat_thoi_gian("08:42");
            sau(1200, () -> {
                b.vet_roi(new int[]{4, 5, 6}, 1, 15);
                b.dat_luoi(ban_dau);
                b.sang_o(new int[][]{{15, 6}, {15, 7}, {15, 8}, {16, 7}});
                b.tha_thang();
                g.dat_diem(1230L);
            });
            sau(2600, () -> {
                b.dat_luoi(sap_tetris);
                b.nhay_hang(new int[]{16, 17, 18, 19}, () -> {
                    b.dat_luoi(new String[0]);
                    b.them_chu("TETRIS!", "+5.600");
                    b.tetris();
                    g.dat_diem(6830L);
                    g.dat_hang(70);
                    g.dat_chuoi(3, true);
                    sau(900, () -> {
                        b.len_level(8);
                        g.dat_level(8, 10);
                    });
                });
            });
            sau(6000, () -> {
                b.dat_luoi(cao);
                b.dat_nguy_hiem(true);
            });
            sau(9500, () -> {
                b.dat_nguy_hiem(false);
                b.khi_thua(() -> sau(400, () -> g.mo_game_over(1, 8, 70, 1, 0, 6830, "")));
            });
        });
    }
}