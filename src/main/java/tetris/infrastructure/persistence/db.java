package tetris.infrastructure.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Kết nối SQL Server; thông tin kết nối đọc từ file db.properties ở thư mục project.
 * Hai cách đăng nhập: tài khoản + mật khẩu (mặc định), hoặc Windows Authentication khi đặt dang_nhap_windows=true
 * (chỉ trên Windows, cần file mssql-jdbc_auth-*.x64.dll ở thư mục project).
 * Đọc: ky_luc (kỷ lục số 1), bang_xep_hang (top 10 để hiển thị), diem_top (điểm top 10 dạng số, null khi mất kết nối), doc_cai_dat.
 * Mất kết nối thì các lần đọc trả về rỗng, sau 15 giây sẽ thử kết nối lại.
 * Ghi (M06, M07): luu_van (sp_save_game lúc Game Over), luu_ten (sp_save_score khi nhập tên),
 * luu_diem (cả hai trong một giao dịch, dùng khi lúc Game Over chưa ghi được ván), ghi_cai_dat (sp_save_setting).
 */
public final class db {
    public static final String file_cau_hinh = "db.properties";
    private static final java.util.Properties cau_hinh = nap_cau_hinh();
    private static final String may_chu = cau_hinh.getProperty("may_chu", "localhost");
    private static final String cong = cau_hinh.getProperty("cong", "1433");
    private static final String tai_khoan = cau_hinh.getProperty("tai_khoan", "sa");
    private static final String mat_khau = cau_hinh.getProperty("mat_khau", "");
    private static final boolean dung_sql_server = Boolean.parseBoolean(cau_hinh.getProperty("dung_sql_server", "true"));
    private static final boolean dang_nhap_windows = Boolean.parseBoolean(cau_hinh.getProperty("dang_nhap_windows", "false"));

    public static final String ten_db = cau_hinh.getProperty("ten_db", "tetris");
    private static final String url = "jdbc:sqlserver://" + may_chu + ":" + cong
            + ";encrypt=true;trustServerCertificate=true;loginTimeout=5"
            + (dang_nhap_windows ? ";integratedSecurity=true" : "");
    private static final String nguoi_dung = dang_nhap_windows ? "tài khoản Windows" : tai_khoan;

    private static java.util.Properties nap_cau_hinh() {
        java.util.Properties p = new java.util.Properties();
        java.io.File f = new java.io.File(file_cau_hinh);
        if (f.isFile()) {
            try (java.io.Reader r = new java.io.InputStreamReader(new java.io.FileInputStream(f),
                    java.nio.charset.StandardCharsets.UTF_8)) {
                p.load(r);
            } catch (java.io.IOException e) {
                System.err.println("[CSDL] Không đọc được tệp cấu hình " + f.getAbsolutePath() + ": " + e.getMessage());
            }
        } else {
            System.err.println("[CSDL] Không tìm thấy tệp cấu hình " + f.getAbsolutePath()
                    + ". Hãy sao chép db.properties.example thành db.properties và điền thông tin kết nối.");
        }
        return p;
    }

    private static final String[][] can_co = {
        {"difficulty", "u"}, {"player", "u"}, {"game", "u"}, {"setting", "u"},
        {"leaderboard", "v"}, {"player_stats", "v"},
        {"sp_save_game", "p"}, {"sp_save_score", "p"}, {"sp_get_leaderboard", "p"},
        {"sp_clear_leaderboard", "p"}, {"sp_save_setting", "p"}
    };

    private static final long thu_lai_sau_ms = 15000;
    private static Boolean san_sang;
    private static long lan_kiem_tra;

    private db() {
    }

    public static synchronized boolean dung_db() {
        if (!dung_sql_server) {
            return false;
        }
        if (Boolean.FALSE.equals(san_sang) && System.currentTimeMillis() - lan_kiem_tra > thu_lai_sau_ms) {
            san_sang = null;
        }
        if (san_sang == null) {
            lan_kiem_tra = System.currentTimeMillis();
            try {
                kiem_tra();
                san_sang = true;
                System.out.println("[CSDL] Đã kết nối SQL Server " + may_chu + ":" + cong + ", cơ sở dữ liệu " + ten_db
                        + ", đăng nhập bằng " + nguoi_dung + ".");
            } catch (SQLException e) {
                san_sang = false;
                System.err.println("[CSDL] Không kết nối được SQL Server: " + e.getMessage());
            }
        }
        return san_sang;
    }

    public static Connection mo() throws SQLException {
        return ket_noi(url + ";databaseName=" + ten_db);
    }

    private static Connection ket_noi(String duong_dan) throws SQLException {
        return dang_nhap_windows ? DriverManager.getConnection(duong_dan)
                : DriverManager.getConnection(duong_dan, tai_khoan, mat_khau);
    }

