package tetris.infrastructure.persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Properties;
import tetris.core.model.setting;

/**
 * M07 - Tệp cài đặt dự phòng (settings.properties) trong thư mục người dùng, dùng khi không kết nối được SQL Server.
 * Mac/Linux: ~/.config/TetrisNhom16, Windows: %LOCALAPPDATA%\TetrisNhom16. Đổi chỗ bằng -Dtetris.settings.path=...
 */
public final class setting_file {
    private final Path tep;

    public setting_file(Path tep) {
        this.tep = tep.toAbsolutePath();
    }

    public static setting_file mac_dinh() {
        String duong_dan = System.getProperty("tetris.settings.path");
        if (duong_dan != null && !duong_dan.isBlank()) {
            try {
                return new setting_file(Path.of(duong_dan));
            } catch (InvalidPathException e) {
                System.err.println("[CÀI ĐẶT] Đường dẫn không hợp lệ, dùng vị trí mặc định.");
            }
        }
        String du_lieu_cuc_bo = System.getenv("LOCALAPPDATA");
        Path thu_muc = du_lieu_cuc_bo == null || du_lieu_cuc_bo.isBlank()
                ? Path.of(System.getProperty("user.home"), ".config") : Path.of(du_lieu_cuc_bo);
        return new setting_file(thu_muc.resolve("TetrisNhom16").resolve("settings.properties"));
    }

    public long luc_sua() {
        try {
            return Files.exists(tep) ? Files.getLastModifiedTime(tep).toMillis() : 0;
        } catch (IOException e) {
            return 0;
        }
    }

    public setting nap() throws IOException {
        setting ket_qua = new setting();
        if (Files.notExists(tep)) {
            return ket_qua;
        }
        Properties thuoc_tinh = new Properties();
        try (var doc = Files.newBufferedReader(tep, StandardCharsets.UTF_8)) {
            thuoc_tinh.load(doc);
        } catch (IllegalArgumentException e) {
            throw new IOException("Tệp cài đặt sai định dạng", e);
        }
        var bang = new LinkedHashMap<String, String>();
        for (String ten : thuoc_tinh.stringPropertyNames()) {
            bang.put(ten, thuoc_tinh.getProperty(ten));
        }
        ket_qua.tu_bang(bang);
        return ket_qua;
    }

    public void luu(setting cai_dat) throws IOException {
        Path thu_muc = tep.getParent();
        Files.createDirectories(thu_muc);
        Path tam = Files.createTempFile(thu_muc, "settings-", ".tmp");
        try {
            Properties thuoc_tinh = new Properties();
            thuoc_tinh.putAll(cai_dat.ra_bang());
            try (var ghi = Files.newBufferedWriter(tam, StandardCharsets.UTF_8)) {
                thuoc_tinh.store(ghi, "Tetris - Nhom 16");
            }
            try {
                Files.move(tam, tep, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tam, tep, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(tam);
        }
    }
}
