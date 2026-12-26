package tetris.core.model;

/**
 * M07 - Dữ liệu cài đặt (8 dòng): nhạc nền, hiệu ứng, độ khó, DAS, bóng khối, lưới,
 * giảm chuyển động, chế độ mù màu.
 * doi(dong, huong): tăng/giảm một dòng, trả false nếu đã chạm giới hạn. mac_dinh(): về giá trị gốc.
 */
public class setting {
    public static final String[] ten_do_kho = {"DỄ", "THƯỜNG", "KHÓ"};
    public static final int so_dong = 8;

    public int nhac_nen, hieu_ung, do_kho, das;
    public boolean bong_khoi, luoi, giam_chuyen_dong, mu_mau;

    public setting() {
        mac_dinh();
    }

    public final void mac_dinh() {
        nhac_nen = 70;
        hieu_ung = 80;
        do_kho = 1;
        das = 170;
        bong_khoi = true;
        luoi = true;
        giam_chuyen_dong = false;
        mu_mau = false;
    }

    public setting ban_sao() {
        setting s = new setting();
        s.chep_tu(this);
        return s;
    }

    public void chep_tu(setting s) {
        nhac_nen = s.nhac_nen;
        hieu_ung = s.hieu_ung;
        do_kho = s.do_kho;
        das = s.das;
        bong_khoi = s.bong_khoi;
        luoi = s.luoi;
        giam_chuyen_dong = s.giam_chuyen_dong;
        mu_mau = s.mu_mau;
    }

    public boolean doi(int dong, int huong) {
        int truoc;
        switch (dong) {
            case 0:
                truoc = nhac_nen;
                nhac_nen = Math.max(0, Math.min(100, nhac_nen + huong * 10));
                return nhac_nen != truoc;
            case 1:
                truoc = hieu_ung;
                hieu_ung = Math.max(0, Math.min(100, hieu_ung + huong * 10));
                return hieu_ung != truoc;
            case 2:
                truoc = do_kho;
                do_kho = Math.max(0, Math.min(2, do_kho + huong));
                return do_kho != truoc;
            case 3:
                bong_khoi = !bong_khoi;
                return true;
            case 4:
                truoc = das;
                das = Math.max(100, Math.min(300, das + huong * 10));
                return das != truoc;
            case 5:
                luoi = !luoi;
                return true;
            case 6:
                giam_chuyen_dong = !giam_chuyen_dong;
                return true;
            default:
                mu_mau = !mu_mau;
                return true;
        }
    }

    public int gia_tri_so(int dong) {
        switch (dong) {
            case 0: return nhac_nen;
            case 1: return hieu_ung;
            case 2: return do_kho;
            case 4: return das;
            default: return -1;
        }
    }
}
