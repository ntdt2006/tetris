package tetris.screen;

import tetris.app;
import tetris.view.theme;

public class menu extends javax.swing.JPanel {
    private app frame;
    private int chon = 0;
    private javax.swing.JLabel[] muc, phim_muc;
    public final exit_dialog hoi_thoat = new exit_dialog();

    public menu() {
        initComponents();
        theme.gian_chu(lbl_muc_0, 1f);
        theme.gian_chu(lbl_phim_muc_0, 1f);
        theme.gian_chu(lbl_muc_1, 1f);
        theme.gian_chu(lbl_phim_muc_1, 1f);
        theme.gian_chu(lbl_muc_2, 1f);
        theme.gian_chu(lbl_phim_muc_2, 1f);
        theme.gian_chu(lbl_muc_3, 1f);
        theme.gian_chu(lbl_phim_muc_3, 1f);
        theme.gian_chu(lbl_muc_4, 1f);
        theme.gian_chu(lbl_phim_muc_4, 1f);
        theme.gian_chu(lbl_1, 2.4f);
        theme.gian_chu(lbl_nhan_ky_luc, 2.4f);
        theme.gian_chu(lbl_4, 1f);
        muc = new javax.swing.JLabel[]{lbl_muc_0, lbl_muc_1, lbl_muc_2, lbl_muc_3, lbl_muc_4};
        phim_muc = new javax.swing.JLabel[]{lbl_phim_muc_0, lbl_phim_muc_1, lbl_phim_muc_2, lbl_phim_muc_3, lbl_phim_muc_4};

        add(hoi_thoat, 0);
        hoi_thoat.setBounds(0, 0, 800, 720);
        hoi_thoat.setVisible(false);

        dat_ky_luc(null, null);

        theme.phim(this, "UP", () -> { if (hoi_thoat.isVisible()) hoi_thoat.len(); else chon((chon + 4) % 5); });
        theme.phim(this, "DOWN", () -> { if (hoi_thoat.isVisible()) hoi_thoat.xuong(); else chon((chon + 1) % 5); });
        theme.phim(this, "ENTER", () -> {
            if (!hoi_thoat.isVisible()) {
                chon_muc(chon);
            } else if (hoi_thoat.dang_chon() == 1) {
                System.exit(0);
            } else {
                hoi_thoat.setVisible(false);
            }
        });
        theme.phim(this, "H", () -> { if (!hoi_thoat.isVisible()) chon_muc(1); });
        theme.phim(this, "F1", () -> { if (!hoi_thoat.isVisible()) chon_muc(2); });
        theme.phim(this, "S", () -> { if (!hoi_thoat.isVisible()) chon_muc(3); });
        theme.phim(this, "ESCAPE", () -> {
            if (hoi_thoat.isVisible()) hoi_thoat.setVisible(false);
            else chon_muc(4);
        });
    }

    public void dat_frame(app frame) {
        this.frame = frame;
    }

    public void dat_ky_luc(String diem, String ten) {
        boolean co = diem != null;
        lbl_nhan_ky_luc.setVisible(co);
        lbl_ky_luc.setVisible(co);
        lbl_nguoi_ky_luc.setVisible(co);
        if (co) {
            lbl_ky_luc.setText(diem);
            lbl_nguoi_ky_luc.setText(ten == null ? "" : ten);
            int rong = lbl_ky_luc.getFontMetrics(lbl_ky_luc.getFont()).stringWidth(diem);
            lbl_nguoi_ky_luc.setLocation(lbl_ky_luc.getX() + rong + 10, lbl_nguoi_ky_luc.getY());
        }
    }

    public void chon(int i) {
        chon = i;
        for (int k = 0; k < muc.length; k++) {
            muc[k].setForeground(k == i ? theme.chu_1 : theme.chu_2);
            phim_muc[k].setForeground(k == i ? theme.nhan_bang : theme.chu_3);
        }
        tetris.view.effects.truot(khung_chon, 190, 270 + i * 62, isShowing() ? 120 : 0);
    }

