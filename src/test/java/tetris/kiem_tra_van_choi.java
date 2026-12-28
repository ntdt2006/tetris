package tetris;

import java.awt.EventQueue;
import java.awt.event.ActionEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.FutureTask;
import java.util.function.BooleanSupplier;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import tetris.core.model.ban_choi;
import tetris.core.model.bang_diem;
import tetris.core.model.setting;
import tetris.core.rule.loop;
import tetris.infrastructure.audio.sound;
import tetris.infrastructure.persistence.db;
import tetris.infrastructure.persistence.tep_cai_dat;
import tetris.ui.theme.theme;

public final class kiem_tra_van_choi {
    private static final class cua_so_thu extends app {
        private String thong_bao = "";

        @Override
        public void bao(String chu) {
            thong_bao = chu;
            super.bao(chu);
        }
    }

    public static void main(String[] args) {
        try {
            chay(args.length > 0);
            System.out.println("OK: vào ván, thả khối, Game Over và cài đặt");
            System.exit(0);
        } catch (Throwable e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void chay(boolean kiem_tra_sql) throws Exception {
        Path thu_muc = Files.createTempDirectory("tetris-game-test-");
        Path tep = thu_muc.resolve("settings.properties");
        System.setProperty("tetris.settings.path", tep.toString());
        setting ban_dau = new setting();
        ban_dau.nhac_nen = 20;
        ban_dau.giam_chuyen_dong = true;
        new tep_cai_dat(tep).luu(ban_dau);
        sound.dat_tat_tieng(true);
        theme.nap_font();
        cua_so_thu[] khung = new cua_so_thu[1];
        try {
            EventQueue.invokeAndWait(() -> {
                khung[0] = new cua_so_thu();
                khung[0].setVisible(true);
                phim(khung[0].menu, "ENTER");
            });
            kiem_tra_vao_van(khung[0]);
            if (kiem_tra_sql) kiem_tra_enter_luu_diem(khung[0]);
            else kiem_tra_khong_co_sql(khung[0]);
            kiem_tra_cai_dat_qua_phien(khung[0], tep);
        } finally {
            if (khung[0] != null) EventQueue.invokeAndWait(khung[0]::dispose);
            Files.deleteIfExists(tep);
            Files.deleteIfExists(thu_muc);
        }
    }

    private static void kiem_tra_vao_van(app khung) throws Exception {
        doi(() -> khung.dk.choi.van.dang_choi(), "Không vào ván qua menu");
        EventQueue.invokeAndWait(() -> {
            var choi = khung.dk.choi;
            kiem_tra(choi.van.ban() instanceof ban_choi, "Thiếu bàn chơi chính thức");
            kiem_tra(choi.van.diem() instanceof bang_diem, "Thiếu bảng điểm chính thức");
            kiem_tra(choi.loai_khoi() != 0, "Không sinh khối đầu tiên");
            kiem_tra(choi.di_chuyen(-1, 0), "Không dịch chuyển được khối");
            phim(khung.choi, "pressed DOWN");
            phim(khung.choi, "released DOWN");
            kiem_tra(choi.van.diem().diem() == 1, "Sai điểm rơi nhanh khi nhả phím");
            int o = choi.tha_thang();
            choi.khi_tha_thang(o);
            choi.khoa();
            kiem_tra(o > 0 && choi.van.diem().diem() == 1 + 2L * o, "Sai điểm thả thẳng");
            for (int i = 0; i < 25 && choi.van.dang_choi(); i++) {
                choi.khi_tha_thang(choi.tha_thang());
                choi.khoa();
            }
            kiem_tra(choi.van.trang_thai() == loop.trang_thai.ket_thuc, "Không nhận biết đầy bàn");
        });
        doi(() -> khung.choi.game_over.isShowing(), "Không hiện Game Over");
    }

    private static void kiem_tra_enter_luu_diem(app khung) throws Exception {
        if (!db.ten_db.startsWith("tetris_test_")) {
            throw new IllegalStateException("Chỉ chạy kiểm tra ghi điểm với CSDL kiểm tra tetris_test_*");
        }
        int truoc = dem_diem();
        EventQueue.invokeAndWait(() -> {
            var hop = khung.choi.game_over;
            kiem_tra(hop.muc_dang_chon().equals("Lưu điểm"), "Không hiện mục Lưu điểm");
            phim(khung.choi, "ENTER");
            kiem_tra(hop.isShowing(), "Tên trống phải giữ hộp thoại mở");
            for (char c : "E2E M06".toCharArray()) hop.go_chu(c);
            phim(khung.choi, "ENTER");
            phim(khung.choi, "ENTER");
        });
        doi(khung.xep_hang::isShowing, "Lưu thành công phải mở bảng xếp hạng");
        kiem_tra(dem_diem() == truoc + 1, "Hai lần Enter chỉ được ghi một ván");
    }

    private static void kiem_tra_khong_co_sql(cua_so_thu khung) throws Exception {
        EventQueue.invokeAndWait(() -> {
            var hop = khung.choi.game_over;
            for (char c : "Offline".toCharArray()) hop.go_chu(c);
            phim(khung.choi, "ENTER");
        });
        doi(() -> khung.thong_bao.startsWith("Không lưu được điểm"), "Không báo khi SQL Server tắt");
        EventQueue.invokeAndWait(() -> {
            kiem_tra(khung.choi.game_over.isShowing(), "Lỗi lưu phải giữ Game Over để thử lại");
            khung.choi.game_over.xuong();
            phim(khung.choi, "ENTER");
            kiem_tra(!khung.choi.game_over.isVisible(), "Enter ở mục Chơi lại phải bắt đầu ván khác");
        });
        doi(() -> khung.dk.choi.van.dang_choi(), "Không vào được ván sau khi chọn Chơi lại");
    }

    private static void kiem_tra_cai_dat_qua_phien(app khung, Path tep) throws Exception {
        EventQueue.invokeAndWait(() -> {
            khung.dk.mo_man(app.man_menu);
            khung.dk.mo_man(app.man_cai_dat);
            kiem_tra(khung.dk.cai_dat.nhac_nen == 20, "Chưa nạp cài đặt khi mở game");
            phim(khung.cai_dat, "LEFT");
            phim(khung.cai_dat, "ESCAPE");
            kiem_tra(khung.dk.cai_dat.nhac_nen == 20, "ESC phải hủy thay đổi");
            khung.dk.mo_man(app.man_cai_dat);
            phim(khung.cai_dat, "LEFT");
            phim(khung.cai_dat, "ENTER");
            kiem_tra(khung.dk.cai_dat.nhac_nen == 10, "ENTER phải áp dụng cài đặt");
        });
        kiem_tra(new tep_cai_dat(tep).nap().nhac_nen == 10, "Chưa lưu thay đổi xuống tệp");
        EventQueue.invokeAndWait(() -> {
            app lan_sau = new app();
            try {
                kiem_tra(lan_sau.dk.cai_dat.nhac_nen == 10, "Mở lại game không giữ cài đặt");
            } finally {
                lan_sau.dispose();
            }
        });
    }

    private static int dem_diem() throws Exception {
        try (var c = db.mo(); var tra = c.prepareStatement("""
                SELECT count(*) FROM dbo.game g JOIN dbo.player p ON p.id = g.player_id
                WHERE p.name = N'E2E M06' AND g.saved = 1
                """); var r = tra.executeQuery()) {
            if (!r.next()) throw new AssertionError("Thiếu kết quả đếm điểm");
            return r.getInt(1);
        }
    }

    private static void phim(JComponent man, String phim) {
        Object khoa = man.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(KeyStroke.getKeyStroke(phim));
        var hanh_dong = man.getActionMap().get(khoa);
        hanh_dong.actionPerformed(new ActionEvent(man, ActionEvent.ACTION_PERFORMED, phim));
    }

    private static void doi(BooleanSupplier dieu_kien, String loi) throws Exception {
        long han = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(15);
        do {
            FutureTask<Boolean> thu = new FutureTask<>(dieu_kien::getAsBoolean);
            EventQueue.invokeAndWait(thu);
            if (thu.get()) return;
            Thread.sleep(25);
        } while (System.nanoTime() < han);
        throw new AssertionError(loi);
    }

    private static void kiem_tra(boolean dung, String loi) {
        if (!dung) throw new AssertionError(loi);
    }
}
