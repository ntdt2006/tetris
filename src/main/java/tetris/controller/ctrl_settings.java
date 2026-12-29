package tetris.controller;

import java.io.IOException;
import tetris.core.model.setting;
import tetris.infrastructure.audio.sound;
import tetris.ui.screen.settings;
import tetris.ui.theme.theme;

/**
 * M07 - Controller màn Cài đặt: ↑/↓ (W/S) chọn dòng, ←/→ (A/D) đổi giá trị (xem trước ngay),
 * ENTER lưu, ESC hủy thay đổi, R về mặc định. Ở dòng Thiết lập bàn phím, ENTER hoặc → mở màn đổi phím.
 * Dữ liệu nằm trong core/model/setting; ENTER lưu qua infrastructure/persistence/setting_store (SQL Server, kèm tệp dự phòng).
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

    public void khi_ve_tu_phim() {
        dang_dong = false;
        man.hien_gia_tri(m);
        man.khi_hien(setting.dong_phim);
    }

    private void xem_truoc() {
        sound.dat_am_luong(m.hieu_ung);
        sound.dat_am_luong_nhac(m.nhac_nen);
        dk.khung.dat_toan_man_hinh(m.toan_man_hinh);
    }

    private void gan_phim() {
        theme.phim_huong(man, "UP", () -> {
            sound.phat("menu_move");
            man.chon((man.dang_chon() + setting.so_dong - 1) % setting.so_dong);
        });
        theme.phim_huong(man, "DOWN", () -> {
            sound.phat("menu_move");
            man.chon((man.dang_chon() + 1) % setting.so_dong);
        });
        theme.phim_huong(man, "LEFT", () -> doi(-1));
        theme.phim_huong(man, "RIGHT", () -> {
            if (man.dang_chon() == setting.dong_phim) mo_phim();
            else doi(1);
        });
        theme.phim(man, "R", () -> {
            if (dang_dong) return;
            m.mac_dinh();
            xem_truoc();
            sound.phat("reset");
            man.hien_gia_tri(m);
            man.bao_mac_dinh();
        });
        theme.phim(man, "ENTER", () -> {
            if (dang_dong) return;
            if (man.dang_chon() == setting.dong_phim) {
                mo_phim();
                return;
            }
            if (!luu()) return;
            sound.phat("menu_select");
            man.loe();
            dong_sau(160);
        });
        theme.phim(man, "ESCAPE", () -> {
            if (dang_dong) return;
            sound.phat("menu_back");
            boolean co_doi = false;
            for (int dong = 0; dong < setting.so_dong; dong++) {
                if (m.gia_tri_so(dong) != truoc_khi_mo.gia_tri_so(dong)) {
                    co_doi = true;
                    man.bao_huy(dong);
                }
            }
            if (!m.phim.giong(truoc_khi_mo.phim)) {
                co_doi = true;
                man.bao_huy(setting.dong_phim);
            }
            m.chep_tu(truoc_khi_mo);
            xem_truoc();
            man.hien_gia_tri(m);
            dong_sau(co_doi ? 260 : 120);
        });
    }

    private void doi(int huong) {
        if (dang_dong) return;
        int dong = man.dang_chon();
        boolean da_doi = m.doi(dong, huong);
        man.hien_gia_tri(m);
        if (da_doi) xem_truoc();
        sound.phat(da_doi ? "value_change" : "value_limit");
        man.bao_doi(dong, huong, da_doi);
    }

    private void mo_phim() {
        if (dang_dong) return;
        sound.phat("menu_select");
        man.bao_mo_phim();
        dk.mo_phim(m.phim);
    }

    private boolean luu() {
        try {
            dk.kho_cai_dat.luu(m);
            return true;
        } catch (IOException e) {
            System.err.println("[CÀI ĐẶT] Không ghi được tệp cài đặt: " + e.getClass().getSimpleName());
            sound.phat("error");
            dk.khung.bao("Không lưu được cài đặt. Kiểm tra quyền ghi tệp.");
            return false;
        }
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
