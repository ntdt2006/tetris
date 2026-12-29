package tetris.core.rule;

/**
 * M04 - Vòng lặp và trạng thái của một ván (không phụ thuộc giao diện).
 * Luồng: bat_dau → (đếm ngược) → vao_choi → dang_choi ⇄ tam_dung → ket_thuc.
 * Lo việc sinh khối, rơi, khóa khối, xóa hàng, giữ khối (mỗi khối 1 lần), lên level, tính thời gian chơi và hạng top 10.
 * M02 gắn vào bằng dat_ban_choi(ban_choi), M05 gắn vào bằng dat_bang_diem(bang_diem).
 */
public class loop {
    /**
     * Trạng thái của một ván.
     */
    public enum trang_thai { san_sang, dang_choi, tam_dung, ket_thuc }

    /**
     * M02 viết lớp implements loop.ban_choi rồi gọi van.dat_ban_choi(...).
     * sinh_khoi trả về false khi khối mới không đặt được (thua).
     * xoa_hang xóa các hàng đầy rồi gọi xong.accept(số hàng đã xóa).
     */
    public interface ban_choi {
        void lam_moi();

        boolean sinh_khoi();

        char loai_khoi();

        int huong();

        int y();

        boolean di_chuyen(int dx, int dy);

        boolean xoay(int huong_moi, int dx, int dy);

        boolean cham_day();

        int tha_thang();

        void khoa();

        void xoa_hang(java.util.function.IntConsumer xong);

        void giu();

        char khoi_giu();

        char[] tiep_theo();
    }

    /**
     * M05 viết lớp implements loop.bang_diem rồi gọi van.dat_bang_diem(...).
     * toc_do_ms: thời gian (ms) giữa 2 lần khối rơi một ô ở level hiện tại.
     */
    public interface bang_diem {
        void lam_moi(int level_dau);

        void khi_xoa_hang(int so_hang);

        void khi_roi_nhanh(int so_o);

        void khi_tha_thang(int so_o);

        long diem();

        int level();

        int hang();

        int con_thieu();

        int so_tetris();

        int combo();

        boolean b2b();

        int toc_do_ms();
    }

    /**
     * Các sự kiện loop báo ra ngoài; ctrl_game nhận để cập nhật màn chơi.
     */
    public interface nghe {
        void khi_doi_diem();

        void khi_doi_hang_cho();

        void khi_khoi_moi();

        void khi_len_level(int level);

        void khi_ket_thuc();

        default void khi_xoa_hang(int so_hang) {
        }
    }

    public static final int[] level_dau = {1, 3, 6};
    public static final int toc_do_mac_dinh = 800;
    public static final int so_top = 10;

    private final nghe nghe;
    private ban_choi ban;
    private bang_diem diem;
    private trang_thai trang = trang_thai.san_sang;
    private int do_kho = 1;
    private boolean da_giu;
    private long choi_tu, da_choi;

    public loop(nghe nghe) {
        this.nghe = nghe;
    }

    public void dat_ban_choi(ban_choi ban) {
        this.ban = ban;
    }

    public void dat_bang_diem(bang_diem diem) {
        this.diem = diem;
    }

    public void dat_do_kho(int do_kho) {
        this.do_kho = Math.max(0, Math.min(level_dau.length - 1, do_kho));
    }

    public int do_kho() {
        return do_kho;
    }

    public ban_choi ban() {
        return ban;
    }

    public bang_diem diem() {
        return diem;
    }

    public trang_thai trang_thai() {
        return trang;
    }

    public boolean dang_choi() {
        return trang == trang_thai.dang_choi;
    }

    public boolean da_giu() {
        return da_giu;
    }

    public int toc_do_ms() {
        return diem == null ? toc_do_mac_dinh : diem.toc_do_ms();
    }

    public long thoi_gian_ms() {
        return da_choi + (dang_choi() ? System.currentTimeMillis() - choi_tu : 0);
    }

    public void bat_dau() {
        trang = trang_thai.san_sang;
        da_giu = false;
        da_choi = 0;
        if (ban != null) ban.lam_moi();
        if (diem != null) diem.lam_moi(level_dau[do_kho]);
        nghe.khi_doi_diem();
    }

    public boolean vao_choi() {
        if (trang != trang_thai.san_sang) return false;
        trang = trang_thai.dang_choi;
        choi_tu = System.currentTimeMillis();
        khoi_tiep();
        return true;
    }

    public boolean tam_dung() {
        if (!dang_choi()) return false;
        da_choi += System.currentTimeMillis() - choi_tu;
        trang = trang_thai.tam_dung;
        return true;
    }

    public boolean tiep_tuc() {
        if (trang != trang_thai.tam_dung) return false;
        trang = trang_thai.dang_choi;
        choi_tu = System.currentTimeMillis();
        return true;
    }

    public void dung_het() {
        if (dang_choi()) da_choi += System.currentTimeMillis() - choi_tu;
        trang = trang_thai.san_sang;
    }

    public void roi() {
        if (dang_choi() && ban != null && !ban.cham_day()) ban.di_chuyen(0, 1);
    }

    public void khi_roi_nhanh(int so_o) {
        if (diem == null) return;
        diem.khi_roi_nhanh(so_o);
        nghe.khi_doi_diem();
    }

    public void khi_tha_thang(int so_o) {
        if (diem == null) return;
        diem.khi_tha_thang(so_o);
        nghe.khi_doi_diem();
    }

    public void khoa() {
        if (ban == null || !dang_choi()) return;
        ban.khoa();
        ban.xoa_hang(so_hang -> {
            if (so_hang > 0) nghe.khi_xoa_hang(so_hang);
            if (diem != null) {
                int level_cu = diem.level();
                diem.khi_xoa_hang(so_hang);
                nghe.khi_doi_diem();
                if (diem.level() > level_cu) nghe.khi_len_level(diem.level());
            }
            if (dang_choi()) khoi_tiep();
        });
    }

    public void giu() {
        if (ban == null || da_giu || !dang_choi()) return;
        ban.giu();
        da_giu = true;
        if (ban.loai_khoi() == 0) {
            ket_thuc();
            return;
        }
        nghe.khi_khoi_moi();
        nghe.khi_doi_hang_cho();
    }

    private void khoi_tiep() {
        if (ban == null) return;
        da_giu = false;
        if (!ban.sinh_khoi()) {
            ket_thuc();
            return;
        }
        nghe.khi_khoi_moi();
        nghe.khi_doi_hang_cho();
    }

    private void ket_thuc() {
        da_choi += System.currentTimeMillis() - choi_tu;
        trang = trang_thai.ket_thuc;
        nghe.khi_ket_thuc();
    }

    public static int hang_xep(long diem, long[] diem_top) {
        for (int k = 0; k < diem_top.length; k++) {
            if (diem > diem_top[k]) {
                return k + 1;
            }
        }
        return diem_top.length < so_top && diem > 0 ? diem_top.length + 1 : 0;
    }

    public static long con_thieu(long diem, long[] diem_top) {
        if (hang_xep(diem, diem_top) > 0) {
            return 0;
        }
        return diem_top.length == 0 ? 1 : Math.max(0, diem_top[diem_top.length - 1] - diem + 1);
    }
}
