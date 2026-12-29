package tetris.controller;

import java.sql.SQLException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import javax.swing.SwingWorker;
import tetris.core.model.score;
import tetris.core.rule.loop;
import tetris.infrastructure.audio.sound;
import tetris.infrastructure.persistence.db;
import tetris.infrastructure.persistence.result;
import tetris.ui.screen.game;

/**
 * M06 - Ghi kết quả ván vào SQL Server, ctrl_game gọi ở hai lúc:
 * khi_ket_thuc: lúc Game Over, ghi ván chưa có tên (sp_save_game) ở luồng nền.
 * luu(ten): khi chọn "Lưu điểm", gắn tên vào ván đó (sp_save_score) rồi mở bảng xếp hạng ở hạng vừa đạt.
 * Nếu lúc Game Over chưa ghi được ván (mất kết nối), luu(ten) ghi cả ván và tên trong một giao dịch.
 */
final class ctrl_score {
    private final ctrl_app dk;
    private final game man;
    private final loop van;
    private CompletableFuture<Integer> ma_van = CompletableFuture.completedFuture(null);
    private result ket_qua;
    private int lan_van;
    private boolean dang_luu;

    ctrl_score(ctrl_app dk, game man, loop van) {
        this.dk = dk;
        this.man = man;
        this.van = van;
    }

    void khi_ket_thuc() {
        lan_van++;
        dang_luu = false;
        ket_qua = tao_ket_qua();
        result kq = ket_qua;
        ma_van = kq == null ? CompletableFuture.completedFuture(null) : CompletableFuture.supplyAsync(() -> {
            try {
                return db.luu_van(kq);
            } catch (SQLException e) {
                System.err.println("[CSDL] Chưa ghi được ván lúc Game Over, SQLState=" + e.getSQLState());
                return null;
            }
        });
    }

    void luu(String ten) {
        if (dang_luu) return;
        if (ket_qua == null) {
            bao_loi("Không có kết quả ván để lưu");
            return;
        }
        dang_luu = true;
        int lan = lan_van;
        result kq = ket_qua;
        CompletableFuture<Integer> cho = ma_van;
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                Integer ma = cho.get();
                return ma != null ? db.luu_ten(ma, ten) : db.luu_diem(ten, kq);
            }

            @Override
            protected void done() {
                hoan_tat(this, lan);
            }
        }.execute();
    }

    private result tao_ket_qua() {
        loop.bang_diem d = van.diem();
        if (d == null) return null;
        int combo = d instanceof score s ? s.combo_lon_nhat() : d.combo();
        long giay = van.thoi_gian_ms() / 1000;
        try {
            return new result(van.do_kho(), loop.level_dau[van.do_kho()], d.diem(), d.level(), d.hang(),
                    d.so_tetris(), combo, (int) Math.min(Integer.MAX_VALUE, giay));
        } catch (IllegalArgumentException e) {
            System.err.println("[CSDL] Kết quả ván không hợp lệ, bỏ qua: " + e.getMessage());
            return null;
        }
    }

    private void hoan_tat(SwingWorker<Integer, Void> tac_vu, int lan) {
        if (lan != lan_van) return;
        dang_luu = false;
        boolean con_hien = man.game_over.isShowing();
        try {
            int hang = tac_vu.get();
            dk.nap_ky_luc();
            if (con_hien) {
                sound.phat("save_score");
                man.dong_hop();
                dk.mo_xep_hang(hang);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            if (con_hien) bao_loi("Lưu điểm bị gián đoạn");
        } catch (ExecutionException e) {
            Throwable nguyen_nhan = e.getCause();
            if (nguyen_nhan instanceof IllegalArgumentException) {
                if (con_hien) bao_loi("Tên người chơi có ký tự không hợp lệ");
                return;
            }
            if (nguyen_nhan instanceof SQLException loi) {
                System.err.println("[CSDL] Lỗi lưu điểm, SQLState=" + loi.getSQLState() + ", mã=" + loi.getErrorCode());
            } else {
                System.err.println("[CSDL] Lỗi lưu điểm: " + nguyen_nhan.getClass().getSimpleName());
            }
            if (con_hien) bao_loi("Không lưu được điểm. Kiểm tra kết nối SQL Server.");
        }
    }

    private void bao_loi(String chu) {
        sound.phat("error");
        dk.khung.bao(chu);
    }
}
