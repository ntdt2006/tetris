package tetris.core.model;

import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import javax.swing.Timer;
import tetris.core.rule.loop;
import tetris.core.rule.va_cham;
import tetris.ui.component.board;

/** M02 - Bàn 20 × 10, túi bảy khối, khối giữ, va chạm và bóng khối. Chạy trên EDT cùng M04. */
public final class ban_choi implements loop.ban_choi {
    private static final int hang = 20, cot = 10;
    private static final int nhip_cho_xoa_ms = 25;
    private static final char trong = '.', bong = 'g';
    private static final String cac_loai = "IOTSZJL";
    private static final String[] ten_xoa = {"", "SINGLE", "DOUBLE", "TRIPLE", "TETRIS!"};
    private static final Map<Character, int[][][]> hinh = Map.of(
            'I', cac_huong(4, new int[][]{{0, 1}, {1, 1}, {2, 1}, {3, 1}}),
            'O', cac_huong(0, new int[][]{{1, 0}, {2, 0}, {1, 1}, {2, 1}}),
            'T', cac_huong(3, new int[][]{{1, 0}, {0, 1}, {1, 1}, {2, 1}}),
            'S', cac_huong(3, new int[][]{{1, 0}, {2, 0}, {0, 1}, {1, 1}}),
            'Z', cac_huong(3, new int[][]{{0, 0}, {1, 0}, {1, 1}, {2, 1}}),
            'J', cac_huong(3, new int[][]{{0, 0}, {0, 1}, {1, 1}, {2, 1}}),
            'L', cac_huong(3, new int[][]{{2, 0}, {0, 1}, {1, 1}, {2, 1}}));

    private final board hinh_ban;
    private final BooleanSupplier hien_bong;
    private final Supplier<loop.trang_thai> trang_van;
    private final Random ngau_nhien;
    private char[][] luoi;
    private String tui;
    private khoi khoi_roi;
    private char khoi_da_giu;
    private Object lan_xoa;
    private Timer doi_xoa;
    private boolean het_cho;

    private record khoi(char loai, int x, int y, int huong) {
        int[][] cac_o() {
            return hinh.get(loai)[huong];
        }
    }

    public ban_choi(board hinh_ban, BooleanSupplier hien_bong) {
        this(hinh_ban, hien_bong, new Random());
    }

    public ban_choi(board hinh_ban, BooleanSupplier hien_bong, Supplier<loop.trang_thai> trang_van) {
        this(hinh_ban, hien_bong, trang_van, new Random());
    }

    ban_choi(board hinh_ban, BooleanSupplier hien_bong, Random ngau_nhien) {
        this(hinh_ban, hien_bong, () -> loop.trang_thai.dang_choi, ngau_nhien);
    }

    ban_choi(board hinh_ban, BooleanSupplier hien_bong, Supplier<loop.trang_thai> trang_van, Random ngau_nhien) {
        this.hinh_ban = Objects.requireNonNull(hinh_ban);
        this.hien_bong = Objects.requireNonNull(hien_bong);
        this.trang_van = Objects.requireNonNull(trang_van);
        this.ngau_nhien = Objects.requireNonNull(ngau_nhien);
        lam_moi();
    }

    @Override
    public void lam_moi() {
        dung_cho_xoa();
        luoi = luoi_trong();
        tui = "";
        khoi_roi = null;
        khoi_da_giu = 0;
        lan_xoa = null;
        het_cho = false;
        hien_lai();
    }

    @Override
    public boolean sinh_khoi() {
        if (het_cho) {
            return false;
        }
        bo_sung_tui();
        char loai = tui.charAt(0);
        tui = tui.substring(1);
        return sinh(loai);
    }

    @Override
    public char loai_khoi() {
        return khoi_roi == null ? 0 : khoi_roi.loai();
    }

    @Override
    public int huong() {
        return khoi_roi == null ? 0 : khoi_roi.huong();
    }

    @Override
    public int y() {
        return khoi_roi == null ? 0 : khoi_roi.y();
    }

