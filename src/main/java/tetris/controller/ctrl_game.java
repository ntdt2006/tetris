package tetris.controller;

import javax.swing.Timer;
import tetris.app;
import tetris.core.rule.loop;
import tetris.infrastructure.audio.sound;
import tetris.infrastructure.persistence.db;
import tetris.ui.screen.game;
import tetris.ui.theme.theme;

/**
 * M04: nối phím, bộ đếm thời gian và luật (core/rule/loop) với màn game.
 * Giữ 2 bộ đếm: trọng lực (khối rơi) và đồng hồ; xử lý P/F1, ESC, R, M, ENTER và các hộp thoại.
 * Nhận sự kiện từ loop (loop.nghe) để cập nhật điểm, hàng chờ, level, Game Over.
 * Chuyển thao tác của M03 (controller.hanh_dong) sang loop.
 */
public class ctrl_game implements loop.nghe, controller.hanh_dong {
    private final game man;
    private final ctrl_app dk;
    public final loop van = new loop(this);
    private final controller dk_khoi = new controller(this);
    private final Timer trong_luc = new Timer(loop.toc_do_mac_dinh, e -> roi());
    private boolean vua_tha;
    private final Timer dong_ho = new Timer(250, e -> hien_thoi_gian());
    private int con_dem;
    private final Timer tieng_dem = new Timer(1000, e -> dem_tiep());

    public ctrl_game(game man, ctrl_app dk) {
        this.man = man;
        this.dk = dk;
        dk_khoi.dat_cho_phep(() -> van.dang_choi() && man.isShowing() && !man.co_hop()
                && !man.gieng().dang_chay_hieu_ung());
        dk_khoi.gan(man, java.util.Set.of("UP", "DOWN", "S", "C"));
        gan_phim();
    }

    public void khi_mo(boolean tu_cai_dat_ve) {
        if (!tu_cai_dat_ve) {
            bat_dau();
        }
    }

    public void dat_das(int ms) {
        dk_khoi.dat_das(ms);
    }

    private void bat_dau() {
        dung_het();
        van.dat_do_kho(dk.cai_dat.do_kho);
        van.bat_dau();
        man.bat_dau();
        khi_doi_diem();
        con_dem = 3;
        sound.phat("countdown");
        tieng_dem.restart();
        man.gieng().dem_nguoc(this::vao_choi);
    }

    private void dem_tiep() {
        if (--con_dem > 0) {
            sound.phat("countdown");
        } else {
            tieng_dem.stop();
        }
    }

    private void vao_choi() {
        if (!van.vao_choi() || !van.dang_choi()) {
            return;
        }
        sound.phat("go");
        dat_toc_do();
        trong_luc.restart();
        dong_ho.restart();
        dk_khoi.bat_dau();
        if (man.co_hop()) {
            tam_dung();
        }
    }

    private void tam_dung() {
        if (van.tam_dung()) {
            dung_nhip();
        }
    }

    private void dung_nhip() {
        trong_luc.stop();
        dong_ho.stop();
        dk_khoi.dung();
        hien_thoi_gian();
    }

    private void dung_het() {
        dung_nhip();
        tieng_dem.stop();
        man.gieng().dat_dem_nguoc(0);
        van.dung_het();
    }

    private void roi() {
        if (!man.co_hop() && !man.gieng().dang_chay_hieu_ung()) {
            van.roi();
        }
    }

    private void dat_toc_do() {
        trong_luc.setDelay(van.toc_do_ms());
        dk_khoi.dat_trong_luc(van.toc_do_ms());
    }

    private void hien_thoi_gian() {
        long s = van.thoi_gian_ms() / 1000;
        man.dat_thoi_gian(String.format("%02d:%02d", s / 60, s % 60));
    }

    @Override
    public void khi_doi_diem() {
        loop.bang_diem d = van.diem();
        if (d == null) {
            return;
        }
        man.dat_diem(d.diem());
        man.dat_level(d.level(), d.con_thieu());
        man.dat_hang(d.hang());
        man.dat_chuoi(d.combo(), d.b2b());
    }

