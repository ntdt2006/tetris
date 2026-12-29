package tetris;

import java.sql.Connection;
import java.sql.SQLException;
import tetris.infrastructure.persistence.db;
import tetris.infrastructure.persistence.result;

/**
 * Kiểm tra M06 (db.luu_diem): từ chối tên sai trước khi kết nối; với tham số và CSDL tetris_test_*: ghi đủ cột, lỗi thì hoàn tác.
 */
public final class save_test {
    public static void main(String[] args) throws SQLException {
        result van = new result(1, 3, 1500, 4, 12, 2, 3, 85);
        kiem_tra_ten("", van);
        kiem_tra_ten("   ", van);
        kiem_tra_ten("1234567890123", van);
        kiem_tra_ten("Tên\nLỗi", van);
        kiem_tra_ten("<html>", van);
        if (args.length == 0) return;
        if (!db.ten_db.startsWith("tetris_test_")) {
            throw new IllegalStateException("Chỉ chạy kiểm tra ghi điểm với CSDL kiểm tra tetris_test_*");
        }
        try (Connection c = db.mo()) {
            kiem_tra_ghi(c, van);
            kiem_tra_hoan_tac(c, van);
        }
    }

    private static void kiem_tra_ten(String ten, result van) throws SQLException {
        try {
            db.luu_diem(ten, van);
            throw new AssertionError("Phải từ chối tên không hợp lệ");
        } catch (IllegalArgumentException mong_doi) {
            return;
        }
    }

    private static void kiem_tra_ghi(Connection c, result van) throws SQLException {
        db.bao_loi(new SQLException("Mô phỏng kết nối đọc bị gián đoạn"));
        int hang = db.luu_diem("  Ánh  ", van);
        if (hang < 1) throw new AssertionError("SQL Server phải trả hạng hợp lệ");
        if (!db.dung_db()) throw new AssertionError("Phải đọc lại được bảng xếp hạng sau khi kết nối phục hồi");
        try (var truy_van = c.prepareStatement("""
                SELECT TOP (1) g.difficulty_id, g.start_level, g.score, g.level, g.lines,
                    g.tetrises, g.max_combo, g.duration
                FROM dbo.game g JOIN dbo.player p ON p.id = g.player_id
                WHERE p.name = ? AND g.saved = 1 ORDER BY g.id DESC
                """)) {
            truy_van.setNString(1, "Ánh");
            try (var r = truy_van.executeQuery()) {
                if (!r.next() || r.getInt(1) != 1 || r.getInt(2) != 3 || r.getLong(3) != 1500
                        || r.getInt(4) != 4 || r.getInt(5) != 12 || r.getInt(6) != 2
                        || r.getInt(7) != 3 || r.getInt(8) != 85) {
                    throw new AssertionError("Không lưu đủ điểm, số hàng, level, combo và thời gian");
                }
            }
        }
    }

    private static void kiem_tra_hoan_tac(Connection c, result van) throws SQLException {
        int truoc = dem_van(c);
        try (var tao = c.createStatement()) {
            tao.execute("""
                    CREATE OR ALTER TRIGGER dbo.test_tu_choi_ten ON dbo.player AFTER INSERT AS
                    IF EXISTS (SELECT 1 FROM inserted WHERE name = N'Rollback')
                        THROW 50005, 'Test rollback', 1;
                    """);
        }
        try {
            db.luu_diem("Rollback", van);
            throw new AssertionError("Điểm phải báo lỗi nếu không lưu được người chơi");
        } catch (SQLException mong_doi) {
            if (dem_van(c) != truoc) throw new AssertionError("Lỗi lưu tên để lại ván chơi dở dang");
        } finally {
            try (var xoa = c.createStatement()) {
                xoa.execute("DROP TRIGGER dbo.test_tu_choi_ten");
            }
        }
    }

    private static int dem_van(Connection c) throws SQLException {
        try (var dem = c.createStatement(); var r = dem.executeQuery("SELECT count(*) FROM dbo.game")) {
            if (!r.next()) throw new AssertionError("Thiếu kết quả đếm ván");
            return r.getInt(1);
        }
    }
}