    public static synchronized void bao_loi(SQLException e) {
        System.err.println("[CSDL] Lỗi truy vấn: " + e.getMessage());
        san_sang = false;
        lan_kiem_tra = System.currentTimeMillis();
    }

    private static void kiem_tra() throws SQLException {
        try (Connection c = ket_noi(url);
                Statement st = c.createStatement();
                ResultSet rs = st.executeQuery("select db_id('" + ten_db + "')")) {
            rs.next();
            if (rs.getObject(1) == null) {
                throw new SQLException("chưa có cơ sở dữ liệu " + ten_db + ". Hãy chạy tệp tetris.sql.");
            }
        }
        List<String> thieu = new ArrayList<>();
        try (Connection c = mo(); Statement st = c.createStatement()) {
            for (String[] o : can_co) {
                try (ResultSet rs = st.executeQuery("select object_id('dbo." + o[0] + "', '" + o[1] + "')")) {
                    rs.next();
                    if (rs.getObject(1) == null) {
                        thieu.add(o[0]);
                    }
                }
            }
        }
        if (!thieu.isEmpty()) {
            throw new SQLException("cơ sở dữ liệu " + ten_db + " còn thiếu " + String.join(", ", thieu) + ". Hãy chạy lại tệp tetris.sql.");
        }
    }

    public static String[] ky_luc() {
        if (!dung_db()) {
            return null;
        }
        try (Connection c = mo(); Statement st = c.createStatement();
                ResultSet rs = st.executeQuery("select top (1) name, score from dbo.leaderboard order by rank")) {
            if (!rs.next()) {
                return null;
            }
            String diem = String.format("%,d", rs.getLong("score")).replace(',', '.');
            return new String[]{diem, rs.getString("name")};
        } catch (SQLException e) {
            bao_loi(e);
            return null;
        }
    }

    public static String[][] bang_xep_hang() {
        if (!dung_db()) {
            return null;
        }
        List<String[]> ds = new ArrayList<>();
        java.time.LocalDate hom_nay = java.time.LocalDate.now();
        try (Connection c = mo(); Statement st = c.createStatement();
                ResultSet rs = st.executeQuery("select name, score, level, lines, ended_at from dbo.leaderboard order by rank")) {
            while (rs.next()) {
                java.sql.Timestamp t = rs.getTimestamp("ended_at");
                String ngay = "";
                if (t != null) {
                    java.time.LocalDate d = t.toLocalDateTime().toLocalDate();
                    ngay = d.equals(hom_nay) ? "hôm nay" : String.format("%02d/%02d", d.getDayOfMonth(), d.getMonthValue());
                }
                ds.add(new String[]{rs.getString("name"),
                    String.format("%,d", rs.getLong("score")).replace(',', '.'),
                    String.valueOf(rs.getInt("level")), String.valueOf(rs.getInt("lines")), ngay});
            }
            return ds.toArray(new String[0][]);
        } catch (SQLException e) {
            bao_loi(e);
            return null;
        }
    }

    public static long[] diem_top() {
        if (!dung_db()) {
            return null;
        }
        List<Long> ds = new ArrayList<>();
        try (Connection c = mo(); Statement st = c.createStatement();
                ResultSet rs = st.executeQuery("select score from dbo.leaderboard order by rank")) {
            while (rs.next()) {
                ds.add(rs.getLong("score"));
            }
        } catch (SQLException e) {
            bao_loi(e);
            return null;
        }
        return ds.stream().mapToLong(Long::longValue).toArray();
    }

    public static boolean xoa_bang() {
        if (!dung_db()) {
            return false;
        }
        try (Connection c = mo(); Statement st = c.createStatement()) {
            st.execute("exec dbo.sp_clear_leaderboard");
            return true;
        } catch (SQLException e) {
            bao_loi(e);
            return false;
        }
    }

    public static int luu_van(result van) throws SQLException {
        java.util.Objects.requireNonNull(van, "Thiếu kết quả ván chơi");
        try (Connection c = mo_de_ghi()) {
            int ma_van = goi_luu_van(c, van);
            da_ghi_duoc();
            return ma_van;
        }
    }

    public static int luu_ten(int ma_van, String ten) throws SQLException {
        String ten_luu = ten_hop_le(ten);
        try (Connection c = mo_de_ghi()) {
            int hang = goi_luu_ten(c, ma_van, ten_luu);
            da_ghi_duoc();
            return hang;
        }
    }

    public static int luu_diem(String ten, result van) throws SQLException {
        String ten_luu = ten_hop_le(ten);
        java.util.Objects.requireNonNull(van, "Thiếu kết quả ván chơi");
        try (Connection c = mo_de_ghi()) {
            c.setAutoCommit(false);
            try {
                int hang = goi_luu_ten(c, goi_luu_van(c, van), ten_luu);
                c.commit();
                da_ghi_duoc();
                return hang;
            } catch (SQLException e) {
                try {
                    c.rollback();
                } catch (SQLException loi_hoan_tac) {
                    e.addSuppressed(loi_hoan_tac);
                }
                throw e;
            }
        }
    }

