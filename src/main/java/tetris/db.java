package tetris;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class db {
    private static final String may_chu = "localhost";
    private static final String tai_khoan = "sa";
    private static final String mat_khau = "Tetris@2026";
    // máy khác
    // private static final String may_chu = "192.168.1.10";
    // private static final String tai_khoan = "nhom16";
    // private static final String mat_khau = "tetris@2026";

    private static final boolean dung_sql_server = true;

    public static final String ten_db = "tetris";
    private static final String url = "jdbc:sqlserver://" + may_chu + ":1433"
            + ";encrypt=true;trustServerCertificate=true;loginTimeout=5";

    private static final String[][] can_co = {
        {"difficulty", "u"}, {"player", "u"}, {"game", "u"}, {"setting", "u"},
        {"leaderboard", "v"}, {"player_stats", "v"},
        {"sp_save_game", "p"}, {"sp_save_score", "p"}, {"sp_get_leaderboard", "p"},
        {"sp_clear_leaderboard", "p"}, {"sp_save_setting", "p"}
    };

    private static Boolean san_sang;

    private db() {
    }

    public static synchronized boolean dung_db() {
        if (san_sang == null && !dung_sql_server) {
            san_sang = false;
        }
        if (san_sang == null) {
            try {
                kiem_tra();
                san_sang = true;
                System.out.println("Đã kết nối SQL Server " + may_chu + ":1433 (" + tai_khoan + "), cơ sở dữ liệu " + ten_db + ".");
            } catch (SQLException e) {
                san_sang = false;
                System.err.println("Không kết nối được SQL Server (" + e.getMessage() + ").");
            }
        }
        return san_sang;
    }

    public static Connection mo() throws SQLException {
        return DriverManager.getConnection(url + ";databaseName=" + ten_db, tai_khoan, mat_khau);
    }

    public static synchronized void bao_loi(SQLException e) {
        System.err.println("Lỗi SQL Server: " + e.getMessage() + ".");
        san_sang = false;
    }

    private static void kiem_tra() throws SQLException {
        try (Connection c = DriverManager.getConnection(url, tai_khoan, mat_khau);
                Statement st = c.createStatement();
                ResultSet rs = st.executeQuery("select db_id('" + ten_db + "')")) {
            rs.next();
            if (rs.getObject(1) == null) {
                throw new SQLException("chưa có cơ sở dữ liệu " + ten_db + ": chạy file tetris.sql trên máy chủ");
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
            throw new SQLException(ten_db + " còn thiếu " + String.join(", ", thieu) + ": chạy lại file tetris.sql");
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

    public static List<String> ip_may_nay() {
        List<String> ds = new ArrayList<>();
        try {
            for (java.net.NetworkInterface ni : java.util.Collections.list(java.net.NetworkInterface.getNetworkInterfaces())) {
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) {
                    continue;
                }
                for (java.net.InetAddress a : java.util.Collections.list(ni.getInetAddresses())) {
                    if (a instanceof java.net.Inet4Address && a.isSiteLocalAddress()) {
                        ds.add(a.getHostAddress() + " (" + ni.getName() + ")");
                    }
                }
            }
        } catch (java.net.SocketException e) {
        }
        return ds;
    }

    public static void main(String[] args) {
        if (!dung_db()) {
            System.out.println("=> Chưa kết nối được. Xem lại Docker, file tetris.sql và phần thông tin kết nối trong file này.");
            return;
        }
        System.out.println("=> Kết nối OK: " + may_chu + ":1433, tài khoản " + tai_khoan + ".");
        if (may_chu.equals("localhost") || may_chu.equals("127.0.0.1")) {
            List<String> ip = ip_may_nay();
            System.out.println("Máy khác kết nối tới máy này bằng IP: "
                    + (ip.isEmpty() ? "(không thấy, máy chưa vào mạng)" : String.join(", ", ip))
                    + ", cổng 1433, tài khoản nhom16.");
        }
        try (Connection c = mo(); Statement st = c.createStatement();
                ResultSet rs = st.executeQuery("select (select count(*) from dbo.player), (select count(*) from dbo.game)")) {
            rs.next();
            System.out.println("Đang có " + rs.getInt(1) + " người chơi, " + rs.getInt(2) + " ván chơi.");
        } catch (SQLException e) {
            System.out.println("Lỗi khi đọc dữ liệu: " + e.getMessage());
        }
        String[] k = ky_luc();
        System.out.println(k == null ? "Kỷ lục: (chưa có điểm)" : "Kỷ lục: " + k[0] + " – " + k[1]);
    }
}