package tetris.core.model;

import tetris.core.rule.loop;

/** M05 — Điểm, combo và tốc độ rơi của một ván. */
public final class bang_diem implements loop.bang_diem {
    private static final int[] DIEM_XOA_HANG = {0, 100, 300, 500, 800};
    private static final int SO_HANG_TETRIS = DIEM_XOA_HANG.length - 1;
    private static final int HANG_MOI_LEVEL = 10;
    private static final int DIEM_COMBO = 50;
    private static final int KHONG_COMBO = -1;
    private static final int GIAM_TOC_DO_MOI_LEVEL_MS = 70;
    private static final int THOI_GIAN_ROI_NHO_NHAT_MS = 100;

    private record trang_thai(long diem, int level_dau, int hang, int so_tetris,
                             int combo, int combo_lon_nhat, boolean b2b) {
        int level() {
            return level_dau + hang / HANG_MOI_LEVEL;
        }
    }

    private volatile trang_thai hien_tai = new trang_thai(0, 1, 0, 0, KHONG_COMBO, 0, false);

    @Override
    public synchronized void lam_moi(int level_dau) {
        if (level_dau < 1) {
            throw new IllegalArgumentException("Level bắt đầu phải từ 1 trở lên.");
        }
        hien_tai = new trang_thai(0, level_dau, 0, 0, KHONG_COMBO, 0, false);
    }

    @Override
    public synchronized void khi_xoa_hang(int so_hang) {
        if (so_hang < 0 || so_hang > SO_HANG_TETRIS) {
            throw new IllegalArgumentException("Số hàng xóa phải từ 0 đến 4.");
        }
        trang_thai cu = hien_tai;
        if (so_hang == 0) {
            hien_tai = new trang_thai(cu.diem(), cu.level_dau(), cu.hang(), cu.so_tetris(),
                    KHONG_COMBO, cu.combo_lon_nhat(), cu.b2b());
            return;
        }

        boolean tetris = so_hang == SO_HANG_TETRIS;
        int combo_moi = cu.combo() + 1;
        long diem_hang = (long) DIEM_XOA_HANG[so_hang] * cu.level();
        if (tetris && cu.b2b()) {
            diem_hang = diem_hang * 3 / 2;
        }
        long diem_combo = (long) DIEM_COMBO * combo_moi * cu.level();
        hien_tai = new trang_thai(cu.diem() + diem_hang + diem_combo, cu.level_dau(),
                cu.hang() + so_hang, cu.so_tetris() + (tetris ? 1 : 0),
                combo_moi, Math.max(cu.combo_lon_nhat(), combo_moi), tetris);
    }

    @Override
    public synchronized void khi_roi_nhanh(int so_o) {
        cong_diem_roi(so_o, 1);
    }

    @Override
    public synchronized void khi_tha_thang(int so_o) {
        cong_diem_roi(so_o, 2);
    }

    private void cong_diem_roi(int so_o, int diem_moi_o) {
        if (so_o < 0) {
            throw new IllegalArgumentException("Số ô rơi không được âm.");
        }
        if (so_o == 0) {
            return;
        }
        trang_thai cu = hien_tai;
        hien_tai = new trang_thai(cu.diem() + (long) so_o * diem_moi_o, cu.level_dau(),
                cu.hang(), cu.so_tetris(), cu.combo(), cu.combo_lon_nhat(), cu.b2b());
    }

    @Override
    public long diem() {
        return hien_tai.diem();
    }

    @Override
    public int level() {
        return hien_tai.level();
    }

    public int level_dau() {
        return hien_tai.level_dau();
    }

    @Override
    public int hang() {
        return hien_tai.hang();
    }

    @Override
    public int con_thieu() {
        return HANG_MOI_LEVEL - hang() % HANG_MOI_LEVEL;
    }

    @Override
    public int so_tetris() {
        return hien_tai.so_tetris();
    }

    @Override
    public int combo() {
        return Math.max(0, hien_tai.combo());
    }

    public int combo_lon_nhat() {
        return hien_tai.combo_lon_nhat();
    }

    @Override
    public boolean b2b() {
        return hien_tai.b2b();
    }

    @Override
    public int toc_do_ms() {
        long thoi_gian = loop.toc_do_mac_dinh - (level() - 1L) * GIAM_TOC_DO_MOI_LEVEL_MS;
        return (int) Math.max(THOI_GIAN_ROI_NHO_NHAT_MS, thoi_gian);
    }
}
