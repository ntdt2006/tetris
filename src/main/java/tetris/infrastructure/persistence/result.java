package tetris.infrastructure.persistence;

/**
 * M06 - Kết quả một ván để ghi vào bảng game (sp_save_game). do_kho: 0 dễ, 1 thường, 2 khó.
 */
public record result(int do_kho, int level_dau, long diem, int level,
                         int so_hang, int so_tetris, int combo_lon_nhat, int thoi_gian_giay) {
    public result {
        if (do_kho < 0 || do_kho >= 3 || level_dau < 1 || level < level_dau || diem < 0
                || so_hang < 0 || so_tetris < 0 || so_tetris > so_hang / 4
                || combo_lon_nhat < 0 || thoi_gian_giay < 0) {
            throw new IllegalArgumentException("Kết quả ván chơi không hợp lệ");
        }
    }
}
