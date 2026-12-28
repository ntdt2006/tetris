package tetris.controller;

import java.awt.event.ActionEvent;
import java.awt.event.HierarchyEvent;
import java.sql.SQLException;
import java.util.concurrent.ExecutionException;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.SwingWorker;
import tetris.core.model.bang_diem;
import tetris.core.rule.loop;
import tetris.infrastructure.audio.sound;
import tetris.infrastructure.persistence.db;
import tetris.infrastructure.persistence.ket_qua_van;
import tetris.ui.screen.game;

/** M06 — Lưu điểm từ hộp Game Over rồi chuyển sang bảng xếp hạng. */
final class ctrl_luu_diem {
    private final ctrl_app dk;
    private final game man;
    private final loop van;
    private boolean dang_luu;
    private long lan_hien_game_over;

    ctrl_luu_diem(ctrl_app dk) {
        this.dk = dk;
        man = dk.khung.choi;
        van = dk.choi.van;
    }

    void gan_phim() {
        man.game_over.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) lan_hien_game_over++;
        });
        // Chỉ tiếp quản Lưu điểm. Các lựa chọn còn lại vẫn dùng hành động Enter của M04.
        Object khoa = man.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(KeyStroke.getKeyStroke("ENTER"));
        Action enter_cu = man.getActionMap().get(khoa);
        man.getActionMap().put(khoa, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (man.isShowing() && man.game_over.isVisible()
                        && "Lưu điểm".equals(man.game_over.muc_dang_chon()) && !man.game_over.ten().isBlank()) {
                    luu();
                } else {
                    enter_cu.actionPerformed(e);
                }
            }
        });
    }

    private void luu() {
        if (dang_luu) return;
        if (!(van.diem() instanceof bang_diem d)) {
            bao_loi("Không có kết quả ván để lưu");
            return;
        }
        long thoi_gian = van.thoi_gian_ms();
        int do_kho = switch (d.level_dau()) {
            case 3 -> 1;
            case 6 -> 2;
            default -> 0;
        };
        ket_qua_van ket_qua = new ket_qua_van(do_kho, d.level_dau(), d.diem(), d.level(), d.hang(),
                d.so_tetris(), d.combo_lon_nhat(), (int) Math.min(Integer.MAX_VALUE, thoi_gian / 1000));
        String ten = man.game_over.ten();
        long lan_hien = lan_hien_game_over;
        dang_luu = true;
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws SQLException {
                return db.luu_diem(ten, ket_qua);
            }

            @Override
            protected void done() {
                hoan_tat(this, lan_hien);
            }
        }.execute();
    }

    private void hoan_tat(SwingWorker<Integer, Void> tac_vu, long lan_hien) {
        dang_luu = false;
        boolean con_hien = man.game_over.isShowing() && lan_hien_game_over == lan_hien;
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
