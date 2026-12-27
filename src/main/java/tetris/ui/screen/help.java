package tetris.ui.screen;

import tetris.ui.theme.theme;

/**
 * M01 - Màn Hướng dẫn: phím điều khiển, cách tính điểm, mẹo. Giao diện sửa trong help.form.
 * hien_phim(keymap): hiện đúng phím người chơi đã chọn ở màn Thiết lập bàn phím.
 */
public class help extends javax.swing.JPanel {
    private final tetris.ui.animation.reveal hien = new tetris.ui.animation.reveal(this);

    public help() {
        initComponents();
        theme.gian_chu(lbl_1, 1f);
        theme.gian_chu(lbl_2, 2.4f);
        theme.gian_chu(lbl_10, 2.4f);
        theme.gian_chu(lbl_12, 1f);
        theme.gian_chu(lbl_14, 1f);
        theme.gian_chu(lbl_16, 1f);
        theme.gian_chu(lbl_18, 1f);
        theme.gian_chu(lbl_20, 1f);
        theme.gian_chu(lbl_22, 1f);
        theme.gian_chu(lbl_36, 1f);
        theme.gian_chu(lbl_37, 1f);
        theme.gian_chu(lbl_38, 1f);
        theme.gian_chu(lbl_39, 1f);
        theme.gian_chu(lbl_40, 1f);
        for (javax.swing.JLabel l : new javax.swing.JLabel[]{lbl_48, lbl_49, lbl_50, lbl_51, lbl_52, lbl_53, lbl_54, lbl_55,
            lbl_57, lbl_58, lbl_59, lbl_60, lbl_61}) {
            theme.gian_chu(l, 1f);
        }
    }

    public void khi_hien() {
        hien.chay();
    }

    public void hien_phim(tetris.core.model.keymap k) {
        String[][] p = k.phim;
        int x = dat_phim(phim_1, lbl_57, p[0][0], 40);
        dat_phim(phim_2, lbl_58, p[1][0], x + 4);
        lbl_48.setText(phu(p[0][1]) + "  " + phu(p[1][1]));
        dat_phim(phim_3, lbl_59, p[2][0], 40);
        lbl_49.setText(phu(p[2][1]));
        dat_phim(phim_4, lbl_36, p[3][0], 40);
        lbl_50.setText(phu(p[3][1]));
        dat_phim(phim_5, lbl_60, p[4][0], 40);
        lbl_51.setText(phu(p[4][1]));
        dat_phim(phim_6, lbl_37, p[5][0], 40);
        lbl_52.setText(phu(p[5][1]));
        dat_phim(phim_7, lbl_38, p[6][0], 40);
        lbl_53.setText(phu(p[6][1]));
        lbl_30.setText("Cất khối khó đặt bằng " + tetris.ui.component.key.chu(p[6][0]) + ", lấy ra");
        repaint();
    }

    private static String phu(String phim) {
        return phim.isEmpty() ? "" : tetris.ui.component.key.chu(phim);
    }

    private int dat_phim(tetris.ui.component.key k, javax.swing.JLabel l, String phim, int x) {
        tetris.ui.component.key.hien_phim(k, l, phim);
        int w = 40;
        if (!l.getText().isEmpty()) {
            w = Math.max(40, l.getFontMetrics(l.getFont()).stringWidth(l.getText()) + 18);
        }
        k.setBounds(x, k.getY(), w, k.getHeight());
        l.setBounds(x - 10, l.getY(), w + 20, l.getHeight());
        return x + w;
    }

