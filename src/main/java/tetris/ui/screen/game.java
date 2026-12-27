package tetris.ui.screen;

import tetris.ui.dialog.confirm_dialog;
import tetris.ui.dialog.game_over_dialog;
import tetris.ui.dialog.pause_dialog;
import tetris.ui.theme.theme;

/**
 * Màn chơi: board, ô Giữ và Tiếp theo, điểm, level, hàng, thời gian, kỷ lục và 3 hộp thoại.
 * Chỉ hiển thị; mọi xử lý nằm ở controller/ctrl_game. Giao diện sửa trong game.form.
 */
public class game extends javax.swing.JPanel {
    public final pause_dialog tam_dung = new pause_dialog();
    public final game_over_dialog game_over = new game_over_dialog();
    public final confirm_dialog xac_nhan = new confirm_dialog();

    public game() {
        initComponents();
        xac_nhan.dat_noi_dung("VỀ MENU?", "Ván đang chơi sẽ không được lưu", "vào bảng xếp hạng.",
                "Quay lại", "ESC", "Về menu", "M");
        theme.gian_chu(lbl_1, 2.4f);
        theme.gian_chu(lbl_2, 2.4f);
        theme.gian_chu(lbl_3, 2.4f);
        theme.gian_chu(lbl_4, 2.4f);
        theme.gian_chu(lbl_5, 2.4f);
        theme.gian_chu(lbl_6, 2.4f);
        theme.gian_chu(lbl_7, 2.4f);
        theme.gian_chu(lbl_chuoi, 2.4f);
        theme.gian_chu(lbl_combo, 1f);
        theme.gian_chu(lbl_b2b, 1f);
        theme.gian_chu(lbl_10, 1f);
        theme.gian_chu(lbl_11, 1f);
        theme.gian_chu(lbl_17, 1f);
        for (javax.swing.JPanel hop : new javax.swing.JPanel[]{xac_nhan, game_over, tam_dung}) {
            add(hop, 0);
            hop.setBounds(0, 0, 800, 720);
            hop.setVisible(false);
        }
        if (!java.beans.Beans.isDesignTime()) {
            lam_moi();
        }
    }

    private int level_cu = 1, hang_cu = 0;
    private char giu_cu, tiep_cu;

    private void vao_hud() {
        if (tetris.ui.animation.effects.giam_chuyen_dong() || java.beans.Beans.isDesignTime()) {
            return;
        }
        for (java.awt.Component c : getComponents()) {
            if (c == tam_dung || c == game_over || c == xac_nhan || !c.isVisible()) {
                continue;
            }
            if (c == gieng) {
                tetris.ui.animation.effects.nay_ve(c, 0, -20, 420);
                continue;
            }
            boolean trai = c.getX() + c.getWidth() / 2 < getWidth() / 2;
            tetris.ui.animation.effects.nay_ve(c, trai ? -56 : 56, 0, 360);
        }
    }

    public void lam_moi() {
        dat_diem(0L);
        dat_level(1, 10);
        dat_hang(0);
        dat_thoi_gian("00:00");
        dat_giu((char) 0, false);
        dat_tiep_theo((char) 0, (char) 0, (char) 0);
        dat_chuoi(0, false);
        gieng.xoa_het();
        gieng.dat_nguy_hiem(false);
        gieng.dat_dem_nguoc(0);
        gieng.dat_chu(null, null);
        gieng.dat_level(null);
    }

    public tetris.ui.component.board gieng() {
        return gieng;
    }


    public void bat_dau() {
        dong_hop();
        lam_moi();
        vao_hud();
    }

    private long diem_hien, diem_dich, diem_tu;
    private long diem_doi_luc;
    private final javax.swing.Timer chay_diem = new javax.swing.Timer(15, e -> {
        double p = tetris.ui.animation.effects.cham_dan((System.currentTimeMillis() - diem_doi_luc) / 300.0);
        diem_hien = Math.round(tetris.ui.animation.effects.noi_suy(diem_tu, diem_dich, p));
        hien_diem();
        if (p >= 1) {
            ((javax.swing.Timer) e.getSource()).stop();
        }
    });

    private void hien_diem() {
        lbl_diem.setText(dinh_dang(diem_hien));
    }

    public static String dinh_dang(long so) {
        return String.format("%,d", so).replace(',', '.');
    }

    public void dat_diem(String diem) {
        chay_diem.stop();
        lbl_diem.setText(diem);
    }

