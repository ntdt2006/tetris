package tetris.ui.dialog;

import tetris.app;
import tetris.ui.theme.theme;

/**
 * M04 - Hộp Tạm dừng (P, F1 hoặc ESC): Tiếp tục, Chơi lại, Cài đặt, Về menu (có hỏi lại).
 * dat_so_lieu: điểm, level, thời gian lúc dừng. Giao diện sửa trong pause_dialog.form.
 */
public class pause_dialog extends javax.swing.JPanel {
    private static final int y_muc_dau = 303;

    public pause_dialog() {
        initComponents();
        theme.gian_chu(lbl_1, 1f);
        theme.gian_chu(lbl_2, 2.4f);
        theme.gian_chu(lbl_3, 2.4f);
        theme.gian_chu(lbl_4, 2.4f);
        theme.gian_chu(lbl_muc_0, 1f);
        theme.gian_chu(lbl_phim_muc_0, 1f);
        theme.gian_chu(lbl_muc_1, 1f);
        theme.gian_chu(lbl_phim_muc_1, 1f);
        theme.gian_chu(lbl_muc_2, 1f);
        theme.gian_chu(lbl_phim_muc_2, 1f);
        theme.gian_chu(lbl_muc_3, 1f);
        theme.gian_chu(lbl_phim_muc_3, 1f);
        muc = new javax.swing.JLabel[]{lbl_muc_0, lbl_muc_1, lbl_muc_2, lbl_muc_3};
        phim_muc = new javax.swing.JLabel[]{lbl_phim_muc_0, lbl_phim_muc_1, lbl_phim_muc_2, lbl_phim_muc_3};
    }

    int so_muc() {
        return 4;
    }

    public void dat_so_lieu(String diem, String level, String thoi_gian) {
        lbl_diem.setText(diem);
        lbl_level.setText(level);
        lbl_thoi_gian.setText(thoi_gian);
    }