    @Override
    public void khi_doi_hang_cho() {
        char[] t = van.ban().tiep_theo();
        man.dat_tiep_theo(t.length > 0 ? t[0] : 0, t.length > 1 ? t[1] : 0, t.length > 2 ? t[2] : 0);
        man.dat_giu(van.ban().khoi_giu(), van.da_giu());
    }

    @Override
    public void khi_khoi_moi() {
        dk_khoi.khoi_moi();
    }

    @Override
    public void khi_xoa_hang(int so_hang) {
        sound.phat(so_hang >= 4 ? "tetris" : "line_clear");
    }

    @Override
    public void khi_len_level(int level) {
        sound.phat("level_up");
        man.gieng().len_level(level);
        dat_toc_do();
    }

    @Override
    public void khi_ket_thuc() {
        sound.phat("game_over");
        dung_nhip();
        man.gieng().khi_thua(() -> new Thread(this::mo_ket_qua, "xep_hang").start());
    }

    private void mo_ket_qua() {
        loop.bang_diem d = van.diem();
        long so_diem = d == null ? 0 : d.diem();
        long[] top = db.diem_top();
        int hang_xep = loop.hang_xep(so_diem, top);
        long thieu = loop.con_thieu(so_diem, top);
        java.awt.EventQueue.invokeLater(() -> {
            if (hang_xep > 0) sound.phat("new_record");
            man.mo_game_over(hang_xep, d == null ? 1 : d.level(),
                    d == null ? 0 : d.hang(), d == null ? 0 : d.so_tetris(), thieu, so_diem, "");
        });
    }

    @Override
    public char loai_khoi() {
        return van.ban() == null ? 0 : van.ban().loai_khoi();
    }

    @Override
    public int huong() {
        return van.ban() == null ? 0 : van.ban().huong();
    }

    @Override
    public int y() {
        return van.ban() == null ? 0 : van.ban().y();
    }

    @Override
    public boolean di_chuyen(int dx, int dy) {
        boolean duoc = van.ban() != null && van.ban().di_chuyen(dx, dy);
        if (duoc && dx != 0) sound.phat("move");
        return duoc;
    }

    @Override
    public boolean xoay(int huong_moi, int dx, int dy) {
        boolean duoc = van.ban() != null && van.ban().xoay(huong_moi, dx, dy);
        if (duoc) sound.phat("rotate");
        return duoc;
    }

    @Override
    public boolean cham_day() {
        return van.ban() == null || van.ban().cham_day();
    }

    @Override
    public int tha_thang() {
        if (van.ban() == null) return 0;
        vua_tha = true;
        sound.phat("hard_drop");
        return van.ban().tha_thang();
    }

    @Override
    public void khoa() {
        if (!vua_tha && van.ban() != null && van.dang_choi()) sound.phat("lock");
        vua_tha = false;
        van.khoa();
    }

    @Override
    public void giu() {
        boolean truoc = van.da_giu();
        van.giu();
        if (!truoc && van.da_giu()) sound.phat("hold");
    }

    @Override
    public void khi_roi_nhanh(int so_o) {
        van.khi_roi_nhanh(so_o);
    }

    @Override
    public void khi_tha_thang(int so_o) {
        van.khi_tha_thang(so_o);
    }

    private void cho_dieu_khien(String viec) {
        dk_khoi.nhan(viec);
    }

    private void mo_hoi() {
        sound.phat("dialog_open");
        tam_dung();
        man.mo_xac_nhan();
    }