    public void dat_diem(long diem) {
        long ky_luc_so = 0;
        String kl = lbl_ky_luc.getText().replaceAll("[^0-9]", "");
        if (!kl.isEmpty() && kl.length() < 18) ky_luc_so = Long.parseLong(kl);
        if (ky_luc_so > 0 && diem_dich <= ky_luc_so && diem > ky_luc_so) {
            tetris.ui.animation.effects.nhay_mau(lbl_ky_luc, theme.vang, 1200);
            tetris.ui.animation.effects.nhay_mau(lbl_6, theme.vang, 1200);
            tetris.ui.animation.effects.nay_ve(lbl_ky_luc, 0, -10, 300);
        }
        diem_tu = diem_hien;
        diem_dich = diem;
        diem_doi_luc = System.currentTimeMillis();
        if (diem <= diem_hien || !isShowing() || tetris.ui.animation.effects.giam_chuyen_dong()) {
            chay_diem.stop();
            diem_hien = diem;
            lbl_diem.setText(dinh_dang(diem));
        } else {
            chay_diem.restart();
        }
    }

    public void dat_level(int level, int con_thieu) {
        lbl_level.setText(String.valueOf(level));
        lbl_con_lai.setText(con_thieu + " hàng nữa lên level " + (level + 1));
        int rong = (int) Math.round(174 * (10 - con_thieu) / 10.0);
        tetris.ui.animation.effects.co_gian(thanh_level, rong, 4, rong < thanh_level.getWidth() ? 0 : 320);
        if (level > level_cu) {
            tetris.ui.animation.effects.nhay_mau(lbl_level, theme.nhan_sang, 800);
            tetris.ui.animation.effects.nay_ve(lbl_level, 0, -10, 260);
        }
        level_cu = level;
    }

    public void dat_hang(int hang) {
        lbl_hang.setText(String.valueOf(hang));
        if (hang > hang_cu) {
            tetris.ui.animation.effects.nhay_mau(lbl_hang, theme.nhan_sang, 450);
        }
        hang_cu = hang;
    }

    public void dat_thoi_gian(String thoi_gian) {
        lbl_thoi_gian.setText(thoi_gian);
    }

    public void dat_ky_luc(String ky_luc) {
        lbl_ky_luc.setText(ky_luc);
    }

    public void dat_giu(char khoi, boolean mo) {
        khoi_giu.dat_khoi(khoi);
        khoi_giu.dat_mo(mo);
        if (khoi != 0 && khoi != giu_cu) {
            tetris.ui.animation.effects.nay_ve(khoi_giu, 0, -16, 240);
        }
        giu_cu = khoi;
    }

    public void dat_tiep_theo(char a, char b, char c) {
        tiep_0.dat_khoi(a);
        tiep_1.dat_khoi(b);
        tiep_2.dat_khoi(c);
        if (a != 0 && tiep_cu != 0 && a != tiep_cu) {
            for (java.awt.Component p : new java.awt.Component[]{tiep_0, tiep_1, tiep_2}) {
                tetris.ui.animation.effects.nay_ve(p, 0, 28, 220);
            }
        }
        tiep_cu = a;
    }

    public void hien_phim_giu(String phim) {
        tetris.ui.component.key.hien_phim(key_2, lbl_11, phim);
        int w = 40;
        if (!lbl_11.getText().isEmpty()) {
            w = Math.max(40, lbl_11.getFontMetrics(lbl_11.getFont()).stringWidth(lbl_11.getText()) + 18);
        }
        key_2.setSize(w, key_2.getHeight());
        lbl_11.setBounds(key_2.getX() - 10, lbl_11.getY(), w + 20, lbl_11.getHeight());
        lbl_9.setLocation(key_2.getX() + w + 8, lbl_9.getY());
        repaint();
    }

    public void dat_ky_hieu(boolean b) {
        gieng.dat_ky_hieu(b);
        for (tetris.ui.component.piece p : new tetris.ui.component.piece[]{khoi_giu, tiep_0, tiep_1, tiep_2}) {
            p.dat_ky_hieu(b);
        }
    }

    private int combo_cu;
    private boolean b2b_cu;

