package tetris;

import tetris.controller.ctrl_app;
import tetris.ui.animation.effects;
import tetris.ui.screen.controls;
import tetris.ui.screen.game;
import tetris.ui.screen.help;
import tetris.ui.screen.leaderboard;
import tetris.ui.screen.menu;
import tetris.ui.screen.settings;
import tetris.ui.theme.theme;

//hien_man(ten): chuyển màn có hiệu ứng mờ dần; tên màn là các hằng man_*.
//dat_toan_man_hinh(bat): bật/tắt toàn màn hình, màn game luôn nằm giữa. bao(chu): hiện thông báo ngắn.
public class app extends javax.swing.JFrame {
    public static final String man_menu = "menu", man_choi = "choi", man_xep_hang = "xep_hang",
            man_huong_dan = "huong_dan", man_cai_dat = "cai_dat", man_phim = "phim";

    public final menu menu = new menu();
    public final game choi = new game();
    public final leaderboard xep_hang = new leaderboard();
    public final help huong_dan = new help();
    public final settings cai_dat = new settings();
    public final controls phim = new controls();
    private final effects hieu_ung = new effects();
    private javax.swing.JComponent man_dang_hien;
    private boolean toan_man_hinh;

    public final ctrl_app dk;

    public app() {
        initComponents();
        getContentPane().add(menu, man_menu);
        getContentPane().add(choi, man_choi);
        getContentPane().add(xep_hang, man_xep_hang);
        getContentPane().add(huong_dan, man_huong_dan);
        getContentPane().add(cai_dat, man_cai_dat);
        getContentPane().add(phim, man_phim);
        getContentPane().setBackground(tetris.ui.theme.theme.nen_0);
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                can_giua();
            }
        });
        setGlassPane(hieu_ung);
        pack();
        setLocationRelativeTo(null);
        man_dang_hien = menu;
        dk = new ctrl_app(this);
        dk.bat_dau();
    }

    private javax.swing.JComponent man(String ten) {
        switch (ten) {
            case man_choi: return choi;
            case man_xep_hang: return xep_hang;
            case man_huong_dan: return huong_dan;
            case man_cai_dat: return cai_dat;
            case man_phim: return phim;
            default: return menu;
        }
    }

    public void hien_man(String ten) {
        hieu_ung.mo_cheo(man_dang_hien);
        ((java.awt.CardLayout) getContentPane().getLayout()).show(getContentPane(), ten);
        man_dang_hien = man(ten);
    }

    public void bao(String chu) {
        hieu_ung.thong_bao(chu);
    }

    private void can_giua() {
        java.awt.Container c = getContentPane();
        int x = Math.max(0, (c.getWidth() - menu.getPreferredSize().width) / 2);
        int y = Math.max(0, (c.getHeight() - menu.getPreferredSize().height) / 2);
        ((javax.swing.JComponent) c).setBorder(javax.swing.BorderFactory.createEmptyBorder(y, x, y, x));
        c.revalidate();
    }

    public void dat_toan_man_hinh(boolean bat) {
        if (bat == toan_man_hinh) {
            return;
        }
        toan_man_hinh = bat;
        java.awt.GraphicsDevice may = getGraphicsConfiguration().getDevice();
        boolean dang_hien = isVisible();
        dispose();
        setUndecorated(bat);
        if (bat) {
            if (may.isFullScreenSupported()) {
                may.setFullScreenWindow(this);
            } else {
                setBounds(getGraphicsConfiguration().getBounds());
            }
        } else {
            if (may.getFullScreenWindow() == this) {
                may.setFullScreenWindow(null);
            }
            ((javax.swing.JComponent) getContentPane()).setBorder(null);
            pack();
            setLocationRelativeTo(null);
        }
        if (dang_hien || bat) {
            setVisible(true);
        }
        can_giua();
        toFront();
        requestFocus();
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