    @Override
    public boolean di_chuyen(int dx, int dy) {
        return thu_dat(huong(), dx, dy);
    }

    @Override
    public boolean xoay(int huong_moi, int dx, int dy) {
        return huong_moi >= 0 && huong_moi < 4 && thu_dat(huong_moi, dx, dy);
    }

    @Override
    public boolean cham_day() {
        return khoi_roi == null || va_cham.cham_day(luoi, khoi_roi.cac_o(), khoi_roi.x(), khoi_roi.y());
    }

    @Override
    public int tha_thang() {
        if (khoi_roi == null) {
            return 0;
        }
        khoi truoc = khoi_roi;
        int day = y_day(truoc);
        khoi_roi = new khoi(truoc.loai(), truoc.x(), day, truoc.huong());
        int[] cac_cot = Arrays.stream(truoc.cac_o()).mapToInt(o -> truoc.x() + o[0]).distinct().sorted().toArray();
        int hang_cuoi = day + Arrays.stream(truoc.cac_o()).mapToInt(o -> o[1]).max().orElse(0);
        hinh_ban.vet_roi(cac_cot, Math.max(0, truoc.y()), hang_cuoi);
        hinh_ban.tha_thang();
        hien_lai();
        return day - truoc.y();
    }

    @Override
    public void khoa() {
        if (khoi_roi == null) {
            return;
        }
        khoi dang_khoa = khoi_roi;
        int[][] o_khoa = dang_khoa.cac_o();
        int[][] o_hien = Arrays.stream(o_khoa)
                .map(o -> new int[]{dang_khoa.y() + o[1], dang_khoa.x() + o[0]})
                .filter(o -> o[0] >= 0)
                .toArray(int[][]::new);
        char[][] da_khoa = sao_luoi();
        for (int[] o : o_hien) {
            da_khoa[o[0]][o[1]] = dang_khoa.loai();
        }
        luoi = da_khoa;
        khoi_roi = null;
        het_cho = o_hien.length < o_khoa.length;
        hinh_ban.sang_o(o_hien);
        hien_lai();
    }

    @Override
    public void xoa_hang(IntConsumer xong) {
        Objects.requireNonNull(xong);
        if (lan_xoa != null) {
            return;
        }
        int[] day = IntStream.range(0, hang).filter(r -> hang_day(luoi[r])).toArray();
        if (day.length == 0) {
            xong.accept(0);
            return;
        }
        Object dang_xoa = new Object();
        lan_xoa = dang_xoa;
        hinh_ban.nhay_hang(day, () -> sau_khi_nhay(dang_xoa, day.length, xong));
    }

    @Override
    public void giu() {
        if (khoi_roi == null) {
            return;
        }
        char cu = khoi_da_giu;
        khoi_da_giu = khoi_roi.loai();
        if (cu == 0) {
            sinh_khoi();
        } else {
            sinh(cu);
        }
    }

    @Override
    public char khoi_giu() {
        return khoi_da_giu;
    }

    @Override
    public char[] tiep_theo() {
        bo_sung_tui();
        return tui.substring(0, 3).toCharArray();
    }

    /** Cập nhật lưới hiển thị sau khi người chơi đổi cài đặt bóng khối. */
    public void hien_lai() {
        char[][] hien = sao_luoi();
        if (khoi_roi != null) {
            if (hien_bong.getAsBoolean()) {
                ve_khoi(hien, khoi_roi, y_day(khoi_roi), bong);
            }
            ve_khoi(hien, khoi_roi, khoi_roi.y(), khoi_roi.loai());
        }
        hinh_ban.dat_luoi(Arrays.stream(hien).map(String::new).toArray(String[]::new));
    }

    private boolean sinh(char loai) {
        khoi moi = new khoi(loai, 3, loai == 'I' ? -1 : 0, 0);
        het_cho = !dat_duoc(moi);
        khoi_roi = het_cho ? null : moi;
        hien_lai();
        return !het_cho;
    }

