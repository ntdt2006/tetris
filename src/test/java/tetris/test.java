package tetris;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import tetris.core.rule.loop;
import tetris.core.rule.va_cham;
import tetris.ui.screen.game;
import tetris.ui.component.board;

/**
 * Chạy thử (chỉ để kiểm tra, không nằm trong game): mở game với 3 chế độ —
 * chơi thử điều khiển, xem hiệu ứng ván chơi, xem hiệu ứng các màn.
 * Có bàn chơi tạm (thay M02) và bảng điểm tạm (thay M05) để chạy thử M04 khi chưa có 2 module đó.
 * Dữ liệu mẫu chỉ được đặt trong file này.
 */
public class test implements loop.ban_choi {
    private static final int cot = 10, hang = 20;
    private static final String loai = "IOTSZJL";

    private final char[][] luoi = new char[hang][cot];
    private final List<Character> tui = new ArrayList<>();
    private final board b;
    private char khoi, giu_khoi;
    private int x, y, huong;

    test(game g) {
        this.b = g.gieng();
        lam_moi();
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

    private void bo_sung_tui() {
        while (tui.size() < 4) {
            List<Character> moi = new ArrayList<>();
            for (char c : loai.toCharArray()) {
                moi.add(c);
            }
            Collections.shuffle(moi);
            tui.addAll(moi);
        }
    }

    private boolean sinh(char k) {
        khoi = k;
        huong = 0;
        x = 3;
        y = k == 'I' ? -1 : 0;
        if (!va_cham.dat_duoc(luoi, o(khoi, huong), x, y)) {
            khoi = 0;
            ve();
            return false;
        }
        ve();
        return true;
    }

    private void ve() {
        String[] hien = new String[hang];
        char[][] tam = new char[hang][];
        for (int r = 0; r < hang; r++) {
            tam[r] = luoi[r].clone();
        }
        if (khoi != 0) {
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
        }
        for (int r = 0; r < hang; r++) {
            hien[r] = new String(tam[r]);
        }
        b.dat_luoi(hien);
    }

    @Override
    public void lam_moi() {
        for (char[] r : luoi) {
            java.util.Arrays.fill(r, '.');
        }
        tui.clear();
        khoi = 0;
        giu_khoi = 0;
        ve();
    }

    @Override
    public boolean sinh_khoi() {
        bo_sung_tui();
        return sinh(tui.remove(0));
    }

    @Override
    public char khoi_giu() {
        return giu_khoi;
    }

    @Override
    public char[] tiep_theo() {
        bo_sung_tui();
        return new char[]{tui.get(0), tui.get(1), tui.get(2)};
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
        if (khoi == 0 || !va_cham.dat_duoc(luoi, o(khoi, huong), x + dx, y + dy)) {
            return false;
        }
        x += dx;
        y += dy;
        ve();
        return true;
    }

    @Override
    public boolean xoay(int huong_moi, int dx, int dy) {
        if (khoi == 0 || !va_cham.dat_duoc(luoi, o(khoi, huong_moi), x + dx, y + dy)) {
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
        return khoi == 0 || va_cham.cham_day(luoi, o(khoi, huong), x, y);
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
    public void khoa() {
        int[][] cac_o = new int[4][];
        int k = 0;
        for (int[] c : o(khoi, huong)) {
            if (y + c[1] >= 0) {
                luoi[y + c[1]][x + c[0]] = khoi;
            }
            cac_o[k++] = new int[]{y + c[1], x + c[0]};
        }
        khoi = 0;
        b.sang_o(cac_o);
        ve();
    }

    @Override
    public void xoa_hang(java.util.function.IntConsumer xong) {
        List<Integer> day = new ArrayList<>();
        for (int r = 0; r < hang; r++) {
            if (new String(luoi[r]).indexOf('.') < 0) {
                day.add(r);
            }
        }
        if (day.isEmpty()) {
            xong.accept(0);
            return;
        }
        b.nhay_hang(day.stream().mapToInt(Integer::intValue).toArray(), () -> {
            for (int r : day) {
                for (int rr = r; rr > 0; rr--) {
                    luoi[rr] = luoi[rr - 1].clone();
                }
                java.util.Arrays.fill(luoi[0], '.');
            }
            String[] ten = {"", "SINGLE", "DOUBLE", "TRIPLE", "TETRIS!"};
            b.them_chu(ten[day.size()], null);
            if (day.size() == 4) {
                b.tetris();
            }
            ve();
            xong.accept(day.size());
        });
    }

    @Override
    public void giu() {
        char cu = giu_khoi;
        giu_khoi = khoi;
        if (cu == 0) {
            sinh_khoi();
        } else {
            sinh(cu);
        }
    }

    static class diem_tam implements loop.bang_diem {
        private long diem;
        private int level_dau = 1, hang_da_xoa, so_tetris, combo = -1;
        private boolean b2b;

        @Override
        public void lam_moi(int level_dau) {
            this.level_dau = level_dau;
            diem = 0;
            hang_da_xoa = 0;
            so_tetris = 0;
            combo = -1;
            b2b = false;
        }

        @Override
        public void khi_xoa_hang(int so_hang) {
            if (so_hang == 0) {
                combo = -1;
                return;
            }
            combo++;
            long co_ban = new long[]{0, 100, 300, 500, 800}[so_hang] * level();
            if (so_hang == 4 && b2b) {
                co_ban = co_ban * 3 / 2;
            }
            b2b = so_hang == 4;
            if (so_hang == 4) {
                so_tetris++;
            }
            diem += co_ban + 50L * Math.max(0, combo) * level();
            hang_da_xoa += so_hang;
        }

        @Override
        public void khi_roi_nhanh(int so_o) {
            diem += so_o;
        }

        @Override
        public void khi_tha_thang(int so_o) {
            diem += 2L * so_o;
        }

        @Override
        public long diem() {
            return diem;
        }

        @Override
        public int level() {
            return level_dau + hang_da_xoa / 10;
        }

        @Override
        public int hang() {
            return hang_da_xoa;
        }

        @Override
        public int con_thieu() {
            return 10 - hang_da_xoa % 10;
        }

        @Override
        public int so_tetris() {
            return so_tetris;
        }

        @Override
        public int combo() {
            return Math.max(0, combo);
        }

        @Override
        public boolean b2b() {
            return b2b;
        }

        @Override
        public int toc_do_ms() {
            return Math.max(100, 800 - 70 * (level() - 1));
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String[] chon = {"Chơi thử điều khiển", "Hiệu ứng ván chơi", "Hiệu ứng các màn"};
            int c = javax.swing.JOptionPane.showOptionDialog(null, "Chọn chế độ thử", "test",
                    javax.swing.JOptionPane.DEFAULT_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE, null, chon, chon[0]);
            if (c < 0) {
                System.exit(0);
            }
            f = new app();
            f.setVisible(true);
            if (c == 1) {
                sau(800, test::xem_hieu_ung);
            } else if (c == 2) {
                sau(800, test::xem_cac_man);
            } else {
                choi_thu();
            }
        });
    }

    private static void choi_thu() {
        f.dk.choi.van.dat_ban_choi(new test(f.choi));
        f.dk.choi.van.dat_bang_diem(new diem_tam());
        sau(600, () -> f.dk.mo_man(app.man_choi));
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
        f.dk.mo_man(app.man_choi);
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

    private static final String[][] bang_mau = {
        {"thuy", "186.500", "9", "85", "hôm nay"}, {"Minh", "184.200", "9", "80", "18/12"},
        {"ntdt", "158.500", "8", "70", "17/12"}, {"An", "133.000", "8", "74", "16/12"},
        {"Bình", "91.500", "6", "52", "15/12"}, {"Chi", "76.000", "6", "48", "14/12"},
        {"Dũng", "62.000", "5", "41", "13/12"}};

    private static int t;

    private static void bam(javax.swing.JComponent man, String phim) {
        javax.swing.Action a = man.getActionMap().get(man.getClass().getSimpleName() + ":" + phim);
        if (a != null) {
            a.actionPerformed(null);
        }
    }

    private static void roi(int ms, Runnable viec) {
        t += ms;
        sau(t, viec);
    }

    private static void go(String chu) {
        for (char c : chu.toCharArray()) {
            roi(120, () -> f.choi.game_over.go_chu(c));
        }
    }

    private static void xem_cac_man() {
        t = 0;
        roi(2600, () -> bam(f.menu, "DOWN"));
        roi(500, () -> bam(f.menu, "DOWN"));
        roi(700, () -> bam(f.menu, "ENTER"));
        roi(4800, () -> bam(f.huong_dan, "ESCAPE"));

        roi(1800, () -> bam(f.menu, "DOWN"));
        roi(700, () -> bam(f.menu, "ENTER"));
        roi(1300, () -> bam(f.cai_dat, "DOWN"));
        roi(400, () -> bam(f.cai_dat, "DOWN"));
        roi(500, () -> bam(f.cai_dat, "RIGHT"));
        roi(600, () -> bam(f.cai_dat, "RIGHT"));
        roi(600, () -> bam(f.cai_dat, "DOWN"));
        roi(400, () -> bam(f.cai_dat, "DOWN"));
        roi(500, () -> bam(f.cai_dat, "LEFT"));
        roi(600, () -> bam(f.cai_dat, "ESCAPE"));

        roi(1800, () -> f.dk.mo_xep_hang(2));
        roi(900, () -> f.xep_hang.dat_danh_sach(bang_mau, 2));
        roi(3800, () -> bam(f.xep_hang, "DELETE"));
        roi(900, () -> bam(f.xep_hang, "DOWN"));
        roi(700, () -> bam(f.xep_hang, "ENTER"));
        roi(2600, () -> bam(f.xep_hang, "ESCAPE"));

        roi(1500, () -> {
            f.dk.mo_man(app.man_choi);
            f.choi.dat_ky_luc("1.000");
        });
        roi(1200, () -> f.choi.dat_diem(800L));
        roi(900, () -> f.choi.dat_diem(1500L));
        roi(1200, () -> f.choi.dat_chuoi(1, false));
        roi(700, () -> f.choi.dat_chuoi(2, true));
        roi(1000, () -> bam(f.choi, "P"));
        roi(900, () -> bam(f.choi, "DOWN"));
        roi(400, () -> bam(f.choi, "DOWN"));
        roi(700, () -> bam(f.choi, "P"));
        roi(700, () -> bam(f.choi, "ESCAPE"));
        roi(900, () -> bam(f.choi, "DOWN"));
        roi(400, () -> bam(f.choi, "DOWN"));
        roi(700, () -> bam(f.choi, "ESCAPE"));
        roi(700, () -> {
            f.choi.dong_hop();
            f.choi.mo_game_over(3, 8, 70, 2, 0, 0, "");
        });
        roi(1600, () -> bam(f.choi, "ENTER"));
        roi(400, () -> { });
        go("nhom16_tetris");
        roi(900, () -> bam(f.choi, "BACK_SPACE"));
        roi(1500, () -> bam(f.choi, "ESCAPE"));

        roi(2600, () -> bam(f.menu, "ESCAPE"));
        roi(1000, () -> bam(f.menu, "DOWN"));
        roi(900, () -> bam(f.menu, "ESCAPE"));
    }
}
