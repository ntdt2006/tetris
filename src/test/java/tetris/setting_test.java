package tetris;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import tetris.core.model.setting;
import tetris.infrastructure.persistence.setting_file;

/**
 * Kiểm tra M07 (setting_file): mặc định khi chưa có tệp, ghi rồi nạp lại, chặn giá trị hỏng, từ chối bảng phím sai.
 */
public final class setting_test {
    public static void main(String[] args) throws IOException {
        String duong_dan_cu = System.getProperty("tetris.settings.path");
        System.setProperty("tetris.settings.path", "\0");
        try {
            kiem_tra(setting_file.mac_dinh() != null, "Đường dẫn sai không được làm lỗi khởi động");
        } finally {
            if (duong_dan_cu == null) System.clearProperty("tetris.settings.path");
            else System.setProperty("tetris.settings.path", duong_dan_cu);
        }
        Path thu_muc = Files.createTempDirectory("tetris-settings-test-");
        Path tep = thu_muc.resolve("settings.properties");
        try {
            setting_file kho = new setting_file(tep);
            setting mac_dinh = new setting();
            kiem_tra(kho.nap().ra_bang().equals(mac_dinh.ra_bang()), "Tệp chưa có phải dùng mặc định");

            setting tuy_chinh = new setting();
            tuy_chinh.nhac_nen = 30;
            tuy_chinh.hieu_ung = 40;
            tuy_chinh.do_kho = 2;
            tuy_chinh.das = 230;
            tuy_chinh.arr = 20;
            tuy_chinh.bong_khoi = false;
            tuy_chinh.luoi = false;
            tuy_chinh.toan_man_hinh = true;
            tuy_chinh.giam_chuyen_dong = true;
            tuy_chinh.mu_mau = true;
            tuy_chinh.phim.dat(0, 0, "Q");
            kho.luu(tuy_chinh);
            kiem_tra(new setting_file(tep).nap().ra_bang().equals(tuy_chinh.ra_bang()), "Nạp lại đủ các tùy chọn");

            kho.luu(mac_dinh);
            kiem_tra(kho.nap().ra_bang().equals(mac_dinh.ra_bang()), "Ghi đè bản lưu cũ thành công");

            Files.writeString(tep, "nhac_nen=abc\nhieu_ung=999\nbong_khoi=loi\nluoi=false\n", StandardCharsets.UTF_8);
            setting da_nap = kho.nap();
            kiem_tra(da_nap.nhac_nen == mac_dinh.nhac_nen, "Số hỏng phải dùng mặc định");
            kiem_tra(da_nap.hieu_ung == 100, "Số vượt giới hạn phải được chặn lại");
            kiem_tra(da_nap.bong_khoi == mac_dinh.bong_khoi, "Giá trị bật/tắt hỏng phải dùng mặc định");
            kiem_tra(!da_nap.luoi, "Giữ giá trị hợp lệ trong tệp cũ");

            for (String phim_hong : new String[]{"trai=,", "trai=KHONG_CO_PHIM,", "trai=ENTER,", "trai=RIGHT,"}) {
                Files.writeString(tep, "phim=" + phim_hong + "\n", StandardCharsets.UTF_8);
                kiem_tra(kho.nap().phim.giong(mac_dinh.phim), "Không nhận bảng phím thiếu, sai hoặc trùng");
            }

            Files.writeString(tep, "nhac_nen=\\uXXZZ\n", StandardCharsets.UTF_8);
            try {
                kho.nap();
                throw new AssertionError("Phải báo lỗi tệp bị hỏng");
            } catch (IOException mong_doi) {
                kiem_tra(mong_doi.getCause() != null, "Giữ nguyên nguyên nhân lỗi đọc");
            }
        } finally {
            Files.deleteIfExists(tep);
            Files.deleteIfExists(thu_muc);
        }
    }

    private static void kiem_tra(boolean dung, String bao_loi) {
        if (!dung) throw new AssertionError(bao_loi);
    }
}