    private void bo_sung_tui() {
        if (tui.length() >= 4) {
            return;
        }
        char[] moi = cac_loai.toCharArray();
        for (int i = moi.length - 1; i > 0; i--) {
            int chon = ngau_nhien.nextInt(i + 1);
            char tam = moi[chon];
            moi[chon] = moi[i];
            moi[i] = tam;
        }
        tui += new String(moi);
    }

    private boolean thu_dat(int huong, int dx, int dy) {
        if (khoi_roi == null) {
            return false;
        }
        long x = (long) khoi_roi.x() + dx;
        long y = (long) khoi_roi.y() + dy;
        if (x < -3 || x >= cot || y < -4 || y >= hang) {
            return false;
        }
        khoi moi = new khoi(khoi_roi.loai(), (int) x, (int) y, huong);
        if (!dat_duoc(moi)) {
            return false;
        }
        khoi_roi = moi;
        hien_lai();
        return true;
    }

    private boolean dat_duoc(khoi k) {
        return va_cham.dat_duoc(luoi, k.cac_o(), k.x(), k.y());
    }

    private int y_day(khoi k) {
        return va_cham.y_tha_thang(luoi, k.cac_o(), k.x(), k.y());
    }

    private void sau_khi_nhay(Object dang_xoa, int so_hang, IntConsumer xong) {
        if (lan_xoa != dang_xoa) {
            return;
        }
        loop.trang_thai trang = trang_van.get();
        if (trang == loop.trang_thai.tam_dung) {
            if (doi_xoa == null) {
                // M04 chỉ sinh khối tiếp theo khi nhận kết quả xóa trong lúc đang chơi.
                doi_xoa = new Timer(nhip_cho_xoa_ms, e -> sau_khi_nhay(dang_xoa, so_hang, xong));
                doi_xoa.start();
            }
            return;
        }
        dung_cho_xoa();
        if (trang == loop.trang_thai.dang_choi) {
            xong_xoa_hang(so_hang, xong);
        } else {
            lan_xoa = null;
        }
    }

    private void dung_cho_xoa() {
        if (doi_xoa != null) {
            doi_xoa.stop();
            doi_xoa = null;
        }
    }

    private void xong_xoa_hang(int so_hang, IntConsumer xong) {
        char[][] da_xoa = luoi_trong();
        int dich = hang - 1;
        for (int r = hang - 1; r >= 0; r--) {
            if (!hang_day(luoi[r])) {
                da_xoa[dich--] = luoi[r];
            }
        }
        luoi = da_xoa;
        lan_xoa = null;
        if (so_hang < ten_xoa.length) {
            hinh_ban.them_chu(ten_xoa[so_hang], null);
        }
        if (so_hang == 4) {
            hinh_ban.tetris();
        }
        hien_lai();
        xong.accept(so_hang);
    }

    private static void ve_khoi(char[][] hien, khoi k, int y, char ky_hieu) {
        for (int[] o : k.cac_o()) {
            int r = y + o[1];
            if (r >= 0) {
                hien[r][k.x() + o[0]] = ky_hieu;
            }
        }
    }

    private char[][] sao_luoi() {
        return Arrays.stream(luoi).map(char[]::clone).toArray(char[][]::new);
    }

    private static char[][] luoi_trong() {
        char[][] rong = new char[hang][cot];
        for (char[] dong : rong) {
            Arrays.fill(dong, trong);
        }
        return rong;
    }

    private static boolean hang_day(char[] dong) {
        for (char o : dong) {
            if (o == trong) {
                return false;
            }
        }
        return true;
    }

    private static int[][][] cac_huong(int kich_thuoc, int[][] goc) {
        int[][][] ket_qua = new int[4][][];
        ket_qua[0] = goc;
        for (int i = 1; i < ket_qua.length; i++) {
            ket_qua[i] = kich_thuoc == 0 ? goc : Arrays.stream(ket_qua[i - 1])
                    .map(o -> new int[]{kich_thuoc - 1 - o[1], o[0]})
                    .toArray(int[][]::new);
        }
        return ket_qua;
    }
}
