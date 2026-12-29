package tetris.controller;

import tetris.app;
import tetris.core.model.matrix;
import tetris.core.model.score;
import tetris.core.model.setting;
import tetris.infrastructure.audio.sound;
import tetris.infrastructure.persistence.db;
import tetris.infrastructure.persistence.setting_store;
import tetris.ui.animation.effects;

/**
 * Controller gốc: tạo controller của từng màn, gắn bàn chơi (M02 matrix) và bảng điểm (M05 score) vào vòng lặp (M04),
 * nạp cài đặt (M07) lúc mở game, chuyển màn, áp dụng cài đặt, phím N tắt/mở tiếng ở mọi màn.
 */
public class ctrl_app {
    public final app khung;
    public final setting cai_dat = new setting();
    public final setting_store kho_cai_dat = setting_store.mac_dinh();
    public final ctrl_menu menu;
    public final ctrl_game choi;
    public final ctrl_leaderboard xep_hang;
    public final ctrl_help huong_dan;
    public final ctrl_settings cai_dat_dk;
    public final ctrl_controls phim_dk;

    private String man_hien_tai = app.man_menu, man_truoc = app.man_menu;

    public ctrl_app(app khung) {
        this.khung = khung;
        cai_dat.chep_tu(kho_cai_dat.nap_tep());
        menu = new ctrl_menu(khung.menu, this);
        choi = new ctrl_game(khung.choi, this);
        choi.van.dat_ban_choi(new matrix(khung.choi.gieng(), () -> cai_dat.bong_khoi, choi.van::trang_thai));
        choi.van.dat_bang_diem(new score());
        xep_hang = new ctrl_leaderboard(khung.xep_hang, this);
        huong_dan = new ctrl_help(khung.huong_dan, this);
        cai_dat_dk = new ctrl_settings(khung.cai_dat, cai_dat, this);
        phim_dk = new ctrl_controls(khung.phim, this);
        for (javax.swing.JComponent man : new javax.swing.JComponent[]{khung.menu, khung.choi, khung.xep_hang,
            khung.huong_dan, khung.cai_dat, khung.phim}) {
            tetris.ui.theme.theme.phim(man, "N", this::tat_mo_tieng);
        }
    }

    private void tat_mo_tieng() {
        if (choi.dang_go_ten()) {
            return;
        }
        boolean tat = !sound.dang_tat_tieng();
        if (!tat) {
            sound.dat_tat_tieng(false);
            sound.phat("menu_select");
        } else {
            sound.phat("menu_back");
            sound.dat_tat_tieng(true);
        }
        khung.bao(tat ? "Đã tắt tiếng · N để bật lại" : "Đã bật tiếng");
    }

    public void bat_dau() {
        new Thread(() -> {
            sound.nap();
            sound.dat_am_luong(cai_dat.hieu_ung);
        }, "nap_am_thanh").start();
        ap_dung_cai_dat();
        menu.khi_mo();
        sound.nhac(sound.nhac_menu);
        new Thread(() -> {
            setting moi = kho_cai_dat.nap_db();
            if (moi != null) {
                java.awt.EventQueue.invokeLater(() -> {
                    if (man_hien_tai.equals(app.man_menu)) {
                        cai_dat.chep_tu(moi);
                        ap_dung_cai_dat();
                    }
                });
            }
        }, "nap_cai_dat").start();
    }

    public void mo_man(String ten) {
        boolean tu_cai_dat_ve_choi = man_hien_tai.equals(app.man_cai_dat) && ten.equals(app.man_choi);
        switch (ten) {
            case app.man_menu: menu.khi_mo(); break;
            case app.man_choi: choi.khi_mo(tu_cai_dat_ve_choi); break;
            case app.man_cai_dat: cai_dat_dk.khi_mo(); break;
            case app.man_xep_hang: xep_hang.khi_mo(); break;
            case app.man_huong_dan: huong_dan.khi_mo(); break;
            default: break;
        }
        boolean trong_van = ten.equals(app.man_choi)
                || (ten.equals(app.man_cai_dat) && man_hien_tai.equals(app.man_choi));
        if (!trong_van) {
            sound.nhac(ten.equals(app.man_xep_hang) ? sound.nhac_ket_qua : sound.nhac_menu);
        }
        khung.hien_man(ten);
        man_truoc = man_hien_tai;
        man_hien_tai = ten;
    }

    public void quay_lai() {
        ap_dung_cai_dat();
        mo_man(man_truoc.equals(app.man_choi) ? app.man_choi : app.man_menu);
    }

    public void mo_phim(tetris.core.model.keymap k) {
        phim_dk.khi_mo(k);
        khung.hien_man(app.man_phim);
    }

    public void dong_phim() {
        cai_dat_dk.khi_ve_tu_phim();
        khung.hien_man(app.man_cai_dat);
    }

    public void mo_xep_hang(int hang_moi) {
        xep_hang.dat_hang_moi(hang_moi);
        mo_man(app.man_xep_hang);
    }

    public void ap_dung_cai_dat() {
        effects.dat_giam_chuyen_dong(cai_dat.giam_chuyen_dong);
        khung.choi.gieng().dat_giam_chuyen_dong(cai_dat.giam_chuyen_dong);
        khung.choi.gieng().dat_hien_luoi(cai_dat.luoi);
        khung.choi.dat_ky_hieu(cai_dat.mu_mau);
        choi.dat_das(cai_dat.das);
        choi.dat_arr(cai_dat.arr);
        choi.dat_phim(cai_dat.phim);
        khung.huong_dan.hien_phim(cai_dat.phim);
        khung.choi.hien_phim_giu(cai_dat.phim.phim[cai_dat.phim.vi_tri_viec("giu")][0]);
        khung.dat_toan_man_hinh(cai_dat.toan_man_hinh);
        sound.dat_am_luong(cai_dat.hieu_ung);
        sound.dat_am_luong_nhac(cai_dat.nhac_nen);
        if (choi.van.ban() instanceof matrix ban) ban.hien_lai();
    }

    public void nap_ky_luc() {
        new Thread(() -> {
            String[] k = db.ky_luc();
            java.awt.EventQueue.invokeLater(() -> {
                khung.menu.dat_ky_luc(k == null ? null : k[0], k == null ? null : k[1]);
                khung.choi.dat_ky_luc(k == null ? "0" : k[0]);
            });
        }, "nap_ky_luc").start();
    }
}