    public void dat_chuoi(int combo, boolean b2b) {
        boolean co_combo = combo > 0;
        if (co_combo && combo > combo_cu) {
            tetris.ui.animation.effects.nay_ve(chip_combo, 0, -10, 260);
            tetris.ui.animation.effects.nay_ve(lbl_combo, 0, -10, 260);
            tetris.ui.animation.effects.nhay_mau(lbl_combo, java.awt.Color.WHITE, 420);
        }
        if (b2b && !b2b_cu) {
            javax.swing.Timer t = new javax.swing.Timer(40, e -> {
                tetris.ui.animation.effects.nay_ve(chip_b2b, 0, -10, 260);
                tetris.ui.animation.effects.nay_ve(lbl_b2b, 0, -10, 260);
                tetris.ui.animation.effects.nhay_mau(lbl_b2b, java.awt.Color.WHITE, 420);
            });
            t.setRepeats(false);
            t.start();
        }
        combo_cu = combo;
        b2b_cu = b2b;
        lbl_combo.setText("COMBO ×" + combo);
        lbl_combo.setVisible(co_combo);
        chip_combo.setVisible(co_combo);
        lbl_b2b.setVisible(b2b);
        chip_b2b.setVisible(b2b);
        int x = co_combo ? 680 : 586;
        chip_b2b.setLocation(x, chip_b2b.getY());
        lbl_b2b.setLocation(x + 11, lbl_b2b.getY());
        lbl_chuoi.setVisible(co_combo || b2b);
    }

    public boolean co_hop() {
        return tam_dung.isVisible() || game_over.isVisible() || xac_nhan.isVisible();
    }

    public void dong_hop() {
        tam_dung.setVisible(false);
        game_over.setVisible(false);
        xac_nhan.setVisible(false);
    }

    public void mo_tam_dung() {
        dong_hop();
        tam_dung.dat_so_lieu(lbl_diem.getText(), lbl_level.getText(), lbl_thoi_gian.getText());
        tam_dung.mo();
    }

    public void mo_xac_nhan() {
        dong_hop();
        xac_nhan.mo();
    }

