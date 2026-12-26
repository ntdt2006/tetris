package tetris.ui.dialog;

import tetris.app;
import tetris.ui.theme.theme;

/**
 * M01 - Hộp hỏi thoát game ở Menu (ESC). Giao diện sửa trong exit_dialog.form.
 */
public class exit_dialog extends javax.swing.JPanel {
    private static final int y_muc_dau = 363;
    private int chon = 0;
    private javax.swing.JLabel[] muc, phim_muc;

    public exit_dialog() {
        initComponents();
        theme.gian_chu(lbl_1, 1f);
        theme.gian_chu(lbl_muc_0, 1f);
        theme.gian_chu(lbl_phim_muc_0, 1f);
        theme.gian_chu(lbl_muc_1, 1f);
        theme.gian_chu(lbl_phim_muc_1, 1f);
        muc = new javax.swing.JLabel[]{lbl_muc_0, lbl_muc_1};
        phim_muc = new javax.swing.JLabel[]{lbl_phim_muc_0, lbl_phim_muc_1};
    }

    public int dang_chon() {
        return chon;
    }

    private double tien_do = 1;
    private float do_hien = 1f;
    private long mo_luc;
    private final javax.swing.Timer hien_dan = new javax.swing.Timer(15, e -> {
        tien_do = Math.min(1, (System.currentTimeMillis() - mo_luc) / 480.0);
        do_hien = (float) tetris.ui.animation.effects.cham_dan(Math.min(1, tien_do * 1.4));
        if (tien_do < 1) do_hien = Math.min(do_hien, 0.999f);
        if (do_hien >= 1f) {
            ((javax.swing.Timer) e.getSource()).stop();
        }
        repaint();
    });

    @Override
    protected void paintChildren(java.awt.Graphics g) {
        if (do_hien >= 1f) {
            super.paintChildren(g);
        } else {
            tetris.ui.animation.effects.ve_bat_ra(this, g, phu, hop, tien_do);
        }
    }

    @Override
    public void paint(java.awt.Graphics g) {
        if (do_hien >= 1f) {
            super.paint(g);
            return;
        }
        java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
        g2.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, Math.max(0f, do_hien)));
        super.paint(g2);
        g2.dispose();
    }

    public void mo() {
        chon(0);
        setVisible(true);
        if (!tetris.ui.animation.effects.giam_chuyen_dong()) {
            mo_luc = System.currentTimeMillis();
            do_hien = 0f;
            hien_dan.restart();
            tien_do = 0;
            javax.swing.Timer loe = new javax.swing.Timer(480, e -> khung_chon.loe());
            loe.setRepeats(false);
            loe.start();
        }
    }

    public void len() {
        chon((chon + 1) % 2);
    }

    public void xuong() {
        chon((chon + 1) % 2);
    }

    public void chon(int i) {
        chon = i;
        tetris.ui.animation.effects.chon_dong(khung_chon, khung_chon.getX(), y_muc_dau - 30 + i * 60, muc, phim_muc, i, muc.length);
    }

    static {
        theme.nap_font();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lbl_1 = new javax.swing.JLabel();
        lbl_2 = new javax.swing.JLabel();
        lbl_muc_0 = new javax.swing.JLabel();
        lbl_phim_muc_0 = new javax.swing.JLabel();
        lbl_muc_1 = new javax.swing.JLabel();
        lbl_phim_muc_1 = new javax.swing.JLabel();
        khung_chon = new tetris.ui.component.highlight();
        hop = new tetris.ui.component.box();
        phu = new tetris.ui.component.overlay();

        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(800, 720));
        setLayout(null);

        lbl_1.setFont(new java.awt.Font("Chakra Petch Bold", 0, 32)); // NOI18N
        lbl_1.setForeground(new java.awt.Color(234, 240, 255));
        lbl_1.setText("THOÁT GAME?");
        add(lbl_1);
        lbl_1.setBounds(229, 240, 320, 47);

        lbl_2.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_2.setForeground(new java.awt.Color(163, 179, 214));
        lbl_2.setText("Bạn có chắc muốn đóng Tetris không?");
        add(lbl_2);
        lbl_2.setBounds(229, 295, 342, 33);

        lbl_muc_0.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_muc_0.setForeground(new java.awt.Color(234, 240, 255));
        lbl_muc_0.setText("Ở lại");
        add(lbl_muc_0);
        lbl_muc_0.setBounds(274, 372, 220, 38);

        lbl_phim_muc_0.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_phim_muc_0.setForeground(new java.awt.Color(143, 211, 255));
        lbl_phim_muc_0.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_phim_muc_0.setText("ESC");
        add(lbl_phim_muc_0);
        lbl_phim_muc_0.setBounds(453, 378, 100, 26);

        lbl_muc_1.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_muc_1.setForeground(new java.awt.Color(163, 179, 214));
        lbl_muc_1.setText("Thoát");
        add(lbl_muc_1);
        lbl_muc_1.setBounds(274, 432, 220, 38);

        lbl_phim_muc_1.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_phim_muc_1.setForeground(new java.awt.Color(110, 128, 168));
        lbl_phim_muc_1.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_phim_muc_1.setText("ENTER");
        add(lbl_phim_muc_1);
        lbl_phim_muc_1.setBounds(453, 438, 100, 26);

        add(khung_chon);
        khung_chon.setBounds(199, 333, 402, 116);

        hop.setName("canh_bao"); // NOI18N
        add(hop);
        hop.setBounds(100, 117, 600, 487);

        add(phu);
        phu.setBounds(0, 0, 800, 720);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lbl_1;
    private javax.swing.JLabel lbl_2;
    private javax.swing.JLabel lbl_muc_0;
    private javax.swing.JLabel lbl_phim_muc_0;
    private javax.swing.JLabel lbl_muc_1;
    private javax.swing.JLabel lbl_phim_muc_1;
    private tetris.ui.component.highlight khung_chon;
    private tetris.ui.component.box hop;
    private tetris.ui.component.overlay phu;
    // End of variables declaration//GEN-END:variables
}