    private void chon_muc(int i) {
        chon(i);
        switch (i) {
            case 0: frame.mo_man(app.man_choi); break;
            case 1: frame.mo_man(app.man_xep_hang); break;
            case 2: frame.mo_man(app.man_huong_dan); break;
            case 3: frame.mo_man(app.man_cai_dat); break;
            default: hoi_thoat.mo();
        }
    }

    static {
        theme.nap_font();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lbl_muc_0 = new javax.swing.JLabel();
        lbl_phim_muc_0 = new javax.swing.JLabel();
        lbl_muc_1 = new javax.swing.JLabel();
        lbl_phim_muc_1 = new javax.swing.JLabel();
        lbl_muc_2 = new javax.swing.JLabel();
        lbl_phim_muc_2 = new javax.swing.JLabel();
        lbl_muc_3 = new javax.swing.JLabel();
        lbl_phim_muc_3 = new javax.swing.JLabel();
        lbl_muc_4 = new javax.swing.JLabel();
        lbl_phim_muc_4 = new javax.swing.JLabel();
        lbl_1 = new javax.swing.JLabel();
        lbl_nhan_ky_luc = new javax.swing.JLabel();
        lbl_ky_luc = new javax.swing.JLabel();
        lbl_nguoi_ky_luc = new javax.swing.JLabel();
        lbl_2 = new javax.swing.JLabel();
        lbl_3 = new javax.swing.JLabel();
        lbl_4 = new javax.swing.JLabel();
        phim_1 = new tetris.view.key();
        khung_chon = new tetris.view.highlight();
        phim_2 = new tetris.view.key();
        phim_3 = new tetris.view.key();
        logo = new tetris.view.logo();
        trang_tri = new tetris.view.decor();

        setBackground(new java.awt.Color(6, 13, 31));
        setPreferredSize(new java.awt.Dimension(800, 720));
        setLayout(null);

        lbl_muc_0.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_muc_0.setForeground(new java.awt.Color(234, 240, 255));
        lbl_muc_0.setText("Chơi");
        add(lbl_muc_0);
        lbl_muc_0.setBounds(265, 309, 230, 38);

        lbl_phim_muc_0.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_phim_muc_0.setForeground(new java.awt.Color(143, 211, 255));
        lbl_phim_muc_0.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_phim_muc_0.setText("ENTER");
        add(lbl_phim_muc_0);
        lbl_phim_muc_0.setBounds(462, 315, 100, 26);

        lbl_muc_1.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_muc_1.setForeground(new java.awt.Color(163, 179, 214));
        lbl_muc_1.setText("Bảng xếp hạng");
        add(lbl_muc_1);
        lbl_muc_1.setBounds(265, 371, 230, 38);

        lbl_phim_muc_1.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_phim_muc_1.setForeground(new java.awt.Color(110, 128, 168));
        lbl_phim_muc_1.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_phim_muc_1.setText("H");
        add(lbl_phim_muc_1);
        lbl_phim_muc_1.setBounds(462, 377, 100, 26);

        lbl_muc_2.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_muc_2.setForeground(new java.awt.Color(163, 179, 214));
        lbl_muc_2.setText("Hướng dẫn");
        add(lbl_muc_2);
        lbl_muc_2.setBounds(265, 433, 230, 38);

        lbl_phim_muc_2.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_phim_muc_2.setForeground(new java.awt.Color(110, 128, 168));
        lbl_phim_muc_2.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_phim_muc_2.setText("F1");
        add(lbl_phim_muc_2);
        lbl_phim_muc_2.setBounds(462, 439, 100, 26);

        lbl_muc_3.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_muc_3.setForeground(new java.awt.Color(163, 179, 214));
        lbl_muc_3.setText("Cài đặt");
        add(lbl_muc_3);
        lbl_muc_3.setBounds(265, 495, 230, 38);

        lbl_phim_muc_3.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_phim_muc_3.setForeground(new java.awt.Color(110, 128, 168));
        lbl_phim_muc_3.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_phim_muc_3.setText("S");
        add(lbl_phim_muc_3);
        lbl_phim_muc_3.setBounds(462, 501, 100, 26);

        lbl_muc_4.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_muc_4.setForeground(new java.awt.Color(163, 179, 214));
        lbl_muc_4.setText("Thoát");
        add(lbl_muc_4);
        lbl_muc_4.setBounds(265, 557, 230, 38);

        lbl_phim_muc_4.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_phim_muc_4.setForeground(new java.awt.Color(110, 128, 168));
        lbl_phim_muc_4.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_phim_muc_4.setText("ESC");
        add(lbl_phim_muc_4);
        lbl_phim_muc_4.setBounds(462, 563, 100, 26);

        lbl_1.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_1.setForeground(new java.awt.Color(110, 128, 168));
        lbl_1.setText("NHÓM 16");
        add(lbl_1);
        lbl_1.setBounds(280, 238, 200, 26);

        lbl_nhan_ky_luc.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_nhan_ky_luc.setForeground(new java.awt.Color(110, 128, 168));
        lbl_nhan_ky_luc.setText("KỶ LỤC");
        add(lbl_nhan_ky_luc);
        lbl_nhan_ky_luc.setBounds(40, 659, 70, 26);

        lbl_ky_luc.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_ky_luc.setForeground(new java.awt.Color(234, 240, 255));
        lbl_ky_luc.setText("184.200");
        add(lbl_ky_luc);
        lbl_ky_luc.setBounds(103, 654, 90, 36);

        lbl_nguoi_ky_luc.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_nguoi_ky_luc.setForeground(new java.awt.Color(110, 128, 168));
        lbl_nguoi_ky_luc.setText("Hà");
        add(lbl_nguoi_ky_luc);
        lbl_nguoi_ky_luc.setBounds(194, 656, 200, 33);

        lbl_2.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_2.setForeground(new java.awt.Color(110, 128, 168));
        lbl_2.setText("Chọn");
        add(lbl_2);
        lbl_2.setBounds(599, 658, 50, 29);

        lbl_3.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_3.setForeground(new java.awt.Color(110, 128, 168));
        lbl_3.setText("Xác nhận");
        add(lbl_3);
        lbl_3.setBounds(705, 658, 70, 29);

        lbl_4.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_4.setForeground(new java.awt.Color(234, 240, 255));
        lbl_4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_4.setText("ENTER");
        add(lbl_4);
        lbl_4.setBounds(647, 658, 61, 26);

        add(phim_1);
        phim_1.setBounds(657, 659, 40, 26);

        add(khung_chon);
        khung_chon.setBounds(190, 270, 420, 116);

        phim_2.setName("len"); // NOI18N
        add(phim_2);
        phim_2.setBounds(503, 659, 40, 26);

        phim_3.setName("xuong"); // NOI18N
        add(phim_3);
        phim_3.setBounds(551, 659, 40, 26);

        add(logo);
        logo.setBounds(124, 104, 552, 120);

        add(trang_tri);
        trang_tri.setBounds(0, 0, 800, 720);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lbl_muc_0;
    private javax.swing.JLabel lbl_phim_muc_0;
    private javax.swing.JLabel lbl_muc_1;
    private javax.swing.JLabel lbl_phim_muc_1;
    private javax.swing.JLabel lbl_muc_2;
    private javax.swing.JLabel lbl_phim_muc_2;
    private javax.swing.JLabel lbl_muc_3;
    private javax.swing.JLabel lbl_phim_muc_3;
    private javax.swing.JLabel lbl_muc_4;
    private javax.swing.JLabel lbl_phim_muc_4;
    private javax.swing.JLabel lbl_1;
    private javax.swing.JLabel lbl_nhan_ky_luc;
    private javax.swing.JLabel lbl_ky_luc;
    private javax.swing.JLabel lbl_nguoi_ky_luc;
    private javax.swing.JLabel lbl_2;
    private javax.swing.JLabel lbl_3;
    private javax.swing.JLabel lbl_4;
    private tetris.view.key phim_1;
    private tetris.view.highlight khung_chon;
    private tetris.view.key phim_2;
    private tetris.view.key phim_3;
    private tetris.view.logo logo;
    private tetris.view.decor trang_tri;
    // End of variables declaration//GEN-END:variables
}