    @Override
    public void paint(java.awt.Graphics g) {
        if (!hien.ve(g, super::paint)) {
            super.paint(g);
        }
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
        lbl_4 = new javax.swing.JLabel();
        lbl_5 = new javax.swing.JLabel();
        lbl_6 = new javax.swing.JLabel();
        lbl_7 = new javax.swing.JLabel();
        lbl_8 = new javax.swing.JLabel();
        lbl_9 = new javax.swing.JLabel();
        lbl_10 = new javax.swing.JLabel();
        lbl_11 = new javax.swing.JLabel();
        lbl_12 = new javax.swing.JLabel();
        lbl_13 = new javax.swing.JLabel();
        lbl_14 = new javax.swing.JLabel();
        lbl_15 = new javax.swing.JLabel();
        lbl_16 = new javax.swing.JLabel();
        lbl_17 = new javax.swing.JLabel();
        lbl_18 = new javax.swing.JLabel();
        lbl_19 = new javax.swing.JLabel();
        lbl_20 = new javax.swing.JLabel();
        lbl_21 = new javax.swing.JLabel();
        lbl_22 = new javax.swing.JLabel();
        lbl_23 = new javax.swing.JLabel();
        lbl_24 = new javax.swing.JLabel();
        lbl_25 = new javax.swing.JLabel();
        lbl_26 = new javax.swing.JLabel();
        lbl_27 = new javax.swing.JLabel();
        lbl_28 = new javax.swing.JLabel();
        lbl_29 = new javax.swing.JLabel();
        lbl_30 = new javax.swing.JLabel();
        lbl_31 = new javax.swing.JLabel();
        lbl_32 = new javax.swing.JLabel();
        lbl_33 = new javax.swing.JLabel();
        lbl_34 = new javax.swing.JLabel();
        lbl_35 = new javax.swing.JLabel();
        lbl_57 = new javax.swing.JLabel();
        phim_1 = new tetris.ui.component.key();
        lbl_58 = new javax.swing.JLabel();
        phim_2 = new tetris.ui.component.key();
        lbl_59 = new javax.swing.JLabel();
        phim_3 = new tetris.ui.component.key();
        lbl_36 = new javax.swing.JLabel();
        phim_4 = new tetris.ui.component.key();
        lbl_60 = new javax.swing.JLabel();
        phim_5 = new tetris.ui.component.key();
        lbl_37 = new javax.swing.JLabel();
        phim_6 = new tetris.ui.component.key();
        lbl_38 = new javax.swing.JLabel();
        phim_7 = new tetris.ui.component.key();
        lbl_39 = new javax.swing.JLabel();
        phim_8 = new tetris.ui.component.key();
        lbl_48 = new javax.swing.JLabel();
        lbl_49 = new javax.swing.JLabel();
        lbl_50 = new javax.swing.JLabel();
        lbl_51 = new javax.swing.JLabel();
        lbl_52 = new javax.swing.JLabel();
        lbl_53 = new javax.swing.JLabel();
        lbl_54 = new javax.swing.JLabel();
        lbl_55 = new javax.swing.JLabel();
        lbl_56 = new javax.swing.JLabel();
        phim_10 = new tetris.ui.component.key();
        lbl_40 = new javax.swing.JLabel();
        lbl_61 = new javax.swing.JLabel();
        phim_11 = new tetris.ui.component.key();
        lbl_62 = new javax.swing.JLabel();
        phim_9 = new tetris.ui.component.key();
        lbl_41 = new javax.swing.JLabel();
        lbl_42 = new javax.swing.JLabel();
        lbl_43 = new javax.swing.JLabel();
        lbl_44 = new javax.swing.JLabel();
        lbl_45 = new javax.swing.JLabel();
        lbl_46 = new javax.swing.JLabel();
        lbl_47 = new javax.swing.JLabel();
        khoi_meo_i = new tetris.ui.component.piece();
        khoi_meo_t = new tetris.ui.component.piece();
        khoi_meo_s = new tetris.ui.component.piece();
        the_meo_1 = new tetris.ui.component.card();
        the_meo_2 = new tetris.ui.component.card();
        the_meo_3 = new tetris.ui.component.card();

        setBackground(new java.awt.Color(6, 13, 31));
        setPreferredSize(new java.awt.Dimension(800, 720));
        setLayout(null);

        lbl_1.setFont(new java.awt.Font("Chakra Petch Bold", 0, 32)); // NOI18N
        lbl_1.setForeground(new java.awt.Color(234, 240, 255));
        lbl_1.setText("HƯỚNG DẪN");
        add(lbl_1);
        lbl_1.setBounds(40, 34, 300, 47);

        lbl_2.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_2.setForeground(new java.awt.Color(143, 211, 255));
        lbl_2.setText("ĐIỀU KHIỂN");
        add(lbl_2);
        lbl_2.setBounds(40, 93, 150, 26);

        lbl_3.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_3.setForeground(new java.awt.Color(163, 179, 214));
        lbl_3.setText("Sang trái, phải (giữ để chạy)");
        add(lbl_3);
        lbl_3.setBounds(148, 124, 240, 33);

        lbl_4.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_4.setForeground(new java.awt.Color(163, 179, 214));
        lbl_4.setText("Xoay theo chiều kim đồng hồ");
        add(lbl_4);
        lbl_4.setBounds(148, 164, 240, 33);

        lbl_5.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_5.setForeground(new java.awt.Color(163, 179, 214));
        lbl_5.setText("Xoay ngược chiều");
        add(lbl_5);
        lbl_5.setBounds(148, 204, 240, 33);

        lbl_6.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_6.setForeground(new java.awt.Color(163, 179, 214));
        lbl_6.setText("Rơi nhanh");
        add(lbl_6);
        lbl_6.setBounds(148, 244, 240, 33);

        lbl_7.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_7.setForeground(new java.awt.Color(163, 179, 214));
        lbl_7.setText("Thả thẳng xuống");
        add(lbl_7);
        lbl_7.setBounds(148, 284, 240, 33);

        lbl_8.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_8.setForeground(new java.awt.Color(163, 179, 214));
        lbl_8.setText("Giữ khối");
        add(lbl_8);
        lbl_8.setBounds(148, 324, 240, 33);

        lbl_9.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_9.setForeground(new java.awt.Color(163, 179, 214));
        lbl_9.setText("Tạm dừng");
        add(lbl_9);
        lbl_9.setBounds(148, 364, 240, 33);

        lbl_10.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_10.setForeground(new java.awt.Color(143, 211, 255));
        lbl_10.setText("GHI ĐIỂM (× LEVEL)");
        add(lbl_10);
        lbl_10.setBounds(412, 93, 200, 26);

        lbl_11.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_11.setForeground(new java.awt.Color(163, 179, 214));
        lbl_11.setText("1 hàng");
        add(lbl_11);
        lbl_11.setBounds(412, 123, 220, 33);

        lbl_12.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_12.setForeground(new java.awt.Color(234, 240, 255));
        lbl_12.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_12.setText("100");
        add(lbl_12);
        lbl_12.setBounds(640, 127, 121, 26);

        lbl_13.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_13.setForeground(new java.awt.Color(163, 179, 214));
        lbl_13.setText("2 hàng · Double");
        add(lbl_13);
        lbl_13.setBounds(412, 167, 220, 33);

        lbl_14.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_14.setForeground(new java.awt.Color(234, 240, 255));
        lbl_14.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_14.setText("300");
        add(lbl_14);
        lbl_14.setBounds(640, 171, 121, 26);

        lbl_15.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_15.setForeground(new java.awt.Color(163, 179, 214));
        lbl_15.setText("3 hàng · Triple");
        add(lbl_15);
        lbl_15.setBounds(412, 211, 220, 33);

        lbl_16.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_16.setForeground(new java.awt.Color(234, 240, 255));
        lbl_16.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_16.setText("500");
        add(lbl_16);
        lbl_16.setBounds(640, 215, 121, 26);

        lbl_17.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_17.setForeground(new java.awt.Color(163, 179, 214));
        lbl_17.setText("4 hàng · Tetris");
        add(lbl_17);
        lbl_17.setBounds(412, 255, 220, 33);

        lbl_18.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_18.setForeground(new java.awt.Color(143, 211, 255));
        lbl_18.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_18.setText("800");
        add(lbl_18);
        lbl_18.setBounds(640, 259, 121, 26);

        lbl_19.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_19.setForeground(new java.awt.Color(163, 179, 214));
        lbl_19.setText("Combo");
        add(lbl_19);
        lbl_19.setBounds(412, 299, 220, 33);

        lbl_20.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_20.setForeground(new java.awt.Color(234, 240, 255));
        lbl_20.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_20.setText("+50 × SỐ LẦN");
        add(lbl_20);
        lbl_20.setBounds(640, 303, 121, 26);

        lbl_21.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_21.setForeground(new java.awt.Color(163, 179, 214));
        lbl_21.setText("Rơi nhanh / thả thẳng");
        add(lbl_21);
        lbl_21.setBounds(412, 343, 220, 33);

        lbl_22.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_22.setForeground(new java.awt.Color(234, 240, 255));
        lbl_22.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_22.setText("+1 / +2 MỖI Ô");
        add(lbl_22);
        lbl_22.setBounds(640, 347, 121, 26);

        lbl_23.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_23.setForeground(new java.awt.Color(110, 128, 168));
        lbl_23.setText("Tetris liên tiếp (B2B) được × 1,5. Mỗi 10 hàng lên 1 level.");
        add(lbl_23);
        lbl_23.setBounds(412, 385, 348, 29);

        lbl_24.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_24.setForeground(new java.awt.Color(110, 128, 168));
        lbl_24.setText("Khối rơi 0,8 giây mỗi ô ở level 1, nhanh dần tới 0,1 giây.");
        add(lbl_24);
        lbl_24.setBounds(412, 402, 348, 29);

        lbl_25.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_25.setForeground(new java.awt.Color(234, 240, 255));
        lbl_25.setText("Chừa một cột");
        add(lbl_25);
        lbl_25.setBounds(57, 502, 200, 33);

        lbl_26.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_26.setForeground(new java.awt.Color(163, 179, 214));
        lbl_26.setText("Để dành khối I xóa 4 hàng một");
        add(lbl_26);
        lbl_26.setBounds(57, 533, 205, 29);

        lbl_27.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_27.setForeground(new java.awt.Color(163, 179, 214));
        lbl_27.setText("lúc: điểm gấp đôi xóa từng hàng.");
        add(lbl_27);
        lbl_27.setBounds(57, 550, 205, 29);

        lbl_28.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_28.setForeground(new java.awt.Color(163, 179, 214));
        lbl_28.setText("");
        add(lbl_28);
        lbl_28.setBounds(57, 551, 205, 29);

        lbl_29.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_29.setForeground(new java.awt.Color(234, 240, 255));
        lbl_29.setText("Dùng ô giữ");
        add(lbl_29);
        lbl_29.setBounds(302, 502, 200, 33);

        lbl_30.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_30.setForeground(new java.awt.Color(163, 179, 214));
        lbl_30.setText("Cất khối khó đặt bằng C, lấy ra");
        add(lbl_30);
        lbl_30.setBounds(302, 533, 205, 29);

        lbl_31.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_31.setForeground(new java.awt.Color(163, 179, 214));
        lbl_31.setText("khi có chỗ. Mỗi khối giữ một lần.");
        add(lbl_31);
        lbl_31.setBounds(302, 550, 205, 29);

        lbl_32.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_32.setForeground(new java.awt.Color(234, 240, 255));
        lbl_32.setText("Nhìn bóng khối");
        add(lbl_32);
        lbl_32.setBounds(548, 502, 200, 33);

        lbl_33.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_33.setForeground(new java.awt.Color(163, 179, 214));
        lbl_33.setText("Viền mờ dưới đáy cho biết khối");
        add(lbl_33);
        lbl_33.setBounds(548, 533, 205, 29);

        lbl_34.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_34.setForeground(new java.awt.Color(163, 179, 214));
        lbl_34.setText("sẽ dừng ở đâu trước khi thả.");
        add(lbl_34);
        lbl_34.setBounds(548, 550, 205, 29);

        lbl_35.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_35.setForeground(new java.awt.Color(110, 128, 168));
        lbl_35.setText("Quay lại");
        add(lbl_35);
        lbl_35.setBounds(711, 665, 70, 29);

        lbl_57.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_57.setForeground(new java.awt.Color(234, 240, 255));
        lbl_57.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_57.setText(" ");
        add(lbl_57);
        lbl_57.setBounds(30, 126, 61, 26);

        phim_1.setName("trai"); // NOI18N
        add(phim_1);
        phim_1.setBounds(40, 127, 40, 26);

        lbl_58.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_58.setForeground(new java.awt.Color(234, 240, 255));
        lbl_58.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_58.setText(" ");
        add(lbl_58);
        lbl_58.setBounds(74, 126, 61, 26);

        phim_2.setName("phai"); // NOI18N
        add(phim_2);
        phim_2.setBounds(84, 127, 40, 26);

        lbl_59.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_59.setForeground(new java.awt.Color(234, 240, 255));
        lbl_59.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_59.setText(" ");
        add(lbl_59);
        lbl_59.setBounds(30, 166, 61, 26);

        phim_3.setName("len"); // NOI18N
        add(phim_3);
        phim_3.setBounds(40, 167, 40, 26);

        lbl_36.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_36.setForeground(new java.awt.Color(234, 240, 255));
        lbl_36.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_36.setText("Z");
        add(lbl_36);
        lbl_36.setBounds(30, 206, 61, 26);

        add(phim_4);
        phim_4.setBounds(40, 207, 40, 26);

        lbl_60.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_60.setForeground(new java.awt.Color(234, 240, 255));
        lbl_60.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_60.setText(" ");
        add(lbl_60);
        lbl_60.setBounds(30, 246, 61, 26);

        phim_5.setName("xuong"); // NOI18N
        add(phim_5);
        phim_5.setBounds(40, 247, 40, 26);

        lbl_37.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_37.setForeground(new java.awt.Color(234, 240, 255));
        lbl_37.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_37.setText("SPACE");
        add(lbl_37);
        lbl_37.setBounds(38, 286, 61, 26);

        add(phim_6);
        phim_6.setBounds(40, 287, 56, 26);

        lbl_38.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_38.setForeground(new java.awt.Color(234, 240, 255));
        lbl_38.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_38.setText("C");
        add(lbl_38);
        lbl_38.setBounds(30, 326, 61, 26);

        add(phim_7);
        phim_7.setBounds(40, 327, 40, 26);

        lbl_39.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_39.setForeground(new java.awt.Color(234, 240, 255));
        lbl_39.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_39.setText("P");
        add(lbl_39);
        lbl_39.setBounds(30, 366, 61, 26);

        add(phim_8);
        phim_8.setBounds(40, 367, 40, 26);

        lbl_48.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_48.setForeground(new java.awt.Color(110, 128, 168));
        lbl_48.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_48.setText("A  D");
        add(lbl_48);
        lbl_48.setBounds(318, 126, 70, 26);

        lbl_49.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_49.setForeground(new java.awt.Color(110, 128, 168));
        lbl_49.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_49.setText("X");
        add(lbl_49);
        lbl_49.setBounds(318, 166, 70, 26);

        lbl_50.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_50.setForeground(new java.awt.Color(110, 128, 168));
        lbl_50.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_50.setText("CTRL");
        add(lbl_50);
        lbl_50.setBounds(318, 206, 70, 26);

        lbl_51.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_51.setForeground(new java.awt.Color(110, 128, 168));
        lbl_51.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_51.setText("S");
        add(lbl_51);
        lbl_51.setBounds(318, 246, 70, 26);

        lbl_52.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_52.setForeground(new java.awt.Color(110, 128, 168));
        lbl_52.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_52.setText("W");
        add(lbl_52);
        lbl_52.setBounds(318, 286, 70, 26);

        lbl_53.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_53.setForeground(new java.awt.Color(110, 128, 168));
        lbl_53.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_53.setText("SHIFT");
        add(lbl_53);
        lbl_53.setBounds(318, 326, 70, 26);

        lbl_54.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_54.setForeground(new java.awt.Color(110, 128, 168));
        lbl_54.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_54.setText("F1");
        add(lbl_54);
        lbl_54.setBounds(318, 366, 70, 26);

        lbl_55.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_55.setForeground(new java.awt.Color(234, 240, 255));
        lbl_55.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_55.setText("ESC");
        add(lbl_55);
        lbl_55.setBounds(30, 406, 61, 26);

        add(phim_10);
        phim_10.setBounds(40, 407, 40, 26);

        lbl_56.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_56.setForeground(new java.awt.Color(163, 179, 214));
        lbl_56.setText("Tạm dừng · Về menu");
        add(lbl_56);
        lbl_56.setBounds(148, 404, 240, 33);

        lbl_40.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_40.setForeground(new java.awt.Color(234, 240, 255));
        lbl_40.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_40.setText("ESC");
        add(lbl_40);
        lbl_40.setBounds(655, 665, 61, 26);

        lbl_61.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_61.setForeground(new java.awt.Color(234, 240, 255));
        lbl_61.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_61.setText("N");
        add(lbl_61);
        lbl_61.setBounds(530, 665, 61, 26);

        add(phim_11);
        phim_11.setBounds(540, 666, 40, 26);

        lbl_62.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_62.setForeground(new java.awt.Color(110, 128, 168));
        lbl_62.setText("Tắt tiếng");
        add(lbl_62);
        lbl_62.setBounds(586, 665, 70, 29);

        add(phim_9);
        phim_9.setBounds(665, 666, 40, 26);

        lbl_41.setBackground(new java.awt.Color(27, 48, 92));
        lbl_41.setOpaque(true);
        add(lbl_41);
        lbl_41.setBounds(412, 156, 348, 1);

        lbl_42.setBackground(new java.awt.Color(27, 48, 92));
        lbl_42.setOpaque(true);
        add(lbl_42);
        lbl_42.setBounds(412, 200, 348, 1);

        lbl_43.setBackground(new java.awt.Color(27, 48, 92));
        lbl_43.setOpaque(true);
        add(lbl_43);
        lbl_43.setBounds(412, 244, 348, 1);

        lbl_44.setBackground(new java.awt.Color(27, 48, 92));
        lbl_44.setOpaque(true);
        add(lbl_44);
        lbl_44.setBounds(412, 288, 348, 1);

        lbl_45.setBackground(new java.awt.Color(27, 48, 92));
        lbl_45.setOpaque(true);
        add(lbl_45);
        lbl_45.setBounds(412, 332, 348, 1);

        lbl_46.setBackground(new java.awt.Color(27, 48, 92));
        lbl_46.setOpaque(true);
        add(lbl_46);
        lbl_46.setBounds(412, 376, 348, 1);

        lbl_47.setBackground(new java.awt.Color(27, 48, 92));
        lbl_47.setOpaque(true);
        add(lbl_47);
        lbl_47.setBounds(40, 649, 720, 1);

        khoi_meo_i.setName("I@16"); // NOI18N
        add(khoi_meo_i);
        khoi_meo_i.setBounds(57, 482, 64, 16);

        khoi_meo_t.setName("T@16"); // NOI18N
        add(khoi_meo_t);
        khoi_meo_t.setBounds(302, 466, 48, 32);

        khoi_meo_s.setName("S@16"); // NOI18N
        add(khoi_meo_s);
        khoi_meo_s.setBounds(548, 466, 48, 32);

        add(the_meo_1);
        the_meo_1.setBounds(40, 449, 229, 142);

        add(the_meo_2);
        the_meo_2.setBounds(285, 449, 229, 142);

        add(the_meo_3);
        the_meo_3.setBounds(531, 449, 229, 142);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lbl_1;
    private javax.swing.JLabel lbl_2;
    private javax.swing.JLabel lbl_3;
    private javax.swing.JLabel lbl_4;
    private javax.swing.JLabel lbl_5;
    private javax.swing.JLabel lbl_6;
    private javax.swing.JLabel lbl_7;
    private javax.swing.JLabel lbl_8;
    private javax.swing.JLabel lbl_9;
    private javax.swing.JLabel lbl_10;
    private javax.swing.JLabel lbl_11;
    private javax.swing.JLabel lbl_12;
    private javax.swing.JLabel lbl_13;
    private javax.swing.JLabel lbl_14;
    private javax.swing.JLabel lbl_15;
    private javax.swing.JLabel lbl_16;
    private javax.swing.JLabel lbl_17;
    private javax.swing.JLabel lbl_18;
    private javax.swing.JLabel lbl_19;
    private javax.swing.JLabel lbl_20;
    private javax.swing.JLabel lbl_21;
    private javax.swing.JLabel lbl_22;
    private javax.swing.JLabel lbl_23;
    private javax.swing.JLabel lbl_24;
    private javax.swing.JLabel lbl_25;
    private javax.swing.JLabel lbl_26;
    private javax.swing.JLabel lbl_27;
    private javax.swing.JLabel lbl_28;
    private javax.swing.JLabel lbl_29;
    private javax.swing.JLabel lbl_30;
    private javax.swing.JLabel lbl_31;
    private javax.swing.JLabel lbl_32;
    private javax.swing.JLabel lbl_33;
    private javax.swing.JLabel lbl_34;
    private javax.swing.JLabel lbl_35;
    private javax.swing.JLabel lbl_57;
    private tetris.ui.component.key phim_1;
    private javax.swing.JLabel lbl_58;
    private tetris.ui.component.key phim_2;
    private javax.swing.JLabel lbl_59;
    private tetris.ui.component.key phim_3;
    private javax.swing.JLabel lbl_36;
    private tetris.ui.component.key phim_4;
    private javax.swing.JLabel lbl_60;
    private tetris.ui.component.key phim_5;
    private javax.swing.JLabel lbl_37;
    private tetris.ui.component.key phim_6;
    private javax.swing.JLabel lbl_38;
    private tetris.ui.component.key phim_7;
    private javax.swing.JLabel lbl_39;
    private tetris.ui.component.key phim_8;
    private javax.swing.JLabel lbl_48;
    private javax.swing.JLabel lbl_49;
    private javax.swing.JLabel lbl_50;
    private javax.swing.JLabel lbl_51;
    private javax.swing.JLabel lbl_52;
    private javax.swing.JLabel lbl_53;
    private javax.swing.JLabel lbl_54;
    private javax.swing.JLabel lbl_55;
    private javax.swing.JLabel lbl_56;
    private tetris.ui.component.key phim_10;
    private javax.swing.JLabel lbl_40;
    private javax.swing.JLabel lbl_61;
    private tetris.ui.component.key phim_11;
    private javax.swing.JLabel lbl_62;
    private tetris.ui.component.key phim_9;
    private javax.swing.JLabel lbl_41;
    private javax.swing.JLabel lbl_42;
    private javax.swing.JLabel lbl_43;
    private javax.swing.JLabel lbl_44;
    private javax.swing.JLabel lbl_45;
    private javax.swing.JLabel lbl_46;
    private javax.swing.JLabel lbl_47;
    private tetris.ui.component.piece khoi_meo_i;
    private tetris.ui.component.piece khoi_meo_t;
    private tetris.ui.component.piece khoi_meo_s;
    private tetris.ui.component.card the_meo_1;
    private tetris.ui.component.card the_meo_2;
    private tetris.ui.component.card the_meo_3;
    // End of variables declaration//GEN-END:variables
}