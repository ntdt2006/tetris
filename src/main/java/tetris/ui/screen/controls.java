package tetris.ui.screen;

import tetris.core.model.keymap;
import tetris.ui.theme.theme;

/**
 * M03 - Màn Thiết lập bàn phím (mở từ Cài đặt): 7 thao tác, mỗi thao tác 2 ô phím.
 * hien_phim(keymap): hiện phím lên màn. chon(dong, cot): ô đang chọn. cho_phim(true): ô đang chờ bấm phím mới.
 * bao(chu, canh_bao): dòng thông báo dưới bảng. Giao diện sửa trong controls.form.
 */
public class controls extends javax.swing.JPanel {
    private static final int y_dau = 144, buoc = 50;

    private final tetris.ui.animation.reveal hien = new tetris.ui.animation.reveal(this);
    private javax.swing.JLabel[] viec;
    private javax.swing.JLabel[][] chu;
    private tetris.ui.component.key[][] o;
    private int dong, cot;
    private boolean dang_cho;
    private final javax.swing.Timer nhay = new javax.swing.Timer(420, e -> o[dong][cot].nhan());

    public controls() {
        initComponents();
        theme.gian_chu(lbl_1, 1f);
        theme.gian_chu(lbl_3, 2.4f);
        theme.gian_chu(lbl_4, 2.4f);
        theme.gian_chu(lbl_5, 2.4f);
        viec = new javax.swing.JLabel[]{lbl_viec_0, lbl_viec_1, lbl_viec_2, lbl_viec_3, lbl_viec_4, lbl_viec_5, lbl_viec_6};
        chu = new javax.swing.JLabel[][]{{lbl_o_0_0, lbl_o_0_1}, {lbl_o_1_0, lbl_o_1_1}, {lbl_o_2_0, lbl_o_2_1},
            {lbl_o_3_0, lbl_o_3_1}, {lbl_o_4_0, lbl_o_4_1}, {lbl_o_5_0, lbl_o_5_1}, {lbl_o_6_0, lbl_o_6_1}};
        o = new tetris.ui.component.key[][]{{o_0_0, o_0_1}, {o_1_0, o_1_1}, {o_2_0, o_2_1}, {o_3_0, o_3_1},
            {o_4_0, o_4_1}, {o_5_0, o_5_1}, {o_6_0, o_6_1}};
        for (javax.swing.JLabel[] hang : chu) {
            for (javax.swing.JLabel l : hang) {
                theme.gian_chu(l, 1f);
            }
        }
        for (javax.swing.JLabel l : new javax.swing.JLabel[]{lbl_phim_5, lbl_phim_6, lbl_phim_7, lbl_phim_8}) {
            theme.gian_chu(l, 1f);
        }
    }

    @Override
    public void paint(java.awt.Graphics g) {
        if (!hien.ve(g, super::paint)) {
            super.paint(g);
        }
    }

    public void khi_hien() {
        hien.chay();
        bao(" ", false);
        chon(0, 0);
    }

    public int dong() {
        return dong;
    }

    public int cot() {
        return cot;
    }

    public void chon(int d, int c) {
        boolean doi_dong = d != dong || !khung_chon.isShowing();
        dong = d;
        cot = c;
        if (doi_dong) {
            tetris.ui.animation.effects.chon_dong(khung_chon, 40, y_dau + buoc * d, viec, null, d, viec.length);
        }
        int x = (c == 0 ? 470 : 610) + 10;
        int y = y_dau + buoc * d + 40;
        if (khung_chon.isShowing() && !tetris.ui.animation.effects.giam_chuyen_dong()) {
            tetris.ui.animation.effects.truot(lbl_gach, x, y, 130);
        } else {
            lbl_gach.setLocation(x, y);
        }
        to_mau();
    }

    private void to_mau() {
        for (int i = 0; i < chu.length; i++) {
            for (int j = 0; j < 2; j++) {
                boolean la_o = i == dong && j == cot;
                if (la_o && dang_cho) {
                    chu[i][j].setForeground(theme.canh_bao);
                } else {
                    chu[i][j].setForeground(la_o ? theme.nhan_bang : i == dong ? theme.chu_1 : theme.chu_2);
                }
            }
        }
    }

