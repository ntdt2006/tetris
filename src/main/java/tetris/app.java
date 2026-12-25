package tetris;

import tetris.screen.game;
import tetris.screen.help;
import tetris.screen.leaderboard;
import tetris.screen.menu;
import tetris.screen.settings;
import tetris.view.effects;
import tetris.view.theme;

public class app extends javax.swing.JFrame {
    public static final String man_menu = "menu", man_choi = "choi", man_xep_hang = "xep_hang",
            man_huong_dan = "huong_dan", man_cai_dat = "cai_dat";

    public final menu menu = new menu();
    public final game choi = new game();
    public final leaderboard xep_hang = new leaderboard();
    public final help huong_dan = new help();
    public final settings cai_dat = new settings();
    private final effects hieu_ung = new effects();

    private javax.swing.JComponent man_dang_hien;
    private String man_hien_tai = man_menu, man_truoc = man_menu;
    private int hang_moi = 0;

    public app() {
        initComponents();
        menu.dat_frame(this);
        choi.dat_frame(this);
        xep_hang.dat_frame(this);
        huong_dan.dat_frame(this);
        cai_dat.dat_frame(this);
        xep_hang.khi_xoa(() -> new Thread(() -> {
            db.xoa_bang();
            nap_ky_luc();
        }, "xoa_bang").start());
        getContentPane().add(menu, man_menu);
        getContentPane().add(choi, man_choi);
        getContentPane().add(xep_hang, man_xep_hang);
        getContentPane().add(huong_dan, man_huong_dan);
        getContentPane().add(cai_dat, man_cai_dat);
        setGlassPane(hieu_ung);
        pack();
        setLocationRelativeTo(null);
        man_dang_hien = menu;
        ap_dung_cai_dat();
        menu.khi_hien();
        nap_ky_luc();
    }

    public void ap_dung_cai_dat() {
        effects.dat_giam_chuyen_dong(cai_dat.giam_chuyen_dong);
        choi.gieng().dat_giam_chuyen_dong(cai_dat.giam_chuyen_dong);
        choi.gieng().dat_hien_luoi(cai_dat.luoi);
        choi.dat_ky_hieu(cai_dat.mu_mau);
        if (choi.dieu_khien() != null) {
            choi.dieu_khien().dat_das(cai_dat.das);
        }
    }

    public void nap_ky_luc() {
        new Thread(() -> {
            String[] k = db.ky_luc();
            java.awt.EventQueue.invokeLater(() -> {
                menu.dat_ky_luc(k == null ? null : k[0], k == null ? null : k[1]);
                choi.dat_ky_luc(k == null ? "0" : k[0]);
            });
        }, "nap_ky_luc").start();
    }

    public void nap_xep_hang() {
        int hang = hang_moi;
        hang_moi = 0;
        new Thread(() -> {
            String[][] ds = db.bang_xep_hang();
            java.awt.EventQueue.invokeLater(() -> xep_hang.dat_danh_sach(ds == null ? new String[0][] : ds, hang));
        }, "nap_xep_hang").start();
    }

    private javax.swing.JComponent man(String ten) {
        switch (ten) {
            case man_choi: return choi;
            case man_xep_hang: return xep_hang;
            case man_huong_dan: return huong_dan;
            case man_cai_dat: return cai_dat;
            default: return menu;
        }
    }

    public void mo_man(String ten) {
        boolean tu_cai_dat_ve_choi = man_hien_tai.equals(man_cai_dat) && ten.equals(man_choi);
        switch (ten) {
            case man_menu: menu.khi_hien(); nap_ky_luc(); break;
            case man_choi: if (!tu_cai_dat_ve_choi) choi.bat_dau(); break;
            case man_cai_dat: cai_dat.khi_hien(); break;
            case man_xep_hang: xep_hang.khi_hien(); nap_xep_hang(); break;
            case man_huong_dan: huong_dan.khi_hien(); break;
            default: break;
        }
        hieu_ung.mo_cheo(man_dang_hien);
        ((java.awt.CardLayout) getContentPane().getLayout()).show(getContentPane(), ten);
        man_dang_hien = man(ten);
        man_truoc = man_hien_tai;
        man_hien_tai = ten;
    }

    public void quay_lai() {
        ap_dung_cai_dat();
        mo_man(man_truoc.equals(man_choi) ? man_choi : man_menu);
    }

    public void mo_xep_hang(int hang_moi) {
        this.hang_moi = hang_moi;
        mo_man(man_xep_hang);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Tetris – Nhóm 16");
        setResizable(false);
        getContentPane().setLayout(new java.awt.CardLayout());

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    public static void main(String args[]) {
        theme.nap_font();
        java.awt.EventQueue.invokeLater(() -> new app().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