    public void mo_game_over(int hang_xep, int level, int hang, int so_tetris, long thieu, long diem, String ten_goi_y) {
        dong_hop();
        game_over.dat_du_lieu(hang_xep, lbl_diem.getText(), level, hang, lbl_thoi_gian.getText(), so_tetris,
                thieu, diem, ten_goi_y);
        game_over.mo();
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
        lbl_con_lai = new javax.swing.JLabel();
        lbl_4 = new javax.swing.JLabel();
        lbl_hang = new javax.swing.JLabel();
        lbl_5 = new javax.swing.JLabel();
        lbl_thoi_gian = new javax.swing.JLabel();
        lbl_6 = new javax.swing.JLabel();
        lbl_ky_luc = new javax.swing.JLabel();
        lbl_7 = new javax.swing.JLabel();
        lbl_chuoi = new javax.swing.JLabel();
        lbl_combo = new javax.swing.JLabel();
        lbl_b2b = new javax.swing.JLabel();
        lbl_17 = new javax.swing.JLabel();
        key_3 = new tetris.ui.component.key();
        lbl_8 = new javax.swing.JLabel();
        lbl_9 = new javax.swing.JLabel();
        lbl_10 = new javax.swing.JLabel();
        key_1 = new tetris.ui.component.key();
        lbl_11 = new javax.swing.JLabel();
        key_2 = new tetris.ui.component.key();
        chip_combo = new tetris.ui.component.chip();
        chip_b2b = new tetris.ui.component.chip();
        khoi_giu = new tetris.ui.component.piece();
        tiep_0 = new tetris.ui.component.piece();
        tiep_1 = new tetris.ui.component.piece();
        tiep_2 = new tetris.ui.component.piece();
        thanh_level = new tetris.ui.component.bar();
        bar_1 = new tetris.ui.component.bar();
        lbl_12 = new javax.swing.JLabel();
        lbl_13 = new javax.swing.JLabel();
        lbl_14 = new javax.swing.JLabel();
        card_1 = new tetris.ui.component.card();
        lbl_15 = new javax.swing.JLabel();
        card_2 = new tetris.ui.component.card();
        gieng = new tetris.ui.component.board();

        setBackground(new java.awt.Color(6, 13, 31));
        setPreferredSize(new java.awt.Dimension(800, 720));
        setLayout(null);

        lbl_1.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_1.setForeground(new java.awt.Color(143, 211, 255));
        lbl_1.setText("GIỮ");
        add(lbl_1);
        lbl_1.setBounds(40, 50, 100, 26);

        lbl_2.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_2.setForeground(new java.awt.Color(143, 211, 255));
        lbl_2.setText("ĐIỂM");
        add(lbl_2);
        lbl_2.setBounds(40, 202, 100, 26);

        lbl_diem.setFont(new java.awt.Font("Chakra Petch Bold", 0, 36)); // NOI18N
        lbl_diem.setForeground(new java.awt.Color(234, 240, 255));
        lbl_diem.setText("128.400");
        add(lbl_diem);
        lbl_diem.setBounds(40, 222, 174, 48);

        lbl_3.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_3.setForeground(new java.awt.Color(143, 211, 255));
        lbl_3.setText("LEVEL");
        add(lbl_3);
        lbl_3.setBounds(40, 291, 100, 26);

        lbl_level.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_level.setForeground(new java.awt.Color(234, 240, 255));
        lbl_level.setText("7");
        add(lbl_level);
        lbl_level.setBounds(40, 311, 100, 36);

        lbl_con_lai.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_con_lai.setForeground(new java.awt.Color(110, 128, 168));
        lbl_con_lai.setText("4 hàng nữa lên level 8");
        add(lbl_con_lai);
        lbl_con_lai.setBounds(40, 351, 174, 29);

        lbl_4.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_4.setForeground(new java.awt.Color(143, 211, 255));
        lbl_4.setText("HÀNG");
        add(lbl_4);
        lbl_4.setBounds(40, 401, 100, 26);

        lbl_hang.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_hang.setForeground(new java.awt.Color(234, 240, 255));
        lbl_hang.setText("66");
        add(lbl_hang);
        lbl_hang.setBounds(40, 421, 100, 36);

        lbl_5.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_5.setForeground(new java.awt.Color(143, 211, 255));
        lbl_5.setText("THỜI GIAN");
        add(lbl_5);
        lbl_5.setBounds(40, 478, 120, 26);

        lbl_thoi_gian.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_thoi_gian.setForeground(new java.awt.Color(234, 240, 255));
        lbl_thoi_gian.setText("08:42");
        add(lbl_thoi_gian);
        lbl_thoi_gian.setBounds(40, 498, 100, 36);

        lbl_6.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_6.setForeground(new java.awt.Color(143, 211, 255));
        lbl_6.setText("KỶ LỤC");
        add(lbl_6);
        lbl_6.setBounds(40, 614, 100, 26);

        lbl_ky_luc.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_ky_luc.setForeground(new java.awt.Color(163, 179, 214));
        lbl_ky_luc.setText("184.200");
        add(lbl_ky_luc);
        lbl_ky_luc.setBounds(40, 634, 140, 36);

        lbl_7.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_7.setForeground(new java.awt.Color(143, 211, 255));
        lbl_7.setText("TIẾP THEO");
        add(lbl_7);
        lbl_7.setBounds(586, 50, 120, 26);

        lbl_chuoi.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_chuoi.setForeground(new java.awt.Color(143, 211, 255));
        lbl_chuoi.setText("CHUỖI");
        add(lbl_chuoi);
        lbl_chuoi.setBounds(586, 350, 100, 26);

        lbl_combo.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_combo.setForeground(new java.awt.Color(143, 211, 255));
        lbl_combo.setText("COMBO ×3");
        add(lbl_combo);
        lbl_combo.setBounds(597, 378, 75, 26);

        lbl_b2b.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_b2b.setForeground(new java.awt.Color(74, 222, 155));
        lbl_b2b.setText("B2B");
        add(lbl_b2b);
        lbl_b2b.setBounds(691, 378, 35, 26);

        lbl_17.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_17.setForeground(new java.awt.Color(234, 240, 255));
        lbl_17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_17.setText("ESC");
        add(lbl_17);
        lbl_17.setBounds(576, 603, 61, 26);

        add(key_3);
        key_3.setBounds(586, 604, 40, 26);

        lbl_8.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_8.setForeground(new java.awt.Color(110, 128, 168));
        lbl_8.setText("Tạm dừng");
        add(lbl_8);
        lbl_8.setBounds(680, 603, 100, 29);

        lbl_9.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_9.setForeground(new java.awt.Color(110, 128, 168));
        lbl_9.setText("Giữ khối");
        add(lbl_9);
        lbl_9.setBounds(634, 637, 100, 29);

        lbl_10.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_10.setForeground(new java.awt.Color(234, 240, 255));
        lbl_10.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_10.setText("P");
        add(lbl_10);
        lbl_10.setBounds(622, 603, 61, 26);

        add(key_1);
        key_1.setBounds(632, 604, 40, 26);

        lbl_11.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_11.setForeground(new java.awt.Color(234, 240, 255));
        lbl_11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_11.setText("C");
        add(lbl_11);
        lbl_11.setBounds(576, 637, 61, 26);

        add(key_2);
        key_2.setBounds(586, 638, 40, 26);

        chip_combo.setName("theme.nhan_bang"); // NOI18N
        add(chip_combo);
        chip_combo.setBounds(586, 378, 88, 26);

        chip_b2b.setName("thanh_cong"); // NOI18N
        add(chip_b2b);
        chip_b2b.setBounds(680, 378, 47, 26);

        khoi_giu.setName("I"); // NOI18N
        add(khoi_giu);
        khoi_giu.setBounds(83, 106, 88, 44);

        tiep_0.setName("L"); // NOI18N
        add(tiep_0);
        tiep_0.setBounds(625, 112, 96, 48);

        tiep_1.setName("S"); // NOI18N
        add(tiep_1);
        tiep_1.setBounds(637, 210, 72, 36);

        tiep_2.setName("O"); // NOI18N
        add(tiep_2);
        tiep_2.setBounds(637, 274, 72, 36);

        thanh_level.setName("nhan"); // NOI18N
        add(thanh_level);
        thanh_level.setBounds(40, 347, 104, 4);

        add(bar_1);
        bar_1.setBounds(40, 347, 174, 4);

        lbl_12.setBackground(new java.awt.Color(27, 48, 92));
        lbl_12.setOpaque(true);
        add(lbl_12);
        lbl_12.setBounds(40, 280, 174, 1);

        lbl_13.setBackground(new java.awt.Color(27, 48, 92));
        lbl_13.setOpaque(true);
        add(lbl_13);
        lbl_13.setBounds(40, 390, 174, 1);

        lbl_14.setBackground(new java.awt.Color(27, 48, 92));
        lbl_14.setOpaque(true);
        add(lbl_14);
        lbl_14.setBounds(40, 467, 174, 1);

        card_1.setName("6"); // NOI18N
        add(card_1);
        card_1.setBounds(40, 80, 174, 96);

        lbl_15.setBackground(new java.awt.Color(27, 48, 92));
        lbl_15.setOpaque(true);
        add(lbl_15);
        lbl_15.setBounds(602, 188, 142, 1);

        card_2.setName("6"); // NOI18N
        add(card_2);
        card_2.setBounds(586, 80, 174, 252);

        add(gieng);
        gieng.setBounds(206, 16, 388, 688);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lbl_1;
    private javax.swing.JLabel lbl_2;
    private javax.swing.JLabel lbl_diem;
    private javax.swing.JLabel lbl_3;
    private javax.swing.JLabel lbl_level;
    private javax.swing.JLabel lbl_con_lai;
    private javax.swing.JLabel lbl_4;
    private javax.swing.JLabel lbl_hang;
    private javax.swing.JLabel lbl_5;
    private javax.swing.JLabel lbl_thoi_gian;
    private javax.swing.JLabel lbl_6;
    private javax.swing.JLabel lbl_ky_luc;
    private javax.swing.JLabel lbl_7;
    private javax.swing.JLabel lbl_chuoi;
    private javax.swing.JLabel lbl_combo;
    private javax.swing.JLabel lbl_b2b;
    private javax.swing.JLabel lbl_17;
    private tetris.ui.component.key key_3;
    private javax.swing.JLabel lbl_8;
    private javax.swing.JLabel lbl_9;
    private javax.swing.JLabel lbl_10;
    private tetris.ui.component.key key_1;
    private javax.swing.JLabel lbl_11;
    private tetris.ui.component.key key_2;
    private tetris.ui.component.chip chip_combo;
    private tetris.ui.component.chip chip_b2b;
    private tetris.ui.component.piece khoi_giu;
    private tetris.ui.component.piece tiep_0;
    private tetris.ui.component.piece tiep_1;
    private tetris.ui.component.piece tiep_2;
    private tetris.ui.component.bar thanh_level;
    private tetris.ui.component.bar bar_1;
    private javax.swing.JLabel lbl_12;
    private javax.swing.JLabel lbl_13;
    private javax.swing.JLabel lbl_14;
    private tetris.ui.component.card card_1;
    private javax.swing.JLabel lbl_15;
    private tetris.ui.component.card card_2;
    private tetris.ui.component.board gieng;
    // End of variables declaration//GEN-END:variables
}