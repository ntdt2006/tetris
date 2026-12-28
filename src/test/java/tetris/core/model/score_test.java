package tetris.core.model;

/**
 * Kiểm tra M05 (score): điểm xóa hàng, back-to-back, combo, điểm rơi, lên level và tốc độ rơi. Chạy bằng main.
 */
public final class score_test {
    private score_test() {
    }

    public static void main(String[] args) {
        diem_roi_va_reset();
        diem_xoa_hang_va_level();
        combo_va_tetris_lien_tiep();
        tu_choi_du_lieu_sai();
        System.out.println("M05: PASS");
    }

    private static void diem_roi_va_reset() {
        score diem = new score();
        bang(1, diem.level(), "level mặc định");
        bang(800, diem.toc_do_ms(), "thời gian rơi ở level 1");
        diem.khi_roi_nhanh(4);
        diem.khi_tha_thang(7);
        bang(18, diem.diem(), "rơi nhanh +1, thả thẳng +2 mỗi ô");
        diem.khi_roi_nhanh(0);
        diem.khi_tha_thang(0);
        bang(18, diem.diem(), "không cộng điểm khi không rơi ô nào");

        diem.khi_xoa_hang(4);
        diem.khi_xoa_hang(4);
        diem.lam_moi(3);
        bang(3, diem.level(), "level theo độ khó của ván mới");
        bang(3, diem.level_dau(), "level bắt đầu để lưu kết quả");
        bang(660, diem.toc_do_ms(), "thời gian rơi ở level 3");
        bang(0, diem.diem(), "reset điểm");
        bang(0, diem.hang(), "reset hàng đã xóa");
        bang(10, diem.con_thieu(), "reset tiến độ lên level");
        bang(0, diem.so_tetris(), "reset số Tetris");
        bang(0, diem.combo(), "reset combo hiện tại");
        bang(0, diem.combo_lon_nhat(), "reset combo cao nhất");
        dung(!diem.b2b(), "reset B2B");
    }

    private static void diem_xoa_hang_va_level() {
        score diem = new score();
        diem.khi_xoa_hang(1);
        bang(100, diem.diem(), "single");
        diem.khi_xoa_hang(2);
        bang(450, diem.diem(), "double và combo 1");
        diem.khi_xoa_hang(3);
        bang(1_050, diem.diem(), "triple và combo 2");
        bang(4, diem.con_thieu(), "còn 4 hàng để lên level");
        diem.khi_xoa_hang(4);
        bang(2_000, diem.diem(), "Tetris và combo 3 được tính ở level cũ");
        bang(10, diem.hang(), "cộng đủ số hàng");
        bang(2, diem.level(), "xóa 10 hàng thì lên level");
        bang(10, diem.con_thieu(), "chuyển sang tiến độ của level kế tiếp");
        bang(730, diem.toc_do_ms(), "thời gian rơi giảm khi lên level");
        diem.khi_xoa_hang(1);
        bang(2_600, diem.diem(), "điểm hàng và combo nhân level hiện tại");
        diem.lam_moi(20);
        bang(100, diem.toc_do_ms(), "thời gian rơi không xuống dưới 100 ms");
    }

    private static void combo_va_tetris_lien_tiep() {
        score diem = new score();
        diem.khi_xoa_hang(4);
        dung(diem.b2b(), "xóa bốn hàng bắt đầu chuỗi B2B");
        diem.khi_xoa_hang(0);
        bang(0, diem.combo(), "đặt khối không xóa hàng ngắt combo");
        dung(diem.b2b(), "đặt khối không xóa hàng giữ B2B");
        diem.khi_xoa_hang(4);
        bang(2_000, diem.diem(), "Tetris B2B nhân 1,5");
        bang(2, diem.so_tetris(), "đếm cả hai Tetris");
        diem.khi_xoa_hang(1);
        bang(1, diem.combo(), "combo tính từ lần xóa liên tiếp thứ hai");
        dung(!diem.b2b(), "xóa ít hơn bốn hàng ngắt B2B");
        diem.khi_xoa_hang(0);
        bang(0, diem.combo(), "combo hiện tại đã ngắt");
        bang(1, diem.combo_lon_nhat(), "giữ combo lớn nhất để lưu kết quả");
    }

    private static void tu_choi_du_lieu_sai() {
        score diem = new score();
        loi(() -> diem.lam_moi(0), "level thấp hơn 1");
        loi(() -> diem.khi_xoa_hang(-1), "số hàng âm");
        loi(() -> diem.khi_xoa_hang(5), "quá bốn hàng");
        loi(() -> diem.khi_roi_nhanh(-1), "số ô rơi nhanh âm");
        loi(() -> diem.khi_tha_thang(-1), "số ô thả thẳng âm");
        bang(0, diem.diem(), "dữ liệu sai không đổi điểm");
    }

    private static void loi(Runnable lenh, String mo_ta) {
        try {
            lenh.run();
        } catch (IllegalArgumentException hop_le) {
            return;
        }
        throw new AssertionError("Thiếu lỗi cho " + mo_ta);
    }

    private static void bang(long mong_doi, long thuc_te, String mo_ta) {
        dung(mong_doi == thuc_te, mo_ta + " (mong đợi " + mong_doi + ", thực tế " + thuc_te + ")");
    }

    private static void dung(boolean dieu_kien, String mo_ta) {
        if (!dieu_kien) throw new AssertionError(mo_ta);
    }
}
