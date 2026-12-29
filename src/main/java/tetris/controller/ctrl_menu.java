package tetris.controller;

import tetris.app;
import tetris.infrastructure.audio.sound;
import tetris.ui.screen.menu;
import tetris.ui.theme.theme;

/**
 * M01 - Controller màn Menu: ↑/↓ hoặc W/S chọn mục, ENTER mở màn,
 * phím tắt H / F1 / O, ESC hỏi thoát game.
 */
public class ctrl_menu {
    private static final String[] man_cua_muc = {app.man_choi, app.man_xep_hang, app.man_huong_dan, app.man_cai_dat};

    private final menu man;
    private final ctrl_app dk;

    public ctrl_menu(menu man, ctrl_app dk) {
        this.man = man;
        this.dk = dk;
        gan_phim();
    }

    public void khi_mo() {
        man.khi_hien();
        dk.nap_ky_luc();
    }

    private boolean dang_hoi() {
        return man.hoi_thoat.isVisible();
    }

    private void gan_phim() {
        theme.phim_huong(man, "UP", () -> {
            sound.phat("menu_move");
            if (dang_hoi()) man.hoi_thoat.len();
            else man.chon((man.dang_chon() + 4) % 5);
        });
        theme.phim_huong(man, "DOWN", () -> {
            sound.phat("menu_move");
            if (dang_hoi()) man.hoi_thoat.xuong();
            else man.chon((man.dang_chon() + 1) % 5);
        });
        theme.phim(man, "ENTER", () -> {
            if (!dang_hoi()) chon_muc(man.dang_chon());
            else if (man.hoi_thoat.dang_chon() == 1) System.exit(0);
            else dong_hoi();
        });
        theme.phim(man, "H", () -> { if (!dang_hoi()) chon_muc(1); });
        theme.phim(man, "F1", () -> { if (!dang_hoi()) chon_muc(2); });
        theme.phim(man, "O", () -> { if (!dang_hoi()) chon_muc(3); });
        theme.phim(man, "ESCAPE", () -> {
            if (dang_hoi()) dong_hoi();
            else chon_muc(4);
        });
    }

    private void dong_hoi() {
        sound.phat("menu_back");
        man.hoi_thoat.setVisible(false);
    }

    private void chon_muc(int i) {
        sound.phat(i < man_cua_muc.length ? "menu_select" : "dialog_open");
        man.kich_hoat(i, () -> {
            if (i < man_cua_muc.length) dk.mo_man(man_cua_muc[i]);
            else man.hoi_thoat.mo();
        });
    }
}