    private void gan_phim() {
        theme.phim(man, "P", this::bam_tam_dung);
        theme.phim(man, "F1", this::bam_tam_dung);
        theme.phim(man, "ENTER", this::chon_muc);
        theme.phim(man, "C", () -> cho_dieu_khien("giu"));
        theme.phim(man, "UP", () -> {
            if (man.co_hop()) sound.phat("menu_move");
            if (man.tam_dung.isVisible()) man.tam_dung.len();
            if (man.game_over.isVisible()) man.game_over.len();
            if (man.xac_nhan.isVisible()) man.xac_nhan.len();
            if (!man.co_hop()) cho_dieu_khien("xoay_phai");
        });
        theme.phim(man, "DOWN", () -> {
            if (man.co_hop()) sound.phat("menu_move");
            if (man.tam_dung.isVisible()) man.tam_dung.xuong();
            if (man.game_over.isVisible()) man.game_over.xuong();
            if (man.xac_nhan.isVisible()) man.xac_nhan.xuong();
            if (!man.co_hop()) cho_dieu_khien("roi_nhanh");
        });
        theme.phim(man, "S", () -> {
            if (man.tam_dung.isVisible()) mo_cai_dat();
            else if (!man.co_hop()) cho_dieu_khien("roi_nhanh");
        });
        theme.phim(man, "R", () -> {
            if (man.tam_dung.isVisible() || man.xac_nhan.isVisible()
                    || (man.game_over.isVisible() && !man.game_over.la_ky_luc())) {
                sound.phat("menu_select");
                choi_lai();
            }
        });
        theme.phim(man, "ESCAPE", () -> {
            if (man.tam_dung.isVisible() || man.game_over.isVisible()) ve_menu();
            else if (man.xac_nhan.isVisible()) tiep_tuc();
            else mo_hoi();
        });
        theme.phim(man, "M", () -> { if (man.xac_nhan.isVisible()) ve_menu(); });
        theme.phim(man, "BACK_SPACE", () -> {
            if (man.game_over.isVisible() && man.game_over.la_ky_luc() && man.game_over.so_ky_tu() > 0) {
                sound.phat("type_delete");
                man.game_over.xoa_chu();
            }
        });
        java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(e -> {
            if (man.isShowing() && man.game_over.isVisible() && man.game_over.la_ky_luc()
                    && e.getID() == java.awt.event.KeyEvent.KEY_TYPED) {
                char c = e.getKeyChar();
                if (Character.isLetterOrDigit(c) || c == ' ' || c == '_' || c == '-') {
                    int dai = man.game_over.so_ky_tu();
                    man.game_over.go_chu(c);
                    sound.phat(man.game_over.so_ky_tu() > dai ? "type" : "error");
                    return true;
                }
            }
            return false;
        });
    }

    private void tiep_tuc() {
        sound.phat("resume");
        man.dong_hop();
        if (van.tiep_tuc()) {
            trong_luc.restart();
            dong_ho.restart();
            dk_khoi.bat_dau();
        }
    }

    private void choi_lai() {
        bat_dau();
    }

    private void ve_menu() {
        sound.phat("menu_back");
        dung_het();
        man.dong_hop();
        dk.mo_man(app.man_menu);
    }

    private void bam_tam_dung() {
        if (man.tam_dung.isVisible()) {
            tiep_tuc();
        } else if (!man.co_hop() && van.dang_choi()) {
            sound.phat("pause");
            tam_dung();
            man.mo_tam_dung();
        }
    }

    private void chon_muc() {
        if (man.tam_dung.isVisible()) {
            switch (man.tam_dung.dang_chon()) {
                case 0: tiep_tuc(); break;
                case 1: sound.phat("menu_select"); choi_lai(); break;
                case 2: mo_cai_dat(); break;
                default: ve_menu();
            }
        } else if (man.game_over.isVisible()) {
            String muc = man.game_over.muc_dang_chon();
            if (muc.equals("Lưu điểm")) {
                if (!man.game_over.ten().isBlank()) {
                    sound.phat("save_score");
                    man.dong_hop();
                    dk.mo_xep_hang(man.game_over.hang_xep());
                } else {
                    sound.phat("error");
                    man.game_over.bao_thieu_ten();
                }
            } else if (muc.equals("Chơi lại")) {
                sound.phat("menu_select");
                choi_lai();
            } else {
                ve_menu();
            }
        } else if (man.xac_nhan.isVisible()) {
            switch (man.xac_nhan.dang_chon()) {
                case 0: tiep_tuc(); break;
                case 1: sound.phat("menu_select"); choi_lai(); break;
                default: ve_menu();
            }
        }
    }

    private void mo_cai_dat() {
        sound.phat("menu_select");
        dk.mo_man(app.man_cai_dat);
    }
}
