package tetris.controller;

import tetris.app;
import tetris.infrastructure.audio.sound;
import tetris.infrastructure.persistence.db;
import tetris.ui.screen.leaderboard;
import tetris.ui.theme.theme;

/**
 * M06 - Controller màn Bảng xếp hạng: đọc danh sách từ database, đánh dấu hạng mới,
 * ENTER chơi ngay, Delete/Backspace hỏi rồi xóa bảng (↑/↓ hoặc W/S để chọn trong hộp hỏi), ESC quay lại.
 */
public class ctrl_leaderboard {
    private final leaderboard man;
    private final ctrl_app dk;
    private int hang_moi;

    public ctrl_leaderboard(leaderboard man, ctrl_app dk) {
        this.man = man;
        this.dk = dk;
        gan_phim();
    }

    public void dat_hang_moi(int hang) {
        hang_moi = hang;
    }

    public void khi_mo() {
        man.khi_hien();
        int hang = hang_moi;
        hang_moi = 0;
        new Thread(() -> {
            String[][] ds = db.bang_xep_hang();
            java.awt.EventQueue.invokeLater(() -> {
                if (ds == null) man.bao_mat_ket_noi();
                else man.dat_danh_sach(ds, hang);
            });
        }, "nap_xep_hang").start();
    }

    private boolean dang_hoi() {
        return man.hoi_xoa.isVisible();
    }

    private void gan_phim() {
        theme.phim(man, "ENTER", () -> {
            if (!dang_hoi()) {
                sound.phat("menu_select");
                dk.mo_man(app.man_choi);
            } else if (man.hoi_xoa.dang_chon() == 1) xoa_bang();
            else dong_hoi();
        });
        theme.phim(man, "ESCAPE", () -> {
            if (dang_hoi()) dong_hoi();
            else {
                sound.phat("menu_back");
                dk.mo_man(app.man_menu);
            }
        });
        theme.phim_huong(man, "UP", () -> {
            if (dang_hoi()) {
                sound.phat("menu_move");
                man.hoi_xoa.len();
            }
        });
        theme.phim_huong(man, "DOWN", () -> {
            if (dang_hoi()) {
                sound.phat("menu_move");
                man.hoi_xoa.xuong();
            }
        });
        theme.phim(man, "DELETE", this::bam_xoa);
        theme.phim(man, "BACK_SPACE", this::bam_xoa);
    }

    private void bam_xoa() {
        if (!dang_hoi() && man.co_du_lieu()) {
            sound.phat("dialog_open");
            man.mo_hoi_xoa();
        }
    }

    private void dong_hoi() {
        sound.phat("menu_back");
        man.hoi_xoa.setVisible(false);
    }

    private void xoa_bang() {
        sound.phat("clear_board");
        new Thread(() -> {
            db.xoa_bang();
            dk.nap_ky_luc();
        }, "xoa_bang").start();
        man.xoa_het();
    }
}
