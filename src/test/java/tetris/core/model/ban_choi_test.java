package tetris.core.model;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import javax.swing.SwingUtilities;
import tetris.core.rule.loop;
import tetris.ui.component.board;

/** Kiểm thử M02 độc lập với cửa sổ game và SQL Server. */
public final class ban_choi_test {
    private ban_choi_test() {
    }

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            sinh_va_giu_khoi();
            di_chuyen_xoay_va_tha();
            xoa_hang_va_lam_moi();
            chan_sinh_khoi();
            khoa_o_tren_dinh();
        });
        tam_dung_khi_xoa_hang();
        huy_van_khi_dang_cho_xoa();
        System.out.println("M02: đạt các kiểm tra bàn chơi");
    }

    private static void sinh_va_giu_khoi() {
        board_thu hinh = new board_thu();
        ban_choi ban = ban_choi_co_dinh(hinh, true);
        kiem(ban.loai_khoi() == 0 && ban.khoi_giu() == 0, "bàn mới không có khối");
        kiem(Arrays.equals(ban.tiep_theo(), new char[]{'I', 'O', 'T'}), "xem trước ba khối đầu");
        char[] xem_truoc = ban.tiep_theo();
        xem_truoc[0] = 'Z';
        kiem(ban.sinh_khoi() && ban.loai_khoi() == 'I', "bản sao hàng chờ độc lập");
        kiem(dem(hinh, 'I') == 4 && dem(hinh, 'g') == 4, "khối đang rơi và bóng khối");
        ban.giu();
        kiem(ban.khoi_giu() == 'I' && ban.loai_khoi() == 'O', "giữ khối lần đầu lấy từ túi");
        ban.giu();
        kiem(ban.khoi_giu() == 'O' && ban.loai_khoi() == 'I', "đổi với khối đang giữ");
        kiem(Arrays.equals(ban.tiep_theo(), new char[]{'T', 'S', 'Z'}), "đổi khối giữ không lấy thêm khối");

        ban.lam_moi();
        Set<Character> loai_da_sinh = new HashSet<>();
        for (int i = 0; i < 7; i++) {
            kiem(ban.sinh_khoi() && loai_da_sinh.add(ban.loai_khoi()), "mỗi túi có đủ bảy loại");
        }
    }

    private static void di_chuyen_xoay_va_tha() {
        board_thu hinh = new board_thu();
        AtomicBoolean hien_bong = new AtomicBoolean();
        ban_choi ban = ban_choi_co_dinh(hinh, hien_bong::get);
        kiem(ban.cham_day() && ban.tha_thang() == 0, "bàn trống không thể thả");
        kiem(!ban.di_chuyen(1, 0) && !ban.xoay(1, 0, 0), "không điều khiển được bàn trống");
        ban.khoa();
        kiem(ban.sinh_khoi() && dem(hinh, 'g') == 0, "tắt bóng khối");
        hien_bong.set(true);
        ban.hien_lai();
        kiem(dem(hinh, 'g') == 4, "cập nhật bóng khối ngay khi đổi cài đặt");
        kiem(!ban.xoay(-1, 0, 0) && !ban.xoay(4, 0, 0), "chỉ có bốn hướng");
        kiem(ban.xoay(1, 0, 0) && ban.huong() == 1, "xoay khối I");
        kiem(ban.di_chuyen(-5, 1) && !ban.di_chuyen(-1, 0), "chặn biên trái");
        kiem(!ban.di_chuyen(Integer.MAX_VALUE, 0), "tọa độ quá lớn bị từ chối");
        kiem(ban.tha_thang() == 16 && ban.cham_day(), "thả khối tới đáy");
        kiem(Arrays.equals(hinh.cot_da_roi, new int[]{0}), "hiệu ứng thả đúng cột");
        kiem(!ban.di_chuyen(0, 1), "không đi xuyên đáy");
        ban.khoa();
        kiem(ban.loai_khoi() == 0 && dem(hinh, 'I') == 4, "khóa đúng bốn ô");
        ban.xoa_hang(n -> kiem(n == 0, "không báo xóa khi hàng chưa đầy"));
        kiem(ban.sinh_khoi() && ban.di_chuyen(-4, 0), "đặt O phía trên khối đã khóa");
        ban.tha_thang();
        kiem(ban.y() == 14, "va chạm với khối đã khóa");
    }

    private static void xoa_hang_va_lam_moi() {
        board_thu hinh = new board_thu();
        ban_choi ban = ban_choi_co_dinh(hinh, true);
        AtomicInteger da_xoa = new AtomicInteger(-1);
        xep_hai_hang(ban, da_xoa::set);
        kiem(Arrays.equals(hinh.hang_nhay, new int[]{18, 19}), "tìm đủ hai hàng đầy");
        kiem(da_xoa.get() == -1 && hinh.luoi_hien[19].indexOf('.') == -1, "đợi hiệu ứng trước khi xóa");
        hinh.xong_nhay.run();
        kiem(da_xoa.get() == 2 && "DOUBLE".equals(hinh.chu), "báo đúng số hàng xóa");
        kiem(hinh.luoi_hien[18].equals("..........") && hinh.luoi_hien[19].equals("JJZ...T..."),
                "hàng còn lại dồn xuống đúng vị trí");

        ban.lam_moi();
        da_xoa.set(-1);
        xep_hai_hang(ban, da_xoa::set);
        Runnable callback_cu = hinh.xong_nhay;
        ban.lam_moi();
        callback_cu.run();
        kiem(da_xoa.get() == -1, "hiệu ứng ván cũ không chạy lại sau khi làm mới");
        kiem(hinh.luoi_hien[19].equals(".........."), "làm mới xóa lưới");
        kiem(ban.khoi_giu() == 0 && ban.sinh_khoi() && ban.loai_khoi() == 'I', "làm mới túi và khối giữ");
    }

    private static void xep_hai_hang(ban_choi ban, IntConsumer xong) {
        for (int[] vi_tri : new int[][]{{0, 4}, {0, 7}, {0, 5}, {0, 2}, {1, 0}}) {
            dat_khoi(ban, vi_tri[0], vi_tri[1]);
            ban.xoa_hang(n -> kiem(n == 0, "chưa đủ hàng"));
        }
        dat_khoi(ban, 1, -1);
        ban.xoa_hang(xong);
    }

    private static void chan_sinh_khoi() {
        board_thu hinh = new board_thu();
        ban_choi ban = ban_choi_co_dinh(hinh, true);
        int so_khoi = 0;
        while (so_khoi < 20 && ban.sinh_khoi()) {
            ban.tha_thang();
            ban.khoa();
            ban.xoa_hang(n -> kiem(n == 0, "xếp giữa bàn không đủ hàng"));
            so_khoi++;
        }
        kiem(so_khoi > 0 && so_khoi < 20, "sinh khối thất bại khi đỉnh bị chắn");
        kiem(ban.loai_khoi() == 0 && dem(hinh, 'g') == 0, "vị trí bị chắn không tạo bóng");
    }

    private static void khoa_o_tren_dinh() {
        board_thu hinh = new board_thu();
        ban_choi ban = ban_choi_co_dinh(hinh, false);
        kiem(ban.sinh_khoi() && ban.xoay(1, 0, 0) && ban.y() == -1, "khối đứng có một ô trên đỉnh");
        ban.khoa();
        kiem(dem(hinh, 'I') == 3, "chỉ vẽ các ô bên trong bàn");
        kiem(!ban.sinh_khoi(), "khóa một phần ngoài đỉnh kết thúc ván");
    }

    private static void tam_dung_khi_xoa_hang() throws Exception {
        board_thu hinh = new board_thu();
        AtomicReference<loop.trang_thai> trang = new AtomicReference<>(loop.trang_thai.dang_choi);
        CountDownLatch hoan_tat = new CountDownLatch(1);
        AtomicInteger da_xoa = new AtomicInteger();

        SwingUtilities.invokeAndWait(() -> {
            ban_choi ban = ban_choi_co_dinh(hinh, () -> true, trang::get);
            xep_hai_hang(ban, n -> {
                kiem(SwingUtilities.isEventDispatchThread(), "báo xóa trên EDT");
                da_xoa.addAndGet(n);
                hoan_tat.countDown();
            });
            trang.set(loop.trang_thai.tam_dung);
            hinh.xong_nhay.run();
        });
        kiem(!hoan_tat.await(150, TimeUnit.MILLISECONDS), "không báo xóa khi tạm dừng");
        SwingUtilities.invokeAndWait(() -> trang.set(loop.trang_thai.dang_choi));
        kiem(hoan_tat.await(2, TimeUnit.SECONDS), "báo xóa khi chơi tiếp");
        SwingUtilities.invokeAndWait(hinh.xong_nhay);
        kiem(da_xoa.get() == 2, "chỉ báo xóa một lần khi chơi tiếp");
    }

    private static void huy_van_khi_dang_cho_xoa() throws Exception {
        for (boolean lam_moi : new boolean[]{false, true}) {
            AtomicReference<loop.trang_thai> trang = new AtomicReference<>(loop.trang_thai.dang_choi);
            CountDownLatch hoan_tat = new CountDownLatch(1);
            SwingUtilities.invokeAndWait(() -> {
                board_thu hinh = new board_thu();
                ban_choi ban = ban_choi_co_dinh(hinh, () -> true, trang::get);
                xep_hai_hang(ban, n -> hoan_tat.countDown());
                trang.set(loop.trang_thai.tam_dung);
                hinh.xong_nhay.run();
                if (lam_moi) {
                    ban.lam_moi();
                }
                trang.set(loop.trang_thai.san_sang);
            });
            kiem(!hoan_tat.await(150, TimeUnit.MILLISECONDS), "hủy ván cũ bỏ báo xóa đang chờ");
            SwingUtilities.invokeAndWait(() -> trang.set(loop.trang_thai.dang_choi));
            kiem(!hoan_tat.await(150, TimeUnit.MILLISECONDS), "báo xóa cũ không chạy trong ván mới");
        }
    }

    private static void dat_khoi(ban_choi ban, int huong, int x) {
        kiem(ban.sinh_khoi() && ban.xoay(huong, x - 3, 0), "đặt được khối theo kịch bản");
        ban.tha_thang();
        ban.khoa();
    }

    private static ban_choi ban_choi_co_dinh(board_thu hinh, boolean bong_khoi) {
        return ban_choi_co_dinh(hinh, () -> bong_khoi);
    }

    private static ban_choi ban_choi_co_dinh(board_thu hinh, BooleanSupplier bong_khoi) {
        return ban_choi_co_dinh(hinh, bong_khoi, () -> loop.trang_thai.dang_choi);
    }

    private static ban_choi ban_choi_co_dinh(board_thu hinh, BooleanSupplier bong_khoi,
            Supplier<loop.trang_thai> trang) {
        return new ban_choi(hinh, bong_khoi, trang, new Random(0) {
            @Override
            public int nextInt(int gioi_han) {
                return gioi_han - 1;
            }
        });
    }

    private static long dem(board_thu hinh, char loai) {
        return Arrays.stream(hinh.luoi_hien).flatMapToInt(String::chars).filter(c -> c == loai).count();
    }

    private static void kiem(boolean dung, String mo_ta) {
        if (!dung) {
            throw new AssertionError(mo_ta);
        }
    }

    private static final class board_thu extends board {
        private String[] luoi_hien;
        private int[] cot_da_roi;
        private int[] hang_nhay;
        private Runnable xong_nhay;
        private String chu;

        @Override
        public void dat_luoi(String[] luoi) {
            luoi_hien = luoi.clone();
        }

        @Override
        public void vet_roi(int[] cot, int tu, int den) {
            cot_da_roi = cot.clone();
        }

        @Override
        public void tha_thang() {
        }

        @Override
        public void sang_o(int[][] cac_o) {
        }

        @Override
        public void nhay_hang(int[] cac_hang, Runnable xong) {
            hang_nhay = cac_hang.clone();
            xong_nhay = xong;
        }

        @Override
        public void them_chu(String chu, String chu_phu) {
            this.chu = chu;
        }
    }
}
