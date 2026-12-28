package tetris.core.model;

import tetris.core.rule.loop;

/**
 * M05 - Điểm, combo và tốc độ rơi của một ván.
 * Xóa 1/2/3/4 hàng: 100/300/500/800 × level; Tetris liền nhau (back-to-back) × 1,5; combo: 50 × số combo × level.
 * Rơi nhanh 1 điểm/ô, thả thẳng 2 điểm/ô. Cứ 10 hàng lên 1 level; tốc độ rơi 800 ms, mỗi level nhanh hơn 70 ms, nhanh nhất 100 ms.
 */
public final class score implements loop.bang_diem {
    private static final int[] diem_xoa_hang = {0, 100, 300, 500, 800};
    private static final int so_hang_tetris = diem_xoa_hang.length - 1;
    private static final int hang_moi_level = 10;
    private static final int diem_moi_combo = 50;
    private static final int khong_combo = -1;
    private static final int giam_toc_do_moi_level_ms = 70;
    private static final int thoi_gian_roi_nho_nhat_ms = 100;

    private record trang_thai(long diem, int level_dau, int hang, int so_tetris,
                             int combo, int combo_lon_nhat, boolean b2b) {
        int level() {
            return level_dau + hang / hang_moi_level;
        }
    }

    private volatile trang_thai hien_tai = new trang_thai(0, 1, 0, 0, khong_combo, 0, false);

    @Override
    public synchronized void lam_moi(int level_dau) {
        if (level_dau < 1) {
            throw new IllegalArgumentException("Level bắt đầu phải từ 1 trở lên.");
        }
        hien_tai = new trang_thai(0, level_dau, 0, 0, khong_combo, 0, false);
    }

    @Override
    public synchronized void khi_xoa_hang(int so_hang) {
        if (so_hang < 0 || so_hang > so_hang_tetris) {
            throw new IllegalArgumentException("Số hàng xóa phải từ 0 đến 4.");
        }
        trang_thai cu = hien_tai;
        if (so_hang == 0) {
            hien_tai = new trang_thai(cu.diem(), cu.level_dau(), cu.hang(), cu.so_tetris(),
                    khong_combo, cu.combo_lon_nhat(), cu.b2b());
            return;
        }

        boolean tetris = so_hang == so_hang_tetris;
        int combo_moi = cu.combo() + 1;
        long diem_hang = (long) diem_xoa_hang[so_hang] * cu.level();
        if (tetris && cu.b2b()) {
            diem_hang = diem_hang * 3 / 2;
        }
        long diem_combo = (long) diem_moi_combo * combo_moi * cu.level();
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
        return hang_moi_level - hang() % hang_moi_level;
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
        long thoi_gian = loop.toc_do_mac_dinh - (level() - 1L) * giam_toc_do_moi_level_ms;
        return (int) Math.max(thoi_gian_roi_nho_nhat_ms, thoi_gian);
    }
}
