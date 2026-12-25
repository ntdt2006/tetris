package tetris.screen;

import tetris.app;
import tetris.view.theme;

public class menu extends javax.swing.JPanel {
    private app frame;
    private int chon = 0;
    private javax.swing.JLabel[] muc, phim_muc;
    public final exit_dialog hoi_thoat = new exit_dialog();
    private static final int x_muc = 265, lech_chon = 8, x_khung = 190, y_khung = 270, cach = 62;
    private final java.util.Map<javax.swing.JLabel, java.awt.Color> mau_dich = new java.util.HashMap<>();
    private final javax.swing.Timer nhip_mau = new javax.swing.Timer(16, e -> buoc_mau());
    private final javax.swing.Timer nhip_vao = new javax.swing.Timer(16, e -> buoc_vao());
    private final javax.swing.Timer nhip_so = new javax.swing.Timer(16, e -> buoc_so());
    private long vao_luc, so_luc, so_dich;
    private boolean dang_vao, dang_mo;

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
        nhip_so.stop();
        if (co) {
            lbl_ky_luc.setText(diem);
            lbl_nguoi_ky_luc.setText(ten == null ? "" : ten);
            int rong = lbl_ky_luc.getFontMetrics(lbl_ky_luc.getFont()).stringWidth(diem);
            lbl_nguoi_ky_luc.setLocation(lbl_ky_luc.getX() + rong + 10, lbl_nguoi_ky_luc.getY());
            String so = diem.replaceAll("[^0-9]", "");
            if (!so.isEmpty() && !tetris.view.effects.giam_chuyen_dong() && !java.beans.Beans.isDesignTime()) {
                so_dich = Long.parseLong(so);
                so_luc = System.currentTimeMillis();
                buoc_so();
                nhip_so.start();
            }
        }
    }

    private void buoc_so() {
        double p = Math.min(1, (System.currentTimeMillis() - so_luc) / 800.0);
        long v = Math.round(so_dich * tetris.view.effects.cham_dan(p));
        lbl_ky_luc.setText(String.format("%,d", v).replace(',', '.'));
        if (p >= 1) nhip_so.stop();
    }

    public void khi_hien() {
        dang_mo = false;
        logo.chay();
        if (tetris.view.effects.giam_chuyen_dong()) {
            dang_vao = false;
            nhip_vao.stop();
            lbl_1.setForeground(theme.chu_3);
            chon(chon);
            return;
        }
        dang_vao = true;
        vao_luc = System.currentTimeMillis();
        java.awt.Color nen = getBackground();
        for (int k = 0; k < muc.length; k++) {
            muc[k].setForeground(nen);
            phim_muc[k].setForeground(nen);
            mau_dich.remove(muc[k]);
            mau_dich.remove(phim_muc[k]);
        }
        lbl_1.setForeground(nen);
        mau_dich.remove(lbl_1);
        khung_chon.setVisible(false);
        buoc_vao();
        nhip_vao.start();
    }

    private void buoc_vao() {
        long t = System.currentTimeMillis() - vao_luc;
        boolean xong = true;
        for (int k = 0; k < muc.length; k++) {
            double p = Math.max(0, Math.min(1, (t - 450 - k * 80) / 380.0));
            if (p < 1) xong = false;
            if (p <= 0) continue;
            int lui = (int) Math.round((1 - tetris.view.effects.cham_dan(p)) * 48);
            muc[k].setLocation(x_muc + (k == chon ? lech_chon : 0) - lui, y_muc(k));
            phim_muc[k].setLocation(462 + lui, phim_muc[k].getY());
            if (!mau_dich.containsKey(muc[k])) {
                doi_mau(muc[k], k == chon ? theme.chu_1 : theme.chu_2);
                doi_mau(phim_muc[k], k == chon ? theme.nhan_bang : theme.chu_3);
            }
            if (k == chon) {
                khung_chon.setVisible(true);
                khung_chon.setLocation(x_khung - lui, y_khung + chon * cach);
            }
        }
        if (t > 900 && !mau_dich.containsKey(lbl_1)) doi_mau(lbl_1, theme.chu_3);
        if (xong) {
            nhip_vao.stop();
            dang_vao = false;
        }
    }

    private int y_muc(int k) {
        return 309 + k * cach;
    }

    private void doi_mau(javax.swing.JLabel l, java.awt.Color c) {
        mau_dich.put(l, c);
        nhip_mau.start();
    }

    private void buoc_mau() {
        boolean xong = true;
        for (java.util.Map.Entry<javax.swing.JLabel, java.awt.Color> e : mau_dich.entrySet()) {
            java.awt.Color a = e.getKey().getForeground(), b = e.getValue();
            if (a.equals(b)) continue;
            int r = gan(a.getRed(), b.getRed()), g = gan(a.getGreen(), b.getGreen()), x = gan(a.getBlue(), b.getBlue());
            e.getKey().setForeground(new java.awt.Color(r, g, x));
            xong = false;
        }
        if (xong) nhip_mau.stop();
    }

    private static int gan(int a, int b) {
        int d = b - a;
        if (Math.abs(d) <= 3) return b;
        return a + (int) Math.round(d * 0.2);
    }

    public void chon(int i) {
        chon = i;
        if (dang_vao) {
            buoc_vao();
            return;
        }
        boolean dong = isShowing() && !tetris.view.effects.giam_chuyen_dong();
        for (int k = 0; k < muc.length; k++) {
            java.awt.Color c1 = k == i ? theme.chu_1 : theme.chu_2, c2 = k == i ? theme.nhan_bang : theme.chu_3;
            if (dong) {
                doi_mau(muc[k], c1);
                doi_mau(phim_muc[k], c2);
            } else {
                mau_dich.remove(muc[k]);
                mau_dich.remove(phim_muc[k]);
                muc[k].setForeground(c1);
                phim_muc[k].setForeground(c2);
            }
            tetris.view.effects.truot(muc[k], x_muc + (k == i ? lech_chon : 0), y_muc(k), dong ? 140 : 0);
            phim_muc[k].setLocation(462, phim_muc[k].getY());
        }
        khung_chon.setVisible(true);
        tetris.view.effects.truot(khung_chon, x_khung, y_khung + i * cach, dong ? 120 : 0);
        if (dong) {
            javax.swing.Timer t = new javax.swing.Timer(110, e -> khung_chon.cham());
            t.setRepeats(false);
            t.start();
        }
    }

    private void chon_muc(int i) {
        if (dang_mo) return;
        chon(i);
        Runnable viec = () -> {
            dang_mo = false;
            switch (i) {
                case 0: frame.mo_man(app.man_choi); break;
                case 1: frame.mo_man(app.man_xep_hang); break;
                case 2: frame.mo_man(app.man_huong_dan); break;
                case 3: frame.mo_man(app.man_cai_dat); break;
                default: hoi_thoat.mo();
            }
        };
        if (tetris.view.effects.giam_chuyen_dong() || !isShowing()) {
            viec.run();
            return;
        }
        dang_mo = true;
        khung_chon.loe();
        javax.swing.Timer t = new javax.swing.Timer(150, e -> viec.run());
        t.setRepeats(false);
        t.start();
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