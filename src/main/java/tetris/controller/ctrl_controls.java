package tetris.controller;

import java.awt.event.KeyEvent;
import tetris.core.model.keymap;
import tetris.infrastructure.audio.sound;
import tetris.ui.component.key;
import tetris.ui.screen.controls;
import tetris.ui.theme.theme;

/**
 * M03 - Controller màn Thiết lập bàn phím: ↑/↓ (W/S) chọn thao tác, ←/→ (A/D) chọn phím chính hoặc phụ,
 * ENTER rồi bấm phím mới để gán, DELETE xóa phím, R về mặc định, ESC quay lại Cài đặt.
 * Sửa thẳng vào keymap của cài đặt đang mở; ESC ở màn Cài đặt sẽ hoàn tác cả phần này.
 */
public class ctrl_controls {
    private final controls man;
    private final ctrl_app dk;
    private keymap k;
    private boolean dang_cho;

    public ctrl_controls(controls man, ctrl_app dk) {
        this.man = man;
        this.dk = dk;
        gan_phim();
        java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(this::bat_phim);
    }

    public void khi_mo(keymap k) {
        this.k = k;
        dang_cho = false;
        man.cho_phim(false, k);
        man.khi_hien();
    }

    private void gan_phim() {
        theme.phim_huong(man, "UP", () -> di(-1, 0));
        theme.phim_huong(man, "DOWN", () -> di(1, 0));
        theme.phim_huong(man, "LEFT", () -> di(0, -1));
        theme.phim_huong(man, "RIGHT", () -> di(0, 1));
        theme.phim(man, "ENTER", () -> {
            sound.phat("menu_select");
            dang_cho = true;
            man.loe();
            man.cho_phim(true, k);
            man.bao("Bấm phím mới cho \"" + keymap.ten_viec[man.dong()] + "\". ESC để thôi.", false);
        });
        theme.phim(man, "DELETE", this::xoa);
        theme.phim(man, "BACK_SPACE", this::xoa);
        theme.phim(man, "R", () -> {
            k.ve_mac_dinh();
            sound.phat("reset");
            man.hien_phim(k);
            man.loe();
            man.bao("Đã đưa mọi phím về mặc định.", false);
        });
        theme.phim(man, "ESCAPE", () -> {
            sound.phat("menu_back");
            dk.dong_phim();
        });
    }

    private void di(int d, int c) {
        sound.phat("menu_move");
        int so = keymap.viec.length;
        man.chon((man.dong() + d + so) % so, (man.cot() + c + 2) % 2);
    }

    private void xoa() {
        int i = man.dong(), j = man.cot();
        if (k.xoa(i, j)) {
            sound.phat("type_delete");
            man.hien_phim(k);
            man.bao("Đã xóa phím của \"" + keymap.ten_viec[i] + "\".", false);
        } else {
            sound.phat("value_limit");
            man.rung_o();
            man.bao(k.phim[i][j].isEmpty() ? "Ô này chưa có phím." : "Mỗi thao tác cần ít nhất một phím.", true);
        }
    }

    private boolean bat_phim(KeyEvent e) {
        if (!dang_cho || !man.isShowing()) {
            return false;
        }
        if (e.getID() != KeyEvent.KEY_PRESSED) {
            return true;
        }
        String p = controller.ten_phim(e.getKeyCode());
        dang_cho = false;
        if (p == null || p.equals("UNDEFINED") || p.equals("ESCAPE")) {
            sound.phat("menu_back");
            man.cho_phim(false, k);
            man.bao(p == null || p.equals("UNDEFINED") ? "Không nhận ra phím này." : "Đã thôi, giữ phím cũ.", p != null && !p.equals("ESCAPE"));
            return true;
        }
        if (keymap.danh_rieng.contains(p)) {
            sound.phat("error");
            man.cho_phim(false, k);
            man.rung_o();
            man.bao("Phím " + key.chu(p) + " dành riêng cho " + (p.equals("N") ? "tắt tiếng" : p.equals("ENTER") ? "chọn mục" : "tạm dừng và thoát") + ".", true);
            return true;
        }
        int i = man.dong(), j = man.cot();
        int[] cu = k.dat(i, j, p);
        sound.phat("value_change");
        man.cho_phim(false, k);
        man.sang_o(i, j);
        if (cu != null) {
            man.sang_o(cu[0], cu[1]);
            man.bao("Đã đổi chỗ với \"" + keymap.ten_viec[cu[0]] + "\".", false);
        } else {
            man.bao("\"" + keymap.ten_viec[i] + "\": " + key.chu(p) + ".", false);
        }
        return true;
    }
}