    public void hien_phim(keymap k) {
        for (int i = 0; i < chu.length; i++) {
            for (int j = 0; j < 2; j++) {
                tetris.ui.component.key.hien_phim(o[i][j], chu[i][j], k.phim[i][j]);
            }
        }
        if (dang_cho) {
            chu[dong][cot].setText("NHẤN PHÍM…");
            o[dong][cot].setName(null);
            o[dong][cot].repaint();
        }
        to_mau();
    }

    public void cho_phim(boolean cho, keymap k) {
        dang_cho = cho;
        if (cho) {
            nhay.restart();
            o[dong][cot].nhan();
        } else {
            nhay.stop();
        }
        hien_phim(k);
    }

    public void bao(String s, boolean canh_bao) {
        lbl_thong_bao.setText(s);
        lbl_thong_bao.setForeground(canh_bao ? theme.canh_bao : theme.nhan_bang);
        if (canh_bao) {
            tetris.ui.animation.effects.rung(lbl_thong_bao, 3, 220);
        }
    }

    public void rung_o() {
        tetris.ui.animation.effects.rung(chu[dong][cot], 3, 220);
    }

    public void sang_o(int i, int j) {
        o[i][j].nhan();
        tetris.ui.animation.effects.nhay_mau(chu[i][j], theme.nhan_sang, 360);
    }

