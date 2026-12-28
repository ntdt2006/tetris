package tetris.core.model;

/**
 * M07 - Dữ liệu cài đặt (11 dòng): nhạc nền, hiệu ứng, độ khó, bóng khối, DAS, ARR, phím điều khiển,
 * lưới, toàn màn hình, giảm chuyển động, chế độ mù màu.
 * doi(dong, huong): tăng/giảm một dòng, trả false nếu đã chạm giới hạn. mac_dinh(): về giá trị gốc.
 * ra_bang / tu_bang: đổi cài đặt qua lại các cặp tên - giá trị để lưu (ví dụ bằng sp_save_setting).
 */
public class setting {
    public static final String[] ten_do_kho = {"DỄ", "THƯỜNG", "KHÓ"};
    public static final int so_dong = 11;
    public static final int dong_nhac_nen = 0, dong_hieu_ung = 1, dong_do_kho = 2, dong_bong_khoi = 3, dong_das = 4,
            dong_arr = 5, dong_phim = 6, dong_luoi = 7, dong_toan_man_hinh = 8, dong_giam_chuyen_dong = 9, dong_mu_mau = 10;

    public int nhac_nen, hieu_ung, do_kho, das, arr;
    public boolean bong_khoi, luoi, toan_man_hinh, giam_chuyen_dong, mu_mau;
    public final keymap phim = new keymap();

    public setting() {
        mac_dinh();
    }

    public final void mac_dinh() {
        nhac_nen = 70;
        hieu_ung = 80;
        do_kho = 1;
        das = 170;
        arr = 50;
        bong_khoi = true;
        luoi = true;
        toan_man_hinh = false;
        giam_chuyen_dong = false;
        mu_mau = false;
        phim.ve_mac_dinh();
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
        arr = s.arr;
        bong_khoi = s.bong_khoi;
        luoi = s.luoi;
        toan_man_hinh = s.toan_man_hinh;
        giam_chuyen_dong = s.giam_chuyen_dong;
        mu_mau = s.mu_mau;
        phim.chep_tu(s.phim);
    }

    public java.util.Map<String, String> ra_bang() {
        java.util.Map<String, String> b = new java.util.LinkedHashMap<>();
        b.put("nhac_nen", String.valueOf(nhac_nen));
        b.put("hieu_ung", String.valueOf(hieu_ung));
        b.put("do_kho", String.valueOf(do_kho));
        b.put("bong_khoi", String.valueOf(bong_khoi));
        b.put("das", String.valueOf(das));
        b.put("arr", String.valueOf(arr));
        b.put("phim", phim.ra_chuoi());
        b.put("luoi", String.valueOf(luoi));
        b.put("toan_man_hinh", String.valueOf(toan_man_hinh));
        b.put("giam_chuyen_dong", String.valueOf(giam_chuyen_dong));
        b.put("mu_mau", String.valueOf(mu_mau));
        return b;
    }

    public void tu_bang(java.util.Map<String, String> b) {
        nhac_nen = so(b, "nhac_nen", nhac_nen, 0, 100);
        hieu_ung = so(b, "hieu_ung", hieu_ung, 0, 100);
        do_kho = so(b, "do_kho", do_kho, 0, 2);
        das = so(b, "das", das, 100, 300);
        arr = so(b, "arr", arr, 0, 100);
        bong_khoi = bat_tat(b.get("bong_khoi"), bong_khoi);
        luoi = bat_tat(b.get("luoi"), luoi);
        toan_man_hinh = bat_tat(b.get("toan_man_hinh"), toan_man_hinh);
        giam_chuyen_dong = bat_tat(b.get("giam_chuyen_dong"), giam_chuyen_dong);
        mu_mau = bat_tat(b.get("mu_mau"), mu_mau);
        nap_phim(b.get("phim"));
    }

    private void nap_phim(String da_luu) {
        if (da_luu == null) return;
        keymap thu = new keymap();
        thu.chep_tu(phim);
        thu.tu_chuoi(da_luu);
        var da_dung = new java.util.HashSet<String>();
        for (String[] cap : thu.phim) {
            if (cap[0].isEmpty()) return;
            for (String p : cap) {
                if (!p.isEmpty() && (keymap.danh_rieng.contains(p)
                        || javax.swing.KeyStroke.getKeyStroke("pressed " + p) == null || !da_dung.add(p))) {
                    return;
                }
            }
        }
        phim.chep_tu(thu);
    }

    private static boolean bat_tat(String gia_tri, boolean mac_dinh) {
        if ("true".equalsIgnoreCase(gia_tri)) return true;
        if ("false".equalsIgnoreCase(gia_tri)) return false;
        return mac_dinh;
    }

    private static int so(java.util.Map<String, String> b, String ten, int mac_dinh, int nho, int lon) {
        try {
            return Math.max(nho, Math.min(lon, Integer.parseInt(b.getOrDefault(ten, String.valueOf(mac_dinh)).trim())));
        } catch (NumberFormatException e) {
            return mac_dinh;
        }
    }

    public boolean doi(int dong, int huong) {
        int truoc;
        switch (dong) {
            case dong_nhac_nen:
                truoc = nhac_nen;
                nhac_nen = Math.max(0, Math.min(100, nhac_nen + huong * 10));
                return nhac_nen != truoc;
            case dong_hieu_ung:
                truoc = hieu_ung;
                hieu_ung = Math.max(0, Math.min(100, hieu_ung + huong * 10));
                return hieu_ung != truoc;
            case dong_do_kho:
                truoc = do_kho;
                do_kho = Math.max(0, Math.min(2, do_kho + huong));
                return do_kho != truoc;
            case dong_bong_khoi:
                bong_khoi = !bong_khoi;
                return true;
            case dong_das:
                truoc = das;
                das = Math.max(100, Math.min(300, das + huong * 10));
                return das != truoc;
            case dong_arr:
                truoc = arr;
                arr = Math.max(0, Math.min(100, arr + huong * 10));
                return arr != truoc;
            case dong_phim:
                return false;
            case dong_luoi:
                luoi = !luoi;
                return true;
            case dong_toan_man_hinh:
                toan_man_hinh = !toan_man_hinh;
                return true;
            case dong_giam_chuyen_dong:
                giam_chuyen_dong = !giam_chuyen_dong;
                return true;
            default:
                mu_mau = !mu_mau;
                return true;
        }
    }

    public int gia_tri_so(int dong) {
        switch (dong) {
            case dong_nhac_nen: return nhac_nen;
            case dong_hieu_ung: return hieu_ung;
            case dong_do_kho: return do_kho;
            case dong_das: return das;
            case dong_arr: return arr;
            default: return -1;
        }
    }}
