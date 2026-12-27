package tetris.controller;

import tetris.core.model.setting;
import tetris.infrastructure.audio.sound;
import tetris.ui.screen.settings;
import tetris.ui.theme.theme;

/**
 * M07 - Controller màn Cài đặt: ↑/↓ chọn dòng, ←/→ đổi giá trị,
 * ENTER lưu, ESC hủy thay đổi, R về mặc định. Dữ liệu nằm trong core/model/setting.
 */
public class ctrl_settings {
    private final settings man;
    private final setting m;
    private final ctrl_app dk;
    private setting truoc_khi_mo;
    private boolean dang_dong;

    public ctrl_settings(settings man, setting m, ctrl_app dk) {
        this.man = man;
        this.m = m;
        this.dk = dk;
        gan_phim();
    }

    public void khi_mo() {
        dang_dong = false;
        truoc_khi_mo = m.ban_sao();
        man.hien_gia_tri(m);
        man.khi_hien();
    }

    private void gan_phim() {
        theme.phim(man, "UP", () -> {
            sound.phat("menu_move");
            man.chon((man.dang_chon() + setting.so_dong - 1) % setting.so_dong);
        });
        theme.phim(man, "DOWN", () -> {
            sound.phat("menu_move");
            man.chon((man.dang_chon() + 1) % setting.so_dong);
        });
        theme.phim(man, "LEFT", () -> doi(-1));
        theme.phim(man, "RIGHT", () -> doi(1));
        theme.phim(man, "R", () -> {
            m.mac_dinh();
            sound.dat_am_luong(m.hieu_ung);
            sound.phat("reset");
            man.hien_gia_tri(m);
            man.bao_mac_dinh();
        });
        theme.phim(man, "ENTER", () -> {
            if (dang_dong) return;
            sound.phat("menu_select");
            man.loe();
            dong_sau(160);
        });
        theme.phim(man, "ESCAPE", () -> {
            if (dang_dong) return;
            sound.phat("menu_back");
            boolean co_doi = false;
            for (int dong : new int[]{0, 1, 2, 4}) {
                if (m.gia_tri_so(dong) != truoc_khi_mo.gia_tri_so(dong)) {
                    co_doi = true;
                    man.bao_huy(dong);
                }
            }
            m.chep_tu(truoc_khi_mo);
            man.hien_gia_tri(m);
            dong_sau(co_doi ? 260 : 120);
        });
    }

    private void doi(int huong) {
        int dong = man.dang_chon();
        boolean da_doi = m.doi(dong, huong);
        man.hien_gia_tri(m);
        if (dong == 1 && da_doi) sound.dat_am_luong(m.hieu_ung);
        sound.phat(da_doi ? "value_change" : "value_limit");
        man.bao_doi(dong, huong, da_doi);
    }

    private void dong_sau(int ms) {
        if (tetris.ui.animation.effects.giam_chuyen_dong()) {
            dk.quay_lai();
            return;
        }
        dang_dong = true;
        javax.swing.Timer t = new javax.swing.Timer(ms, e -> {
            dang_dong = false;
            dk.quay_lai();
        });
        t.setRepeats(false);
        t.start();
    }
}
