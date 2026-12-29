package tetris.infrastructure.persistence;

import java.io.IOException;
import java.sql.SQLException;
import tetris.core.model.setting;

/**
 * M07 - Nạp và lưu cài đặt. Nơi lưu chính là SQL Server (bảng setting, sp_save_setting);
 * tệp setting_file luôn được ghi kèm để còn dùng khi không kết nối được SQL Server.
 * Khi mở game: nap_tep chạy ngay, nap_db chạy ở luồng nền và chỉ trả bản trong SQL Server nếu bản đó mới hơn tệp.
 */
public final class setting_store {
    private final setting_file tep;

    public setting_store(setting_file tep) {
        this.tep = tep;
    }

    public static setting_store mac_dinh() {
        return new setting_store(setting_file.mac_dinh());
    }

    public setting nap_tep() {
        try {
            return tep.nap();
        } catch (IOException e) {
            System.err.println("[CÀI ĐẶT] Không nạp được tệp cài đặt: " + e.getClass().getSimpleName());
            return new setting();
        }
    }

    public setting nap_db() {
        db.luu_cai_dat b = db.doc_cai_dat();
        if (b == null || b.gia_tri().isEmpty() || b.luc_ms() <= tep.luc_sua()) {
            return null;
        }
        setting kq = nap_tep();
        kq.tu_bang(b.gia_tri());
        return kq;
    }

    public void luu(setting m) throws IOException {
        tep.luu(m);
        java.util.Map<String, String> b = m.ra_bang();
        new Thread(() -> {
            try {
                db.ghi_cai_dat(b);
            } catch (SQLException e) {
                System.err.println("[CÀI ĐẶT] Chưa ghi được vào SQL Server, đã giữ trong tệp: " + e.getMessage());
            }
        }, "luu_cai_dat").start();
    }
}
