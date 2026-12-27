package tetris.core.model;

/**
 * M03 - Bảng phím điều khiển (chỉ dữ liệu): 7 thao tác, mỗi thao tác 1 phím chính và 1 phím phụ.
 * Phím ghi bằng tên (LEFT, A, SPACE, CONTROL...). Chuỗi rỗng là chưa gán.
 * dat(viec, cot, phim): gán phím, nếu phím đã thuộc ô khác thì hai ô đổi chỗ cho nhau.
 * ra_chuoi / tu_chuoi: đổi qua lại một chuỗi để lưu cài đặt.
 * Chữ hiện trên màn hình nằm ở ui/component/key; gán phím vào màn chơi nằm ở controller/controller.
 */
public class keymap {
    public static final String[] viec = {"trai", "phai", "xoay_phai", "xoay_trai", "roi_nhanh", "tha_thang", "giu"};
    public static final String[] ten_viec = {"Sang trái", "Sang phải", "Xoay theo chiều kim đồng hồ", "Xoay ngược chiều",
        "Rơi nhanh", "Thả thẳng xuống", "Giữ khối"};
    public static final String[][] mac_dinh = {
        {"LEFT", "A"}, {"RIGHT", "D"}, {"UP", "X"}, {"Z", "CONTROL"}, {"DOWN", "S"}, {"SPACE", "W"}, {"C", "SHIFT"}};
    public static final java.util.Set<String> danh_rieng = java.util.Set.of("ESCAPE", "ENTER", "P", "F1", "N");

    public final String[][] phim = new String[viec.length][2];

    public keymap() {
        ve_mac_dinh();
    }

    public final void ve_mac_dinh() {
        for (int i = 0; i < viec.length; i++) {
            phim[i] = mac_dinh[i].clone();
        }
    }

    public void chep_tu(keymap k) {
        for (int i = 0; i < viec.length; i++) {
            phim[i] = k.phim[i].clone();
        }
    }

    public boolean giong(keymap k) {
        return java.util.Arrays.deepEquals(phim, k.phim);
    }

    public int vi_tri_viec(String ten) {
        for (int i = 0; i < viec.length; i++) {
            if (viec[i].equals(ten)) return i;
        }
        return -1;
    }

    public String viec_cua(String p) {
        for (int i = 0; i < viec.length; i++) {
            if (p.equals(phim[i][0]) || p.equals(phim[i][1])) return viec[i];
        }
        return null;
    }

    public int[] o_cua(String p) {
        for (int i = 0; i < viec.length; i++) {
            for (int j = 0; j < 2; j++) {
                if (p.equals(phim[i][j])) return new int[]{i, j};
            }
        }
        return null;
    }

    public int[] dat(int i, int j, String p) {
        int[] cu = o_cua(p);
        if (cu != null && cu[0] == i && cu[1] == j) return null;
        if (cu != null) phim[cu[0]][cu[1]] = phim[i][j];
        phim[i][j] = p;
        if (cu != null && phim[cu[0]][cu[1]].isEmpty() && cu[1] == 0) {
            phim[cu[0]][0] = phim[cu[0]][1];
            phim[cu[0]][1] = "";
        }
        return cu;
    }

    public boolean xoa(int i, int j) {
        if (j == 0 && phim[i][1].isEmpty()) return false;
        if (phim[i][j].isEmpty()) return false;
        if (j == 0) {
            phim[i][0] = phim[i][1];
        }
        phim[i][1] = "";
        return true;
    }

    public java.util.Set<String> tat_ca() {
        java.util.Set<String> s = new java.util.LinkedHashSet<>();
        for (String[] p : phim) {
            for (String x : p) {
                if (!x.isEmpty()) s.add(x);
            }
        }
        return s;
    }

    public String ra_chuoi() {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < viec.length; i++) {
            if (i > 0) b.append(';');
            b.append(viec[i]).append('=').append(phim[i][0]).append(',').append(phim[i][1]);
        }
        return b.toString();
    }

    public void tu_chuoi(String s) {
        if (s == null) return;
        for (String muc : s.split(";")) {
            String[] kv = muc.split("=", 2);
            int i = kv.length == 2 ? vi_tri_viec(kv[0]) : -1;
            if (i < 0) continue;
            String[] p = (kv[1] + ",").split(",", -1);
            phim[i][0] = p[0];
            phim[i][1] = p.length > 1 ? p[1] : "";
        }
    }
}