    private int chon = 0;
    private javax.swing.JLabel[] muc, phim_muc;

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
            tetris.ui.animation.effects.ve_bat_ra(this, g, overlay_1, box_1, tien_do);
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
            String so = lbl_diem.getText().replaceAll("[^0-9]", "");
            if (!so.isEmpty() && so.length() < 18) {
                tetris.ui.animation.effects.dem_so(lbl_diem, Long.parseLong(so), 600);
            }
            javax.swing.Timer loe = new javax.swing.Timer(480, e -> khung_chon.loe());
            loe.setRepeats(false);
            loe.start();
        }
    }

    public void len() {
        chon((chon + so_muc() - 1) % so_muc());
    }

    public void xuong() {
        chon((chon + 1) % so_muc());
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
        lbl_diem = new javax.swing.JLabel();
        lbl_3 = new javax.swing.JLabel();
        lbl_level = new javax.swing.JLabel();
        lbl_4 = new javax.swing.JLabel();
        lbl_thoi_gian = new javax.swing.JLabel();
        lbl_muc_0 = new javax.swing.JLabel();
        lbl_phim_muc_0 = new javax.swing.JLabel();
        lbl_muc_1 = new javax.swing.JLabel();
        lbl_phim_muc_1 = new javax.swing.JLabel();
        lbl_muc_2 = new javax.swing.JLabel();
        lbl_phim_muc_2 = new javax.swing.JLabel();
        lbl_muc_3 = new javax.swing.JLabel();
        lbl_phim_muc_3 = new javax.swing.JLabel();
        khung_chon = new tetris.ui.component.highlight();
        lbl_5 = new javax.swing.JLabel();
        lbl_6 = new javax.swing.JLabel();
        box_1 = new tetris.ui.component.box();
        overlay_1 = new tetris.ui.component.overlay();

        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(800, 720));
        setLayout(null);

        lbl_1.setFont(new java.awt.Font("Chakra Petch Bold", 0, 32)); // NOI18N
        lbl_1.setForeground(new java.awt.Color(234, 240, 255));
        lbl_1.setText("TẠM DỪNG");
        add(lbl_1);
        lbl_1.setBounds(229, 180, 300, 47);

        lbl_2.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_2.setForeground(new java.awt.Color(110, 128, 168));
        lbl_2.setText("ĐIỂM");
        add(lbl_2);
        lbl_2.setBounds(229, 235, 100, 26);

        lbl_diem.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_diem.setForeground(new java.awt.Color(234, 240, 255));
        lbl_diem.setText("128.400");
        add(lbl_diem);
        lbl_diem.setBounds(229, 253, 100, 36);

        lbl_3.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_3.setForeground(new java.awt.Color(110, 128, 168));
        lbl_3.setText("LEVEL");
        add(lbl_3);
        lbl_3.setBounds(348, 235, 100, 26);

        lbl_level.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_level.setForeground(new java.awt.Color(234, 240, 255));
        lbl_level.setText("7");
        add(lbl_level);
        lbl_level.setBounds(348, 253, 100, 36);

        lbl_4.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_4.setForeground(new java.awt.Color(110, 128, 168));
        lbl_4.setText("THỜI GIAN");
        add(lbl_4);
        lbl_4.setBounds(467, 235, 100, 26);

        lbl_thoi_gian.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_thoi_gian.setForeground(new java.awt.Color(234, 240, 255));
        lbl_thoi_gian.setText("08:42");
        add(lbl_thoi_gian);
        lbl_thoi_gian.setBounds(467, 253, 100, 36);

        lbl_muc_0.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_muc_0.setForeground(new java.awt.Color(234, 240, 255));
        lbl_muc_0.setText("Tiếp tục");
        add(lbl_muc_0);
        lbl_muc_0.setBounds(274, 312, 220, 38);

        lbl_phim_muc_0.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_phim_muc_0.setForeground(new java.awt.Color(143, 211, 255));
        lbl_phim_muc_0.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_phim_muc_0.setText("ESC");
        add(lbl_phim_muc_0);
        lbl_phim_muc_0.setBounds(453, 318, 100, 26);

        lbl_muc_1.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_muc_1.setForeground(new java.awt.Color(163, 179, 214));
        lbl_muc_1.setText("Chơi lại");
        add(lbl_muc_1);
        lbl_muc_1.setBounds(274, 372, 220, 38);

        lbl_phim_muc_1.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_phim_muc_1.setForeground(new java.awt.Color(110, 128, 168));
        lbl_phim_muc_1.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_phim_muc_1.setText("R");
        add(lbl_phim_muc_1);
        lbl_phim_muc_1.setBounds(453, 378, 100, 26);

        lbl_muc_2.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_muc_2.setForeground(new java.awt.Color(163, 179, 214));
        lbl_muc_2.setText("Cài đặt");
        add(lbl_muc_2);
        lbl_muc_2.setBounds(274, 432, 220, 38);

        lbl_phim_muc_2.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_phim_muc_2.setForeground(new java.awt.Color(110, 128, 168));
        lbl_phim_muc_2.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_phim_muc_2.setText("S");
        add(lbl_phim_muc_2);
        lbl_phim_muc_2.setBounds(453, 438, 100, 26);

        lbl_muc_3.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_muc_3.setForeground(new java.awt.Color(163, 179, 214));
        lbl_muc_3.setText("Về menu");
        add(lbl_muc_3);
        lbl_muc_3.setBounds(274, 492, 220, 38);

        lbl_phim_muc_3.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_phim_muc_3.setForeground(new java.awt.Color(110, 128, 168));
        lbl_phim_muc_3.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_phim_muc_3.setText("M");
        add(lbl_phim_muc_3);
        lbl_phim_muc_3.setBounds(453, 498, 100, 26);

        add(khung_chon);
        khung_chon.setBounds(199, 273, 402, 116);

        lbl_5.setBackground(new java.awt.Color(27, 48, 92));
        lbl_5.setOpaque(true);
        add(lbl_5);
        lbl_5.setBounds(333, 241, 1, 42);

        lbl_6.setBackground(new java.awt.Color(27, 48, 92));
        lbl_6.setOpaque(true);
        add(lbl_6);
        lbl_6.setBounds(452, 241, 1, 42);

        box_1.setName("nhan"); // NOI18N
        add(box_1);
        box_1.setBounds(100, 57, 600, 607);

        add(overlay_1);
        overlay_1.setBounds(0, 0, 800, 720);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lbl_1;
    private javax.swing.JLabel lbl_2;
    private javax.swing.JLabel lbl_diem;
    private javax.swing.JLabel lbl_3;
    private javax.swing.JLabel lbl_level;
    private javax.swing.JLabel lbl_4;
    private javax.swing.JLabel lbl_thoi_gian;
    private javax.swing.JLabel lbl_muc_0;
    private javax.swing.JLabel lbl_phim_muc_0;
    private javax.swing.JLabel lbl_muc_1;
    private javax.swing.JLabel lbl_phim_muc_1;
    private javax.swing.JLabel lbl_muc_2;
    private javax.swing.JLabel lbl_phim_muc_2;
    private javax.swing.JLabel lbl_muc_3;
    private javax.swing.JLabel lbl_phim_muc_3;
    private tetris.ui.component.highlight khung_chon;
    private javax.swing.JLabel lbl_5;
    private javax.swing.JLabel lbl_6;
    private tetris.ui.component.box box_1;
    private tetris.ui.component.overlay overlay_1;
    // End of variables declaration//GEN-END:variables
}