    public static luu_cai_dat doc_cai_dat() {
        if (!dung_db()) {
            return null;
        }
        java.util.Map<String, String> b = new java.util.LinkedHashMap<>();
        long luc = 0;
        try (Connection c = mo(); Statement st = c.createStatement();
                ResultSet rs = st.executeQuery("select name, value, updated_at from dbo.setting")) {
            while (rs.next()) {
                b.put(rs.getString("name"), rs.getString("value"));
                java.sql.Timestamp t = rs.getTimestamp("updated_at");
                if (t != null) {
                    luc = Math.max(luc, t.getTime());
                }
            }
            return new luu_cai_dat(b, luc);
        } catch (SQLException e) {
            bao_loi(e);
            return null;
        }
    }

    public static void ghi_cai_dat(java.util.Map<String, String> b) throws SQLException {
        try (Connection c = mo_de_ghi()) {
            c.setAutoCommit(false);
            try (var ghi = c.prepareCall("{call dbo.sp_save_setting(?, ?)}")) {
                for (java.util.Map.Entry<String, String> m : b.entrySet()) {
                    ghi.setString(1, m.getKey());
                    ghi.setNString(2, m.getValue());
                    ghi.setQueryTimeout(5);
                    ghi.execute();
                }
                c.commit();
                da_ghi_duoc();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public record luu_cai_dat(java.util.Map<String, String> gia_tri, long luc_ms) {
    }

    private static String ten_hop_le(String ten) {
        String ten_luu = ten == null ? "" : ten.strip();
        if (ten_luu.isBlank() || ten_luu.length() > 12 || ten_luu.codePoints().anyMatch(
                c -> !Character.isLetterOrDigit(c) && c != ' ' && c != '_' && c != '-')) {
            throw new IllegalArgumentException("Tên phải có từ 1 đến 12 ký tự hợp lệ");
        }
        return ten_luu;
    }

    private static Connection mo_de_ghi() throws SQLException {
        if (!dung_sql_server) {
            throw new SQLException("SQL Server đã tắt trong db.properties", "08001");
        }
        return mo();
    }

    private static synchronized void da_ghi_duoc() {
        if (Boolean.FALSE.equals(san_sang)) {
            san_sang = null;
        }
    }

    private static int goi_luu_van(Connection c, result van) throws SQLException {
        try (var ghi = c.prepareCall("{call dbo.sp_save_game(?, ?, ?, ?, ?, ?, ?, ?, ?)}")) {
            ghi.setInt(1, van.do_kho());
            ghi.setInt(2, van.level_dau());
            ghi.setLong(3, van.diem());
            ghi.setInt(4, van.level());
            ghi.setInt(5, van.so_hang());
            ghi.setInt(6, van.so_tetris());
            ghi.setInt(7, van.combo_lon_nhat());
            ghi.setInt(8, van.thoi_gian_giay());
            ghi.registerOutParameter(9, Types.INTEGER);
            ghi.setQueryTimeout(5);
            ghi.execute();
            int ma_van = ghi.getInt(9);
            if (ma_van < 1) throw new SQLException("SQL Server không trả mã ván chơi");
            return ma_van;
        }
    }

    private static int goi_luu_ten(Connection c, int ma_van, String ten) throws SQLException {
        try (var ghi = c.prepareCall("{call dbo.sp_save_score(?, ?, ?)}")) {
            ghi.setInt(1, ma_van);
            ghi.setNString(2, ten);
            ghi.registerOutParameter(3, Types.INTEGER);
            ghi.setQueryTimeout(5);
            ghi.execute();
            int hang = ghi.getInt(3);
            if (hang < 1) throw new SQLException("SQL Server không trả hạng");
            return hang;
        }
    }

    public static void main(String[] args) {
        if (!dung_db()) {
            System.out.println("Kết quả: chưa kết nối được. Hãy kiểm tra SQL Server, tệp tetris.sql và tệp db.properties.");
            return;
        }
        System.out.println("Kết quả: kết nối thành công.");
        try (Connection c = mo(); Statement st = c.createStatement();
                ResultSet rs = st.executeQuery("select (select count(*) from dbo.player), (select count(*) from dbo.game)")) {
            rs.next();
            System.out.println("Người chơi: " + rs.getInt(1) + "  |  Ván chơi: " + rs.getInt(2));
        } catch (SQLException e) {
            System.out.println("Không đọc được dữ liệu: " + e.getMessage());
        }
        String[] k = ky_luc();
        System.out.println(k == null ? "Kỷ lục: chưa có" : "Kỷ lục: " + k[0] + " điểm (" + k[1] + ")");
    }
}
