package tetris.screen;

import tetris.app;
import tetris.view.theme;

public class confirm_dialog extends javax.swing.JPanel {
    private static final int y_muc_dau = 363;

    public confirm_dialog() {
        initComponents();
        theme.gian_chu(lbl_1, 1f);
        theme.gian_chu(lbl_muc_0, 1f);
        theme.gian_chu(lbl_phim_muc_0, 1f);
        theme.gian_chu(lbl_muc_1, 1f);
        theme.gian_chu(lbl_phim_muc_1, 1f);
        muc = new javax.swing.JLabel[]{lbl_muc_0, lbl_muc_1};
        phim_muc = new javax.swing.JLabel[]{lbl_phim_muc_0, lbl_phim_muc_1};
    }

    int so_muc() {
        return 2;
    }

    private int chon = 0;
    private javax.swing.JLabel[] muc, phim_muc;

    public int dang_chon() {
        return chon;
    }

    public void mo() {
        chon(0);
        setVisible(true);
    }

    public void len() {
        chon((chon + so_muc() - 1) % so_muc());
    }

    public void xuong() {
        chon((chon + 1) % so_muc());
    }

    public void chon(int i) {
        chon = i;
        for (int k = 0; k < muc.length; k++) {
            muc[k].setForeground(k == i ? theme.chu_1 : theme.chu_2);
            phim_muc[k].setForeground(k == i ? theme.nhan_bang : theme.chu_3);
        }
        tetris.view.effects.truot(khung_chon, khung_chon.getX(), y_muc_dau - 30 + i * 60, isShowing() ? 120 : 0);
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
        khung_chon = new tetris.view.highlight();
        box_1 = new tetris.view.box();
        overlay_1 = new tetris.view.overlay();

        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(800, 720));
        setLayout(null);

        lbl_1.setFont(new java.awt.Font("Chakra Petch Bold", 0, 32)); // NOI18N
        lbl_1.setForeground(new java.awt.Color(234, 240, 255));
        lbl_1.setText("VỀ MENU?");
        add(lbl_1);
        lbl_1.setBounds(229, 240, 300, 47);

        lbl_2.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_2.setForeground(new java.awt.Color(163, 179, 214));
        lbl_2.setText("Ván đang chơi sẽ không được lưu vào bảng xếp");
        add(lbl_2);
        lbl_2.setBounds(229, 295, 342, 33);

        lbl_3.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_3.setForeground(new java.awt.Color(163, 179, 214));
        lbl_3.setText("hạng.");
        add(lbl_3);
        lbl_3.setBounds(229, 316, 342, 33);

        lbl_muc_0.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_muc_0.setForeground(new java.awt.Color(234, 240, 255));
        lbl_muc_0.setText("Tiếp tục chơi");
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
        lbl_muc_1.setText("Về menu");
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

        box_1.setName("canh_bao"); // NOI18N
        add(box_1);
        box_1.setBounds(100, 117, 600, 487);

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
    private tetris.view.highlight khung_chon;
    private tetris.view.box box_1;
    private tetris.view.overlay overlay_1;
    // End of variables declaration//GEN-END:variables
}
