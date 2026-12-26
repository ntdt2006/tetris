package tetris.ui.dialog;

import tetris.app;
import tetris.ui.theme.theme;

/**
 * Hộp hỏi xác nhận dùng chung, 3 lựa chọn: "Về menu?" ở màn chơi, "Xóa bảng?" ở Bảng xếp hạng.
 * dat_noi_dung: đặt tiêu đề, 2 dòng mô tả và các mục. Giao diện sửa trong confirm_dialog.form.
 */
public class confirm_dialog extends javax.swing.JPanel {
    private int y_muc_dau = 333;
    private boolean hai_muc;

    public confirm_dialog() {
        initComponents();
        theme.gian_chu(lbl_1, 1f);
        theme.gian_chu(lbl_muc_0, 1f);
        theme.gian_chu(lbl_phim_muc_0, 1f);
        theme.gian_chu(lbl_muc_1, 1f);
        theme.gian_chu(lbl_phim_muc_1, 1f);
        theme.gian_chu(lbl_muc_2, 1f);
        theme.gian_chu(lbl_phim_muc_2, 1f);
        muc = new javax.swing.JLabel[]{lbl_muc_0, lbl_muc_1, lbl_muc_2};
        phim_muc = new javax.swing.JLabel[]{lbl_phim_muc_0, lbl_phim_muc_1, lbl_phim_muc_2};
    }

    public void dat_noi_dung(String tieu_de, String dong_1, String dong_2, String muc_0, String phim_0,
            String muc_1, String phim_1) {
        lbl_1.setText(tieu_de);
        lbl_2.setText(dong_1);
        lbl_3.setText(dong_2);
        lbl_muc_0.setText(muc_0);
        lbl_phim_muc_0.setText(phim_0);
        lbl_muc_1.setText(muc_1);
        lbl_phim_muc_1.setText(phim_1);
        if (!hai_muc) {
            hai_muc = true;
            lbl_muc_2.setVisible(false);
            lbl_phim_muc_2.setVisible(false);
            for (java.awt.Component c : getComponents()) {
                if (c != overlay_1) c.setLocation(c.getX(), c.getY() + 30);
            }
            box_1.setSize(box_1.getWidth(), 487);
            y_muc_dau += 30;
        }
    }

    int so_muc() {
        return hai_muc ? 2 : 3;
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
        tetris.ui.animation.effects.chon_dong(khung_chon, khung_chon.getX(), y_muc_dau - 30 + i * 60, muc, phim_muc, i, so_muc());
    }

    static {
        theme.nap_font();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lbl_1 = new javax.swing.JLabel();
        lbl_2 = new javax.swing.JLabel();
        lbl_3 = new javax.swing.JLabel();
        lbl_muc_0 = new javax.swing.JLabel();
        lbl_phim_muc_0 = new javax.swing.JLabel();
        lbl_muc_1 = new javax.swing.JLabel();
        lbl_phim_muc_1 = new javax.swing.JLabel();
        lbl_muc_2 = new javax.swing.JLabel();
        lbl_phim_muc_2 = new javax.swing.JLabel();
        khung_chon = new tetris.ui.component.highlight();
        box_1 = new tetris.ui.component.box();
        overlay_1 = new tetris.ui.component.overlay();

        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(800, 720));
        setLayout(null);

        lbl_1.setFont(new java.awt.Font("Chakra Petch Bold", 0, 32)); // NOI18N
        lbl_1.setForeground(new java.awt.Color(234, 240, 255));
        lbl_1.setText("VỀ MENU?");
        add(lbl_1);
        lbl_1.setBounds(229, 210, 300, 47);

        lbl_2.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_2.setForeground(new java.awt.Color(163, 179, 214));
        lbl_2.setText("Ván đang chơi sẽ không được lưu vào bảng xếp");
        add(lbl_2);
        lbl_2.setBounds(229, 265, 342, 33);

        lbl_3.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_3.setForeground(new java.awt.Color(163, 179, 214));
        lbl_3.setText("hạng.");
        add(lbl_3);
        lbl_3.setBounds(229, 286, 342, 33);

        lbl_muc_0.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_muc_0.setForeground(new java.awt.Color(234, 240, 255));
        lbl_muc_0.setText("Tiếp tục chơi");
        add(lbl_muc_0);
        lbl_muc_0.setBounds(274, 342, 220, 38);

        lbl_phim_muc_0.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_phim_muc_0.setForeground(new java.awt.Color(143, 211, 255));
        lbl_phim_muc_0.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_phim_muc_0.setText("ESC");
        add(lbl_phim_muc_0);
        lbl_phim_muc_0.setBounds(453, 348, 100, 26);

        lbl_muc_1.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_muc_1.setForeground(new java.awt.Color(163, 179, 214));
        lbl_muc_1.setText("Chơi lại");
        add(lbl_muc_1);
        lbl_muc_1.setBounds(274, 402, 220, 38);

        lbl_phim_muc_1.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_phim_muc_1.setForeground(new java.awt.Color(110, 128, 168));
        lbl_phim_muc_1.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_phim_muc_1.setText("R");
        add(lbl_phim_muc_1);
        lbl_phim_muc_1.setBounds(453, 408, 100, 26);

        lbl_muc_2.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_muc_2.setForeground(new java.awt.Color(163, 179, 214));
        lbl_muc_2.setText("Về menu");
        add(lbl_muc_2);
        lbl_muc_2.setBounds(274, 462, 220, 38);

        lbl_phim_muc_2.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_phim_muc_2.setForeground(new java.awt.Color(110, 128, 168));
        lbl_phim_muc_2.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_phim_muc_2.setText("M");
        add(lbl_phim_muc_2);
        lbl_phim_muc_2.setBounds(453, 468, 100, 26);

        add(khung_chon);
        khung_chon.setBounds(199, 303, 402, 116);

        box_1.setName("canh_bao"); // NOI18N
        add(box_1);
        box_1.setBounds(100, 87, 600, 547);

        add(overlay_1);
        overlay_1.setBounds(0, 0, 800, 720);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lbl_1;
    private javax.swing.JLabel lbl_2;
    private javax.swing.JLabel lbl_3;
    private javax.swing.JLabel lbl_muc_0;
    private javax.swing.JLabel lbl_phim_muc_0;
    private javax.swing.JLabel lbl_muc_1;
    private javax.swing.JLabel lbl_phim_muc_1;
    private javax.swing.JLabel lbl_muc_2;
    private javax.swing.JLabel lbl_phim_muc_2;
    private tetris.ui.component.highlight khung_chon;
    private tetris.ui.component.box box_1;
    private tetris.ui.component.overlay overlay_1;
    // End of variables declaration//GEN-END:variables
}