    public void loe() {
        khung_chon.loe();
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
        lbl_viec_0 = new javax.swing.JLabel();
        lbl_viec_1 = new javax.swing.JLabel();
        lbl_viec_2 = new javax.swing.JLabel();
        lbl_viec_3 = new javax.swing.JLabel();
        lbl_viec_4 = new javax.swing.JLabel();
        lbl_viec_5 = new javax.swing.JLabel();
        lbl_viec_6 = new javax.swing.JLabel();
        lbl_o_0_0 = new javax.swing.JLabel();
        o_0_0 = new tetris.ui.component.key();
        lbl_o_0_1 = new javax.swing.JLabel();
        o_0_1 = new tetris.ui.component.key();
        lbl_o_1_0 = new javax.swing.JLabel();
        o_1_0 = new tetris.ui.component.key();
        lbl_o_1_1 = new javax.swing.JLabel();
        o_1_1 = new tetris.ui.component.key();
        lbl_o_2_0 = new javax.swing.JLabel();
        o_2_0 = new tetris.ui.component.key();
        lbl_o_2_1 = new javax.swing.JLabel();
        o_2_1 = new tetris.ui.component.key();
        lbl_o_3_0 = new javax.swing.JLabel();
        o_3_0 = new tetris.ui.component.key();
        lbl_o_3_1 = new javax.swing.JLabel();
        o_3_1 = new tetris.ui.component.key();
        lbl_o_4_0 = new javax.swing.JLabel();
        o_4_0 = new tetris.ui.component.key();
        lbl_o_4_1 = new javax.swing.JLabel();
        o_4_1 = new tetris.ui.component.key();
        lbl_o_5_0 = new javax.swing.JLabel();
        o_5_0 = new tetris.ui.component.key();
        lbl_o_5_1 = new javax.swing.JLabel();
        o_5_1 = new tetris.ui.component.key();
        lbl_o_6_0 = new javax.swing.JLabel();
        o_6_0 = new tetris.ui.component.key();
        lbl_o_6_1 = new javax.swing.JLabel();
        o_6_1 = new tetris.ui.component.key();
        lbl_gach = new javax.swing.JLabel();
        khung_chon = new tetris.ui.component.highlight();
        lbl_thong_bao = new javax.swing.JLabel();
        lbl_6 = new javax.swing.JLabel();
        lbl_7 = new javax.swing.JLabel();
        phim_1 = new tetris.ui.component.key();
        phim_2 = new tetris.ui.component.key();
        lbl_8 = new javax.swing.JLabel();
        phim_3 = new tetris.ui.component.key();
        phim_4 = new tetris.ui.component.key();
        lbl_9 = new javax.swing.JLabel();
        lbl_phim_5 = new javax.swing.JLabel();
        phim_5 = new tetris.ui.component.key();
        lbl_10 = new javax.swing.JLabel();
        lbl_phim_6 = new javax.swing.JLabel();
        phim_6 = new tetris.ui.component.key();
        lbl_11 = new javax.swing.JLabel();
        lbl_phim_7 = new javax.swing.JLabel();
        phim_7 = new tetris.ui.component.key();
        lbl_12 = new javax.swing.JLabel();
        lbl_phim_8 = new javax.swing.JLabel();
        phim_8 = new tetris.ui.component.key();
        lbl_13 = new javax.swing.JLabel();

        setBackground(new java.awt.Color(6, 13, 31));
        setPreferredSize(new java.awt.Dimension(800, 720));
        setLayout(null);

        lbl_1.setFont(new java.awt.Font("Chakra Petch Bold", 0, 32)); // NOI18N
        lbl_1.setForeground(new java.awt.Color(234, 240, 255));
        lbl_1.setText("THIẾT LẬP BÀN PHÍM");
        add(lbl_1);
        lbl_1.setBounds(40, 34, 500, 47);

        lbl_2.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_2.setForeground(new java.awt.Color(110, 128, 168));
        lbl_2.setText("Mỗi thao tác có một phím chính và một phím phụ. Phím bị trùng sẽ được đổi chỗ.");
        add(lbl_2);
        lbl_2.setBounds(40, 75, 600, 29);

        lbl_3.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_3.setForeground(new java.awt.Color(143, 211, 255));
        lbl_3.setText("THAO TÁC");
        add(lbl_3);
        lbl_3.setBounds(40, 116, 200, 26);

        lbl_4.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_4.setForeground(new java.awt.Color(143, 211, 255));
        lbl_4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_4.setText("PHÍM CHÍNH");
        add(lbl_4);
        lbl_4.setBounds(470, 116, 120, 26);

        lbl_5.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_5.setForeground(new java.awt.Color(143, 211, 255));
        lbl_5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_5.setText("PHÍM PHỤ");
        add(lbl_5);
        lbl_5.setBounds(610, 116, 120, 26);

        lbl_viec_0.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_viec_0.setForeground(new java.awt.Color(234, 240, 255));
        lbl_viec_0.setText("Sang trái");
        add(lbl_viec_0);
        lbl_viec_0.setBounds(83, 151, 360, 33);

        lbl_viec_1.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_viec_1.setForeground(new java.awt.Color(163, 179, 214));
        lbl_viec_1.setText("Sang phải");
        add(lbl_viec_1);
        lbl_viec_1.setBounds(83, 201, 360, 33);

        lbl_viec_2.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_viec_2.setForeground(new java.awt.Color(163, 179, 214));
        lbl_viec_2.setText("Xoay theo chiều kim đồng hồ");
        add(lbl_viec_2);
        lbl_viec_2.setBounds(83, 251, 360, 33);

        lbl_viec_3.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_viec_3.setForeground(new java.awt.Color(163, 179, 214));
        lbl_viec_3.setText("Xoay ngược chiều");
        add(lbl_viec_3);
        lbl_viec_3.setBounds(83, 301, 360, 33);

        lbl_viec_4.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_viec_4.setForeground(new java.awt.Color(163, 179, 214));
        lbl_viec_4.setText("Rơi nhanh");
        add(lbl_viec_4);
        lbl_viec_4.setBounds(83, 351, 360, 33);

        lbl_viec_5.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_viec_5.setForeground(new java.awt.Color(163, 179, 214));
        lbl_viec_5.setText("Thả thẳng xuống");
        add(lbl_viec_5);
        lbl_viec_5.setBounds(83, 401, 360, 33);

        lbl_viec_6.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_viec_6.setForeground(new java.awt.Color(163, 179, 214));
        lbl_viec_6.setText("Giữ khối");
        add(lbl_viec_6);
        lbl_viec_6.setBounds(83, 451, 360, 33);

        lbl_o_0_0.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_o_0_0.setForeground(new java.awt.Color(234, 240, 255));
        lbl_o_0_0.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_o_0_0.setText("");
        add(lbl_o_0_0);
        lbl_o_0_0.setBounds(470, 154, 120, 26);

        o_0_0.setName("trai"); // NOI18N
        add(o_0_0);
        o_0_0.setBounds(470, 152, 120, 30);

        lbl_o_0_1.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_o_0_1.setForeground(new java.awt.Color(234, 240, 255));
        lbl_o_0_1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_o_0_1.setText("A");
        add(lbl_o_0_1);
        lbl_o_0_1.setBounds(610, 154, 120, 26);

        add(o_0_1);
        o_0_1.setBounds(610, 152, 120, 30);

        lbl_o_1_0.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_o_1_0.setForeground(new java.awt.Color(234, 240, 255));
        lbl_o_1_0.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_o_1_0.setText("");
        add(lbl_o_1_0);
        lbl_o_1_0.setBounds(470, 204, 120, 26);

        o_1_0.setName("phai"); // NOI18N
        add(o_1_0);
        o_1_0.setBounds(470, 202, 120, 30);

        lbl_o_1_1.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_o_1_1.setForeground(new java.awt.Color(234, 240, 255));
        lbl_o_1_1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_o_1_1.setText("D");
        add(lbl_o_1_1);
        lbl_o_1_1.setBounds(610, 204, 120, 26);

        add(o_1_1);
        o_1_1.setBounds(610, 202, 120, 30);

        lbl_o_2_0.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_o_2_0.setForeground(new java.awt.Color(234, 240, 255));
        lbl_o_2_0.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_o_2_0.setText("");
        add(lbl_o_2_0);
        lbl_o_2_0.setBounds(470, 254, 120, 26);

        o_2_0.setName("len"); // NOI18N
        add(o_2_0);
        o_2_0.setBounds(470, 252, 120, 30);

        lbl_o_2_1.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_o_2_1.setForeground(new java.awt.Color(234, 240, 255));
        lbl_o_2_1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_o_2_1.setText("X");
        add(lbl_o_2_1);
        lbl_o_2_1.setBounds(610, 254, 120, 26);

        add(o_2_1);
        o_2_1.setBounds(610, 252, 120, 30);

        lbl_o_3_0.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_o_3_0.setForeground(new java.awt.Color(234, 240, 255));
        lbl_o_3_0.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_o_3_0.setText("Z");
        add(lbl_o_3_0);
        lbl_o_3_0.setBounds(470, 304, 120, 26);

        add(o_3_0);
        o_3_0.setBounds(470, 302, 120, 30);

        lbl_o_3_1.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_o_3_1.setForeground(new java.awt.Color(234, 240, 255));
        lbl_o_3_1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_o_3_1.setText("CTRL");
        add(lbl_o_3_1);
        lbl_o_3_1.setBounds(610, 304, 120, 26);

        add(o_3_1);
        o_3_1.setBounds(610, 302, 120, 30);

        lbl_o_4_0.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_o_4_0.setForeground(new java.awt.Color(234, 240, 255));
        lbl_o_4_0.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_o_4_0.setText("");
        add(lbl_o_4_0);
        lbl_o_4_0.setBounds(470, 354, 120, 26);

        o_4_0.setName("xuong"); // NOI18N
        add(o_4_0);
        o_4_0.setBounds(470, 352, 120, 30);

        lbl_o_4_1.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_o_4_1.setForeground(new java.awt.Color(234, 240, 255));
        lbl_o_4_1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_o_4_1.setText("S");
        add(lbl_o_4_1);
        lbl_o_4_1.setBounds(610, 354, 120, 26);

        add(o_4_1);
        o_4_1.setBounds(610, 352, 120, 30);

        lbl_o_5_0.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_o_5_0.setForeground(new java.awt.Color(234, 240, 255));
        lbl_o_5_0.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_o_5_0.setText("SPACE");
        add(lbl_o_5_0);
        lbl_o_5_0.setBounds(470, 404, 120, 26);

        add(o_5_0);
        o_5_0.setBounds(470, 402, 120, 30);

        lbl_o_5_1.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_o_5_1.setForeground(new java.awt.Color(234, 240, 255));
        lbl_o_5_1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_o_5_1.setText("W");
        add(lbl_o_5_1);
        lbl_o_5_1.setBounds(610, 404, 120, 26);

        add(o_5_1);
        o_5_1.setBounds(610, 402, 120, 30);

        lbl_o_6_0.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_o_6_0.setForeground(new java.awt.Color(234, 240, 255));
        lbl_o_6_0.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_o_6_0.setText("C");
        add(lbl_o_6_0);
        lbl_o_6_0.setBounds(470, 454, 120, 26);

        add(o_6_0);
        o_6_0.setBounds(470, 452, 120, 30);

        lbl_o_6_1.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_o_6_1.setForeground(new java.awt.Color(234, 240, 255));
        lbl_o_6_1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_o_6_1.setText("SHIFT");
        add(lbl_o_6_1);
        lbl_o_6_1.setBounds(610, 454, 120, 26);

        add(o_6_1);
        o_6_1.setBounds(610, 452, 120, 30);

        lbl_gach.setBackground(new java.awt.Color(61, 123, 255));
        lbl_gach.setOpaque(true);
        add(lbl_gach);
        lbl_gach.setBounds(480, 184, 100, 2);

        khung_chon.setName("dong"); // NOI18N
        add(khung_chon);
        khung_chon.setBounds(40, 144, 720, 46);

        lbl_thong_bao.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_thong_bao.setForeground(new java.awt.Color(143, 211, 255));
        lbl_thong_bao.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_thong_bao.setText(" ");
        add(lbl_thong_bao);
        lbl_thong_bao.setBounds(40, 500, 720, 29);

        lbl_6.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_6.setForeground(new java.awt.Color(110, 128, 168));
        lbl_6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_6.setText("ESC, ENTER, P, F1 và N là phím dành riêng nên không gán được.");
        add(lbl_6);
        lbl_6.setBounds(40, 600, 720, 29);

        lbl_7.setBackground(new java.awt.Color(27, 48, 92));
        lbl_7.setOpaque(true);
        add(lbl_7);
        lbl_7.setBounds(40, 651, 720, 1);

        phim_1.setName("len"); // NOI18N
        add(phim_1);
        phim_1.setBounds(88, 668, 40, 26);

        phim_2.setName("xuong"); // NOI18N
        add(phim_2);
        phim_2.setBounds(134, 668, 40, 26);

        lbl_8.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_8.setForeground(new java.awt.Color(110, 128, 168));
        lbl_8.setText("Chọn");
        add(lbl_8);
        lbl_8.setBounds(180, 667, 50, 29);

        phim_3.setName("trai"); // NOI18N
        add(phim_3);
        phim_3.setBounds(236, 668, 40, 26);

        phim_4.setName("phai"); // NOI18N
        add(phim_4);
        phim_4.setBounds(282, 668, 40, 26);

        lbl_9.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_9.setForeground(new java.awt.Color(110, 128, 168));
        lbl_9.setText("Cột");
        add(lbl_9);
        lbl_9.setBounds(328, 667, 40, 29);

        lbl_phim_5.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_phim_5.setForeground(new java.awt.Color(234, 240, 255));
        lbl_phim_5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_phim_5.setText("ENTER");
        add(lbl_phim_5);
        lbl_phim_5.setBounds(360, 667, 72, 26);

        add(phim_5);
        phim_5.setBounds(370, 668, 52, 26);

        lbl_10.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_10.setForeground(new java.awt.Color(110, 128, 168));
        lbl_10.setText("Đổi");
        add(lbl_10);
        lbl_10.setBounds(428, 667, 40, 29);

        lbl_phim_6.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_phim_6.setForeground(new java.awt.Color(234, 240, 255));
        lbl_phim_6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_phim_6.setText("DEL");
        add(lbl_phim_6);
        lbl_phim_6.setBounds(460, 667, 60, 26);

        add(phim_6);
        phim_6.setBounds(470, 668, 40, 26);

        lbl_11.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_11.setForeground(new java.awt.Color(110, 128, 168));
        lbl_11.setText("Xóa");
        add(lbl_11);
        lbl_11.setBounds(516, 667, 40, 29);

        lbl_phim_7.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_phim_7.setForeground(new java.awt.Color(234, 240, 255));
        lbl_phim_7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_phim_7.setText("R");
        add(lbl_phim_7);
        lbl_phim_7.setBounds(548, 667, 60, 26);

        add(phim_7);
        phim_7.setBounds(558, 668, 40, 26);

        lbl_12.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_12.setForeground(new java.awt.Color(110, 128, 168));
        lbl_12.setText("Mặc định");
        add(lbl_12);
        lbl_12.setBounds(604, 667, 70, 29);

        lbl_phim_8.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_phim_8.setForeground(new java.awt.Color(234, 240, 255));
        lbl_phim_8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_phim_8.setText("ESC");
        add(lbl_phim_8);
        lbl_phim_8.setBounds(668, 667, 60, 26);

        add(phim_8);
        phim_8.setBounds(678, 668, 40, 26);

        lbl_13.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_13.setForeground(new java.awt.Color(110, 128, 168));
        lbl_13.setText("Xong");
        add(lbl_13);
        lbl_13.setBounds(724, 667, 40, 29);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lbl_1;
    private javax.swing.JLabel lbl_2;
    private javax.swing.JLabel lbl_3;
    private javax.swing.JLabel lbl_4;
    private javax.swing.JLabel lbl_5;
    private javax.swing.JLabel lbl_viec_0;
    private javax.swing.JLabel lbl_viec_1;
    private javax.swing.JLabel lbl_viec_2;
    private javax.swing.JLabel lbl_viec_3;
    private javax.swing.JLabel lbl_viec_4;
    private javax.swing.JLabel lbl_viec_5;
    private javax.swing.JLabel lbl_viec_6;
    private javax.swing.JLabel lbl_o_0_0;
    private tetris.ui.component.key o_0_0;
    private javax.swing.JLabel lbl_o_0_1;
    private tetris.ui.component.key o_0_1;
    private javax.swing.JLabel lbl_o_1_0;
    private tetris.ui.component.key o_1_0;
    private javax.swing.JLabel lbl_o_1_1;
    private tetris.ui.component.key o_1_1;
    private javax.swing.JLabel lbl_o_2_0;
    private tetris.ui.component.key o_2_0;
    private javax.swing.JLabel lbl_o_2_1;
    private tetris.ui.component.key o_2_1;
    private javax.swing.JLabel lbl_o_3_0;
    private tetris.ui.component.key o_3_0;
    private javax.swing.JLabel lbl_o_3_1;
    private tetris.ui.component.key o_3_1;
    private javax.swing.JLabel lbl_o_4_0;
    private tetris.ui.component.key o_4_0;
    private javax.swing.JLabel lbl_o_4_1;
    private tetris.ui.component.key o_4_1;
    private javax.swing.JLabel lbl_o_5_0;
    private tetris.ui.component.key o_5_0;
    private javax.swing.JLabel lbl_o_5_1;
    private tetris.ui.component.key o_5_1;
    private javax.swing.JLabel lbl_o_6_0;
    private tetris.ui.component.key o_6_0;
    private javax.swing.JLabel lbl_o_6_1;
    private tetris.ui.component.key o_6_1;
    private javax.swing.JLabel lbl_gach;
    private tetris.ui.component.highlight khung_chon;
    private javax.swing.JLabel lbl_thong_bao;
    private javax.swing.JLabel lbl_6;
    private javax.swing.JLabel lbl_7;
    private tetris.ui.component.key phim_1;
    private tetris.ui.component.key phim_2;
    private javax.swing.JLabel lbl_8;
    private tetris.ui.component.key phim_3;
    private tetris.ui.component.key phim_4;
    private javax.swing.JLabel lbl_9;
    private javax.swing.JLabel lbl_phim_5;
    private tetris.ui.component.key phim_5;
    private javax.swing.JLabel lbl_10;
    private javax.swing.JLabel lbl_phim_6;
    private tetris.ui.component.key phim_6;
    private javax.swing.JLabel lbl_11;
    private javax.swing.JLabel lbl_phim_7;
    private tetris.ui.component.key phim_7;
    private javax.swing.JLabel lbl_12;
    private javax.swing.JLabel lbl_phim_8;
    private tetris.ui.component.key phim_8;
    private javax.swing.JLabel lbl_13;
    // End of variables declaration//GEN-END:variables
}
